package com.example.pokercompanion.data.model

/**
 * Represents the result of card validation operations.
 */
sealed class ValidationResult {
  object Valid : ValidationResult()
  
  data class Invalid(val error: ValidationError) : ValidationResult()
  
  /**
   * Returns true if the validation result is valid.
   */
  val isValid: Boolean
    get() = this is Valid
}

/**
 * Represents different types of validation errors.
 */
enum class ValidationError(val message: String) {
  DUPLICATE_CARD("This card is already selected"),
  MAX_HOLE_CARDS_EXCEEDED("Cannot select more than 2 hole cards"),
  MAX_COMMUNITY_CARDS_EXCEEDED("Cannot select more than 5 community cards"),
  INVALID_CARD_COMBINATION("Invalid card combination"),
  UNKNOWN_ERROR("An unknown error occurred")
}

/**
 * Represents a card selection with validation context.
 */
data class CardSelection(
  val holeCards: List<Card> = emptyList(),
  val communityCards: List<Card> = emptyList()
) {
  val allCards: List<Card>
    get() = holeCards + communityCards
    
  val isComplete: Boolean
    get() = holeCards.size == 2 && communityCards.size == 5
    
  val isEmpty: Boolean
    get() = holeCards.isEmpty() && communityCards.isEmpty()
}