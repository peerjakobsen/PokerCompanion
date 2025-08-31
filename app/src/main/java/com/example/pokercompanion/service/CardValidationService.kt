package com.example.pokercompanion.service

import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.viewmodel.CardType

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null,
    val errorType: ValidationErrorType? = null
)

enum class ValidationErrorType {
    DUPLICATE_CARD,
    MAX_HOLE_CARDS_EXCEEDED,
    MAX_COMMUNITY_CARDS_EXCEEDED,
    INVALID_CARD_COMBINATION
}

class CardValidationService {
    
    companion object {
        const val MAX_HOLE_CARDS = 2
        const val MAX_COMMUNITY_CARDS = 5
    }

    fun validateCardSelection(
        card: PlayingCard,
        cardType: CardType,
        currentHoleCards: List<PlayingCard>,
        currentCommunityCards: List<PlayingCard>
    ): ValidationResult {
        
        // Check for duplicate cards
        if (isDuplicateCard(card, currentHoleCards, currentCommunityCards)) {
            return ValidationResult(
                isValid = false,
                errorMessage = "This card is already selected",
                errorType = ValidationErrorType.DUPLICATE_CARD
            )
        }
        
        // Check card limits
        when (cardType) {
            CardType.HOLE -> {
                if (currentHoleCards.size >= MAX_HOLE_CARDS) {
                    return ValidationResult(
                        isValid = false,
                        errorMessage = "Maximum $MAX_HOLE_CARDS hole cards allowed",
                        errorType = ValidationErrorType.MAX_HOLE_CARDS_EXCEEDED
                    )
                }
            }
            CardType.COMMUNITY -> {
                if (currentCommunityCards.size >= MAX_COMMUNITY_CARDS) {
                    return ValidationResult(
                        isValid = false,
                        errorMessage = "Maximum $MAX_COMMUNITY_CARDS community cards allowed",
                        errorType = ValidationErrorType.MAX_COMMUNITY_CARDS_EXCEEDED
                    )
                }
            }
        }
        
        return ValidationResult(isValid = true)
    }

    fun validateCurrentState(
        holeCards: List<PlayingCard>,
        communityCards: List<PlayingCard>
    ): ValidationResult {
        
        // Check for duplicate cards across both lists
        val allCards = holeCards + communityCards
        val duplicates = allCards.groupingBy { it }.eachCount().filter { it.value > 1 }
        
        if (duplicates.isNotEmpty()) {
            val duplicateCard = duplicates.keys.first()
            return ValidationResult(
                isValid = false,
                errorMessage = "Duplicate card detected: ${duplicateCard.displayText}",
                errorType = ValidationErrorType.DUPLICATE_CARD
            )
        }
        
        // Check hole card limits
        if (holeCards.size > MAX_HOLE_CARDS) {
            return ValidationResult(
                isValid = false,
                errorMessage = "Too many hole cards: ${holeCards.size}/$MAX_HOLE_CARDS",
                errorType = ValidationErrorType.MAX_HOLE_CARDS_EXCEEDED
            )
        }
        
        // Check community card limits
        if (communityCards.size > MAX_COMMUNITY_CARDS) {
            return ValidationResult(
                isValid = false,
                errorMessage = "Too many community cards: ${communityCards.size}/$MAX_COMMUNITY_CARDS",
                errorType = ValidationErrorType.MAX_COMMUNITY_CARDS_EXCEEDED
            )
        }
        
        return ValidationResult(isValid = true)
    }

    fun canSelectCard(
        card: PlayingCard,
        cardType: CardType,
        currentHoleCards: List<PlayingCard>,
        currentCommunityCards: List<PlayingCard>
    ): Boolean {
        return validateCardSelection(card, cardType, currentHoleCards, currentCommunityCards).isValid
    }

    private fun isDuplicateCard(
        card: PlayingCard,
        holeCards: List<PlayingCard>,
        communityCards: List<PlayingCard>
    ): Boolean {
        return holeCards.contains(card) || communityCards.contains(card)
    }

    fun getDetailedValidationMessage(
        validationResult: ValidationResult,
        suggestedAction: String? = null
    ): String {
        return when {
            validationResult.isValid -> "All cards valid"
            validationResult.errorMessage != null && suggestedAction != null -> {
                "${validationResult.errorMessage}. $suggestedAction"
            }
            validationResult.errorMessage != null -> validationResult.errorMessage
            else -> "Unknown validation error"
        }
    }
}