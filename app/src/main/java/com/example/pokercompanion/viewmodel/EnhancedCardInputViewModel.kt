package com.example.pokercompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokercompanion.equity.*
import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.repository.EquityRepository
import com.example.pokercompanion.service.CalculationHistoryService
import com.example.pokercompanion.service.CardValidationService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class EnhancedCardInputViewModel @Inject constructor(
    private val equityRepository: EquityRepository,
    private val historyService: CalculationHistoryService
) : ViewModel() {

    private val _uiState = MutableStateFlow(CardInputState())
    val uiState: StateFlow<CardInputState> = _uiState.asStateFlow()

    private val validationService = CardValidationService()

    // Create embedded equity functionality
    private val _equityState = MutableStateFlow(EquityState())
    val equityState: StateFlow<EquityState> = _equityState.asStateFlow()

    private val _equityConfiguration = MutableStateFlow(EquityConfiguration())
    val equityConfiguration: StateFlow<EquityConfiguration> = _equityConfiguration.asStateFlow()

    init {
        // Initialize configuration from repository
        viewModelScope.launch {
            equityRepository.getConfiguration().collect { config ->
                _equityConfiguration.value = config
            }
        }
        
        // Observe card changes and trigger equity calculations
        viewModelScope.launch {
            combine(uiState, equityConfiguration) { state, config ->
                Pair(state, config)
            }.collect { (state, config) ->
                if (state.holeCards.isNotEmpty() && config.autoCalculate) {
                    val holeCards = CardConverter.toEquityCards(state.holeCards)
                    val communityCards = CardConverter.toEquityCards(state.communityCards)
                    
                    if (holeCards.size == 2) {
                        calculateEquityForHoleCards(holeCards, communityCards, 1)
                    }
                }
            }
        }
    }

    fun selectCard(card: PlayingCard, cardType: CardType) {
        val currentState = _uiState.value
        
        val validationResult = validationService.validateCardSelection(
            card = card,
            cardType = cardType,
            currentHoleCards = currentState.holeCards,
            currentCommunityCards = currentState.communityCards
        )
        
        if (!validationResult.isValid) {
            _uiState.value = currentState.copy(
                hasValidationError = true,
                validationMessage = validationResult.errorMessage,
                validationErrorType = validationResult.errorType
            )
            return
        }
        
        when (cardType) {
            CardType.HOLE -> {
                _uiState.value = currentState.copy(
                    holeCards = currentState.holeCards + card,
                    hasValidationError = false,
                    validationMessage = null,
                    validationErrorType = null
                )
            }
            CardType.COMMUNITY -> {
                _uiState.value = currentState.copy(
                    communityCards = currentState.communityCards + card,
                    hasValidationError = false,
                    validationMessage = null,
                    validationErrorType = null
                )
            }
        }
    }

    fun deselectCard(card: PlayingCard) {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            holeCards = currentState.holeCards.filter { it != card },
            communityCards = currentState.communityCards.filter { it != card },
            hasValidationError = false,
            validationMessage = null,
            validationErrorType = null
        )
    }

    fun clearHoleCards() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            holeCards = emptyList(),
            hasValidationError = false,
            validationMessage = null,
            validationErrorType = null
        )
        clearEquityResult()
    }

    fun clearCommunityCards() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            communityCards = emptyList(),
            hasValidationError = false,
            validationMessage = null,
            validationErrorType = null
        )
    }

    fun resetAll() {
        _uiState.value = CardInputState()
        clearEquityResult()
    }

    fun setCalculatingState(isCalculating: Boolean) {
        println("DEBUG: ViewModel setCalculatingState($isCalculating)")
        _equityState.value = _equityState.value.copy(isCalculating = isCalculating)
        println("DEBUG: ViewModel state after update: isCalculating=${_equityState.value.isCalculating}")
    }

    fun updateEquityConfiguration(config: EquityConfiguration) {
        viewModelScope.launch {
            try {
                // Update the local state flow immediately for UI responsiveness
                _equityConfiguration.value = config
                // Also update the repository
                equityRepository.updateConfiguration(config)
            } catch (e: Exception) {
                _equityState.value = _equityState.value.copy(
                    error = ErrorHandler.getErrorMessage(e)
                )
            }
        }
    }

    fun calculateEquity(
        playerHands: List<List<com.example.pokercompanion.data.model.Card>>,
        communityCards: List<com.example.pokercompanion.data.model.Card> = emptyList()
    ) {
        viewModelScope.launch {
            try {
                println("DEBUG: ViewModel calculateEquity - setting isCalculating = true")
                _equityState.value = _equityState.value.copy(
                    isCalculating = true,
                    error = null
                )
                println("DEBUG: ViewModel state after setting calculating: isCalculating=${_equityState.value.isCalculating}")

                // Small delay to ensure UI observes the true state
                delay(200)  // Increased to 200ms for better visibility

                // Run calculation on background thread to avoid blocking UI animations
                val result = withContext(Dispatchers.IO) {
                    equityRepository.calculateEquity(
                        playerHands = playerHands,
                        communityCards = communityCards,
                        iterations = equityConfiguration.value.iterations
                    )
                }

                // Add to history
                historyService.addCalculation(playerHands, communityCards, result)
                
                println("DEBUG: ViewModel calculateEquity - calculation complete, setting result")
                _equityState.value = EquityState(
                    isCalculating = false,
                    result = result,
                    error = null,
                    lastCalculationTimeMs = result.calculationTimeMs,
                    cacheHitRate = 0.0,
                    iterations = result.iterations
                )
                println("DEBUG: ViewModel final state: isCalculating=${_equityState.value.isCalculating}, hasResult=${_equityState.value.result != null}")
            } catch (e: Exception) {
                _equityState.value = _equityState.value.copy(
                    isCalculating = false,
                    error = ErrorHandler.getErrorMessage(e)
                )
            }
        }
    }

    fun triggerManualCalculation() {
        val state = _uiState.value
        if (state.holeCards.size == 2) {
            val holeCards = CardConverter.toEquityCards(state.holeCards)
            val communityCards = CardConverter.toEquityCards(state.communityCards)
            
            calculateEquityForHoleCards(holeCards, communityCards, 1)
        }
    }

    private fun calculateEquityForHoleCards(
        holeCards: List<com.example.pokercompanion.data.model.Card>,
        communityCards: List<com.example.pokercompanion.data.model.Card>,
        opponentCount: Int
    ) {
        viewModelScope.launch {
            try {
                _equityState.value = _equityState.value.copy(
                    isCalculating = true,
                    error = null
                )

                val result = equityRepository.calculateEquityForHoleCards(
                    holeCards = holeCards,
                    communityCards = communityCards,
                    opponentCount = opponentCount,
                    iterations = equityConfiguration.value.iterations
                )

                // Add to history
                val playerHands = listOf(holeCards) + List(opponentCount) { emptyList() }
                historyService.addCalculation(playerHands, communityCards, result)
                
                _equityState.value = EquityState(
                    isCalculating = false,
                    result = result,
                    error = null,
                    lastCalculationTimeMs = result.calculationTimeMs,
                    cacheHitRate = 0.0,
                    iterations = result.iterations
                )
            } catch (e: Exception) {
                _equityState.value = _equityState.value.copy(
                    isCalculating = false,
                    error = ErrorHandler.getErrorMessage(e)
                )
            }
        }
    }

    fun clearEquityResult() {
        _equityState.value = EquityState()
    }
}
