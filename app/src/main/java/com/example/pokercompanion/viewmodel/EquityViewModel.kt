package com.example.pokercompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.equity.*
import com.example.pokercompanion.repository.EquityRepository
import com.example.pokercompanion.service.CalculationHistoryService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EquityViewModel @Inject constructor(
    private val equityRepository: EquityRepository,
    private val historyService: CalculationHistoryService
) : ViewModel() {

    private val _equityState = MutableStateFlow(EquityState())
    val equityState: StateFlow<EquityState> = _equityState.asStateFlow()

    val configuration: StateFlow<EquityConfiguration> = equityRepository.getConfiguration()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = EquityConfiguration()
        )

    val calculationHistory = historyService.history
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var calculationJob: Job? = null
    private var debounceJob: Job? = null

    fun calculateEquity(
        playerHands: List<List<Card>>,
        communityCards: List<Card> = emptyList()
    ) {
        if (playerHands.isEmpty() || playerHands.all { it.isEmpty() }) {
            clearResult()
            return
        }

        val config = configuration.value
        if (config.autoCalculate) {
            debounceCalculation(playerHands, communityCards, config)
        } else {
            performCalculation(playerHands, communityCards, config)
        }
    }

    fun calculateEquityForHoleCards(
        holeCards: List<Card>,
        communityCards: List<Card> = emptyList(),
        opponentCount: Int = 1
    ) {
        if (holeCards.size != 2) {
            clearResult()
            return
        }

        val playerHands = listOf(holeCards) + List(opponentCount) { emptyList<Card>() }
        calculateEquity(playerHands, communityCards)
    }

    fun updateConfiguration(newConfig: EquityConfiguration) {
        viewModelScope.launch {
            try {
                equityRepository.updateConfiguration(newConfig)
            } catch (e: Exception) {
                _equityState.value = _equityState.value.copy(
                    error = ErrorHandler.getErrorMessage(e)
                )
            }
        }
    }

    fun cancelCalculation() {
        calculationJob?.cancel()
        debounceJob?.cancel()
        _equityState.value = _equityState.value.copy(isCalculating = false)
    }

    fun clearResult() {
        cancelCalculation()
        _equityState.value = EquityState()
    }

    fun clearCache() {
        viewModelScope.launch {
            equityRepository.clearCache()
        }
    }

    fun clearHistory() {
        historyService.clearHistory()
    }

    private fun debounceCalculation(
        playerHands: List<List<Card>>,
        communityCards: List<Card>,
        config: EquityConfiguration
    ) {
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            delay(config.debounceDelayMs)
            performCalculation(playerHands, communityCards, config)
        }
    }

    private fun performCalculation(
        playerHands: List<List<Card>>,
        communityCards: List<Card>,
        config: EquityConfiguration
    ) {
        calculationJob?.cancel()
        calculationJob = viewModelScope.launch {
            try {
                _equityState.value = _equityState.value.copy(
                    isCalculating = true,
                    error = null
                )

                val result = equityRepository.calculateEquity(
                    playerHands = playerHands,
                    communityCards = communityCards,
                    iterations = config.iterations
                )

                // Add to history
                historyService.addCalculation(playerHands, communityCards, result)
                
                _equityState.value = EquityState(
                    isCalculating = false,
                    result = result,
                    error = null,
                    lastCalculationTimeMs = result.calculationTimeMs,
                    cacheHitRate = 0.0, // Repository doesn't expose performance metrics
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
}
