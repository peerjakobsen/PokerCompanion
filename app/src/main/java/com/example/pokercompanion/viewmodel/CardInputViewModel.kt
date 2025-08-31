package com.example.pokercompanion.viewmodel

import androidx.lifecycle.ViewModel
import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.service.CardValidationService
import com.example.pokercompanion.service.ValidationErrorType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CardInputViewModel : ViewModel() {
    
    private val _uiState = MutableStateFlow(CardInputState())
    val uiState: StateFlow<CardInputState> = _uiState.asStateFlow()
    
    private val validationService = CardValidationService()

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
        
        // Perform state validation after the change
        validateCurrentState()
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
        
        // Validate state after deselection
        validateCurrentState()
    }

    fun clearHoleCards() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            holeCards = emptyList(),
            hasValidationError = false,
            validationMessage = null,
            validationErrorType = null
        )
        
        // Validate state after clearing
        validateCurrentState()
    }

    fun clearCommunityCards() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            communityCards = emptyList(),
            hasValidationError = false,
            validationMessage = null,
            validationErrorType = null
        )
        
        // Validate state after clearing
        validateCurrentState()
    }

    fun resetAll() {
        _uiState.value = CardInputState()
    }

    // Enhanced Clear and Reset Functionality

    fun clearSpecificCard(card: PlayingCard) {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            holeCards = currentState.holeCards.filter { it != card },
            communityCards = currentState.communityCards.filter { it != card },
            hasValidationError = false,
            validationMessage = null,
            validationErrorType = null,
            gestureMessage = "Removed ${card.displayText}"
        )
        validateCurrentState()
    }

    fun clearCardsByType(cardType: CardType) {
        when (cardType) {
            CardType.HOLE -> clearHoleCards()
            CardType.COMMUNITY -> clearCommunityCards()
        }
    }

    fun clearAllCards() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            holeCards = emptyList(),
            communityCards = emptyList(),
            hasValidationError = false,
            validationMessage = null,
            validationErrorType = null,
            gestureMessage = "All cards cleared"
        )
    }

    fun clearLastSelected() {
        val currentState = _uiState.value
        when {
            currentState.communityCards.isNotEmpty() -> {
                val lastCard = currentState.communityCards.last()
                _uiState.value = currentState.copy(
                    communityCards = currentState.communityCards.dropLast(1),
                    gestureMessage = "Removed last community card: ${lastCard.displayText}"
                )
            }
            currentState.holeCards.isNotEmpty() -> {
                val lastCard = currentState.holeCards.last()
                _uiState.value = currentState.copy(
                    holeCards = currentState.holeCards.dropLast(1),
                    gestureMessage = "Removed last hole card: ${lastCard.displayText}"
                )
            }
            else -> {
                _uiState.value = currentState.copy(
                    gestureMessage = "No cards to remove"
                )
            }
        }
        validateCurrentState()
    }

    fun clearBySuit(suit: com.example.pokercompanion.model.Suit) {
        val currentState = _uiState.value
        val filteredHoleCards = currentState.holeCards.filter { it.suit != suit }
        val filteredCommunityCards = currentState.communityCards.filter { it.suit != suit }
        
        val removedCount = (currentState.holeCards.size - filteredHoleCards.size) + 
                          (currentState.communityCards.size - filteredCommunityCards.size)
        
        if (removedCount > 0) {
            _uiState.value = currentState.copy(
                holeCards = filteredHoleCards,
                communityCards = filteredCommunityCards,
                hasValidationError = false,
                validationMessage = null,
                validationErrorType = null,
                gestureMessage = "Removed $removedCount ${suit.displayName} cards"
            )
            validateCurrentState()
        } else {
            _uiState.value = currentState.copy(
                gestureMessage = "No ${suit.displayName} cards to remove"
            )
        }
    }

    fun clearByRank(rank: com.example.pokercompanion.model.Rank) {
        val currentState = _uiState.value
        val filteredHoleCards = currentState.holeCards.filter { it.rank != rank }
        val filteredCommunityCards = currentState.communityCards.filter { it.rank != rank }
        
        val removedCount = (currentState.holeCards.size - filteredHoleCards.size) + 
                          (currentState.communityCards.size - filteredCommunityCards.size)
        
        if (removedCount > 0) {
            _uiState.value = currentState.copy(
                holeCards = filteredHoleCards,
                communityCards = filteredCommunityCards,
                hasValidationError = false,
                validationMessage = null,
                validationErrorType = null,
                gestureMessage = "Removed $removedCount ${rank.displayName} cards"
            )
            validateCurrentState()
        } else {
            _uiState.value = currentState.copy(
                gestureMessage = "No ${rank.displayName} cards to remove"
            )
        }
    }

    fun smartReset() {
        val currentState = _uiState.value
        _uiState.value = CardInputState().copy(
            gestureMessage = "Smart reset: All cards and states cleared"
        )
    }

    fun resetWithHistory() {
        // This could be enhanced to maintain a history of previous states
        val currentState = _uiState.value
        val cardCount = currentState.holeCards.size + currentState.communityCards.size
        
        _uiState.value = CardInputState().copy(
            gestureMessage = "Reset complete: $cardCount cards cleared"
        )
    }

    fun undoLastAction() {
        // For now, this is a placeholder for undo functionality
        // In a full implementation, this would require maintaining state history
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            gestureMessage = "Undo functionality not yet implemented"
        )
    }

    fun getSelectionSummary(): String {
        val currentState = _uiState.value
        return "Hole: ${currentState.holeCards.size}/2, Community: ${currentState.communityCards.size}/5"
    }

    fun hasAnyCards(): Boolean {
        val currentState = _uiState.value
        return currentState.holeCards.isNotEmpty() || currentState.communityCards.isNotEmpty()
    }

    fun canClearMore(): Boolean {
        return hasAnyCards()
    }

    fun isCardSelected(card: PlayingCard): Boolean {
        val currentState = _uiState.value
        return currentState.holeCards.contains(card) || currentState.communityCards.contains(card)
    }

    fun canSelectCard(card: PlayingCard, cardType: CardType): Boolean {
        val currentState = _uiState.value
        return validationService.canSelectCard(
            card = card,
            cardType = cardType,
            currentHoleCards = currentState.holeCards,
            currentCommunityCards = currentState.communityCards
        )
    }

    fun getValidationMessage(card: PlayingCard, cardType: CardType): String? {
        val currentState = _uiState.value
        val validationResult = validationService.validateCardSelection(
            card = card,
            cardType = cardType,
            currentHoleCards = currentState.holeCards,
            currentCommunityCards = currentState.communityCards
        )
        
        return if (!validationResult.isValid) {
            validationService.getDetailedValidationMessage(
                validationResult = validationResult,
                suggestedAction = getSuggestedAction(validationResult.errorType)
            )
        } else null
    }

    // Gesture Handling Methods
    
    fun handleTapGesture(card: PlayingCard, cardType: CardType) {
        val currentState = _uiState.value
        
        if (currentState.isModificationModeActive) {
            // In modification mode, tap replaces the selected card
            replaceCardInModificationMode(card, cardType)
        } else {
            // Normal tap behavior - toggle card selection
            if (isCardSelected(card)) {
                deselectCard(card)
                showGestureMessage("Card deselected: ${card.displayText}")
            } else {
                selectCard(card, cardType)
                if (!_uiState.value.hasValidationError) {
                    showGestureMessage("Card selected: ${card.displayText}")
                }
            }
        }
    }
    
    fun handleLongPressGesture(card: PlayingCard) {
        val currentState = _uiState.value
        
        if (isCardSelected(card)) {
            // Long press on selected card enters modification mode
            enterModificationMode(card)
            showGestureMessage("Long press: Modify ${card.displayText} - Tap another card to replace")
        } else {
            // Long press on unselected card shows quick info
            showGestureMessage("Long press: ${card.contentDescription}")
        }
    }
    
    fun handleSwipeGesture(gestureType: GestureType, card: PlayingCard? = null, cardType: CardType? = null) {
        when (gestureType) {
            GestureType.SWIPE_LEFT -> {
                if (card != null) {
                    // Swipe left on card to deselect
                    if (isCardSelected(card)) {
                        deselectCard(card)
                        showGestureMessage("Swiped left: Card removed")
                    }
                } else {
                    // Swipe left on empty area to clear hole cards
                    clearHoleCards()
                    showGestureMessage("Swiped left: Hole cards cleared")
                }
            }
            GestureType.SWIPE_RIGHT -> {
                if (card != null && cardType != null) {
                    // Swipe right on card to quick select
                    if (!isCardSelected(card)) {
                        selectCard(card, cardType)
                        if (!_uiState.value.hasValidationError) {
                            showGestureMessage("Swiped right: Card selected")
                        }
                    }
                } else {
                    // Swipe right on empty area to clear community cards
                    clearCommunityCards()
                    showGestureMessage("Swiped right: Community cards cleared")
                }
            }
            GestureType.SWIPE_UP -> {
                // Swipe up to enter modification mode on last selected card
                val lastCard = getLastSelectedCard()
                if (lastCard != null) {
                    enterModificationMode(lastCard)
                    showGestureMessage("Swiped up: Modify mode for ${lastCard.displayText}")
                }
            }
            GestureType.SWIPE_DOWN -> {
                if (_uiState.value.isModificationModeActive) {
                    // Swipe down to exit modification mode
                    exitModificationMode()
                    showGestureMessage("Swiped down: Exited modify mode")
                } else {
                    // Swipe down to reset all
                    resetAll()
                    showGestureMessage("Swiped down: All cards cleared")
                }
            }
            else -> {}
        }
    }
    
    fun handleDoubleTapGesture(card: PlayingCard, cardType: CardType) {
        // Double tap for quick selection with animation feedback
        if (!isCardSelected(card)) {
            selectCard(card, cardType)
            if (!_uiState.value.hasValidationError) {
                showGestureMessage("Double tap: Quick select ${card.displayText}")
            }
        } else {
            // Double tap on selected card to enter modification mode
            enterModificationMode(card)
            showGestureMessage("Double tap: Modify ${card.displayText}")
        }
    }
    
    private fun enterModificationMode(card: PlayingCard) {
        _uiState.value = _uiState.value.copy(
            selectedCardForModification = card,
            isModificationModeActive = true
        )
    }
    
    private fun exitModificationMode() {
        _uiState.value = _uiState.value.copy(
            selectedCardForModification = null,
            isModificationModeActive = false,
            gestureMessage = null
        )
    }
    
    private fun replaceCardInModificationMode(newCard: PlayingCard, cardType: CardType) {
        val currentState = _uiState.value
        val cardToReplace = currentState.selectedCardForModification ?: return
        
        if (newCard == cardToReplace) {
            // Same card selected, just exit modification mode
            exitModificationMode()
            return
        }
        
        // Validate the replacement
        val tempHoleCards = currentState.holeCards.filter { it != cardToReplace }
        val tempCommunityCards = currentState.communityCards.filter { it != cardToReplace }
        
        val validationResult = validationService.validateCardSelection(
            card = newCard,
            cardType = cardType,
            currentHoleCards = tempHoleCards,
            currentCommunityCards = tempCommunityCards
        )
        
        if (!validationResult.isValid) {
            _uiState.value = currentState.copy(
                hasValidationError = true,
                validationMessage = validationResult.errorMessage,
                validationErrorType = validationResult.errorType,
                gestureMessage = "Cannot replace: ${validationResult.errorMessage}"
            )
            return
        }
        
        // Perform the replacement
        val wasInHoleCards = currentState.holeCards.contains(cardToReplace)
        val wasInCommunityCards = currentState.communityCards.contains(cardToReplace)
        
        val newHoleCards = when {
            wasInHoleCards && cardType == CardType.HOLE -> 
                currentState.holeCards.map { if (it == cardToReplace) newCard else it }
            wasInHoleCards && cardType == CardType.COMMUNITY -> 
                currentState.holeCards.filter { it != cardToReplace }
            !wasInHoleCards && cardType == CardType.HOLE -> 
                currentState.holeCards + newCard
            else -> currentState.holeCards
        }
        
        val newCommunityCards = when {
            wasInCommunityCards && cardType == CardType.COMMUNITY -> 
                currentState.communityCards.map { if (it == cardToReplace) newCard else it }
            wasInCommunityCards && cardType == CardType.HOLE -> 
                currentState.communityCards.filter { it != cardToReplace }
            !wasInCommunityCards && cardType == CardType.COMMUNITY -> 
                currentState.communityCards + newCard
            else -> currentState.communityCards
        }
        
        _uiState.value = currentState.copy(
            holeCards = newHoleCards,
            communityCards = newCommunityCards,
            selectedCardForModification = null,
            isModificationModeActive = false,
            hasValidationError = false,
            validationMessage = null,
            validationErrorType = null,
            gestureMessage = "Replaced ${cardToReplace.displayText} with ${newCard.displayText}"
        )
    }
    
    private fun showGestureMessage(message: String) {
        _uiState.value = _uiState.value.copy(gestureMessage = message)
        
        // Clear message after a delay (in a real app, this would use a coroutine timer)
        // For now, we'll let the UI handle message clearing
    }
    
    fun clearGestureMessage() {
        _uiState.value = _uiState.value.copy(gestureMessage = null)
    }
    
    private fun getLastSelectedCard(): PlayingCard? {
        val currentState = _uiState.value
        return when {
            currentState.communityCards.isNotEmpty() -> currentState.communityCards.last()
            currentState.holeCards.isNotEmpty() -> currentState.holeCards.last()
            else -> null
        }
    }

    private fun validateCurrentState() {
        val currentState = _uiState.value
        val validationResult = validationService.validateCurrentState(
            holeCards = currentState.holeCards,
            communityCards = currentState.communityCards
        )
        
        if (!validationResult.isValid && !currentState.hasValidationError) {
            _uiState.value = currentState.copy(
                hasValidationError = true,
                validationMessage = validationResult.errorMessage,
                validationErrorType = validationResult.errorType
            )
        } else if (validationResult.isValid && currentState.hasValidationError) {
            _uiState.value = currentState.copy(
                hasValidationError = false,
                validationMessage = null,
                validationErrorType = null
            )
        }
    }

    private fun getSuggestedAction(errorType: ValidationErrorType?): String {
        return when (errorType) {
            ValidationErrorType.DUPLICATE_CARD -> "Please select a different card"
            ValidationErrorType.MAX_HOLE_CARDS_EXCEEDED -> "Remove a hole card first"
            ValidationErrorType.MAX_COMMUNITY_CARDS_EXCEEDED -> "Remove a community card first"
            ValidationErrorType.INVALID_CARD_COMBINATION -> "Check your card selection"
            null -> ""
        }
    }
}