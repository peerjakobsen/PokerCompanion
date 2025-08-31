package com.example.pokercompanion.data.service

import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.data.model.CardSelection
import com.example.pokercompanion.data.model.ValidationError
import com.example.pokercompanion.data.model.ValidationResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service responsible for validating card input and selection logic.
 */
@Singleton
class CardValidationService @Inject constructor() {
  
  companion object {
    private const val MAX_HOLE_CARDS = 2
    private const val MAX_COMMUNITY_CARDS = 5
  }
  
  /**
   * Validates adding a hole card to the current selection.
   */
  fun validateHoleCardAddition(
    currentSelection: CardSelection,
    cardToAdd: Card
  ): ValidationResult {
    // Check for duplicate cards across all selections
    if (currentSelection.allCards.contains(cardToAdd)) {
      return ValidationResult.Invalid(ValidationError.DUPLICATE_CARD)
    }
    
    // Check hole card limit
    if (currentSelection.holeCards.size >= MAX_HOLE_CARDS) {
      return ValidationResult.Invalid(ValidationError.MAX_HOLE_CARDS_EXCEEDED)
    }
    
    return ValidationResult.Valid
  }
  
  /**
   * Validates adding a community card to the current selection.
   */
  fun validateCommunityCardAddition(
    currentSelection: CardSelection,
    cardToAdd: Card
  ): ValidationResult {
    // Check for duplicate cards across all selections
    if (currentSelection.allCards.contains(cardToAdd)) {
      return ValidationResult.Invalid(ValidationError.DUPLICATE_CARD)
    }
    
    // Check community card limit
    if (currentSelection.communityCards.size >= MAX_COMMUNITY_CARDS) {
      return ValidationResult.Invalid(ValidationError.MAX_COMMUNITY_CARDS_EXCEEDED)
    }
    
    return ValidationResult.Valid
  }
  
  /**
   * Validates the entire card selection for consistency.
   */
  fun validateCardSelection(selection: CardSelection): ValidationResult {
    val allCards = selection.allCards
    
    // Check for duplicates within the selection
    if (allCards.size != allCards.toSet().size) {
      return ValidationResult.Invalid(ValidationError.DUPLICATE_CARD)
    }
    
    // Check hole card count
    if (selection.holeCards.size > MAX_HOLE_CARDS) {
      return ValidationResult.Invalid(ValidationError.MAX_HOLE_CARDS_EXCEEDED)
    }
    
    // Check community card count
    if (selection.communityCards.size > MAX_COMMUNITY_CARDS) {
      return ValidationResult.Invalid(ValidationError.MAX_COMMUNITY_CARDS_EXCEEDED)
    }
    
    return ValidationResult.Valid
  }
  
  /**
   * Checks if a specific card can be added to either hole or community cards.
   */
  fun canAddCard(
    currentSelection: CardSelection,
    card: Card,
    isHoleCard: Boolean
  ): Boolean {
    return if (isHoleCard) {
      validateHoleCardAddition(currentSelection, card).isValid
    } else {
      validateCommunityCardAddition(currentSelection, card).isValid
    }
  }
  
  /**
   * Gets all cards that are currently unavailable for selection.
   */
  fun getUnavailableCards(currentSelection: CardSelection): Set<Card> {
    return currentSelection.allCards.toSet()
  }
  
  /**
   * Checks if the selection is ready for equity calculation.
   */
  fun isReadyForCalculation(selection: CardSelection): Boolean {
    return selection.holeCards.size == 2 && selection.communityCards.isNotEmpty()
  }
  
  /**
   * Detects potential duplicate attempts and provides helpful feedback.
   */
  fun analyzeDuplicateAttempt(
    currentSelection: CardSelection,
    attemptedCard: Card
  ): String? {
    if (!currentSelection.allCards.contains(attemptedCard)) {
      return null
    }
    
    return when {
      currentSelection.holeCards.contains(attemptedCard) -> 
        "This card is already selected as a hole card"
      currentSelection.communityCards.contains(attemptedCard) -> 
        "This card is already selected as a community card"
      else -> "This card is already selected"
    }
  }
}