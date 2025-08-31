package com.example.pokercompanion.data.service

import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.data.model.CardSelection
import com.example.pokercompanion.data.model.ValidationError
import com.example.pokercompanion.data.model.ValidationResult
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CardValidationServiceTest {
  
  private lateinit var validationService: CardValidationService
  
  @Before
  fun setUp() {
    validationService = CardValidationService()
  }
  
  @Test
  fun `validateHoleCardAddition returns Valid for valid addition`() {
    val selection = CardSelection(
      holeCards = listOf(Card(Card.Rank.ACE, Card.Suit.SPADES))
    )
    val cardToAdd = Card(Card.Rank.KING, Card.Suit.HEARTS)
    
    val result = validationService.validateHoleCardAddition(selection, cardToAdd)
    
    assertTrue(result.isValid)
    assertEquals(ValidationResult.Valid, result)
  }
  
  @Test
  fun `validateHoleCardAddition returns Invalid for duplicate card`() {
    val duplicateCard = Card(Card.Rank.ACE, Card.Suit.SPADES)
    val selection = CardSelection(
      holeCards = listOf(duplicateCard)
    )
    
    val result = validationService.validateHoleCardAddition(selection, duplicateCard)
    
    assertFalse(result.isValid)
    assertTrue(result is ValidationResult.Invalid)
    assertEquals(ValidationError.DUPLICATE_CARD, (result as ValidationResult.Invalid).error)
  }
  
  @Test
  fun `validateHoleCardAddition returns Invalid when max hole cards exceeded`() {
    val selection = CardSelection(
      holeCards = listOf(
        Card(Card.Rank.ACE, Card.Suit.SPADES),
        Card(Card.Rank.KING, Card.Suit.HEARTS)
      )
    )
    val cardToAdd = Card(Card.Rank.QUEEN, Card.Suit.DIAMONDS)
    
    val result = validationService.validateHoleCardAddition(selection, cardToAdd)
    
    assertFalse(result.isValid)
    assertTrue(result is ValidationResult.Invalid)
    assertEquals(ValidationError.MAX_HOLE_CARDS_EXCEEDED, (result as ValidationResult.Invalid).error)
  }
  
  @Test
  fun `validateCommunityCardAddition returns Valid for valid addition`() {
    val selection = CardSelection(
      communityCards = listOf(
        Card(Card.Rank.TWO, Card.Suit.CLUBS),
        Card(Card.Rank.THREE, Card.Suit.DIAMONDS)
      )
    )
    val cardToAdd = Card(Card.Rank.FOUR, Card.Suit.HEARTS)
    
    val result = validationService.validateCommunityCardAddition(selection, cardToAdd)
    
    assertTrue(result.isValid)
    assertEquals(ValidationResult.Valid, result)
  }
  
  @Test
  fun `validateCommunityCardAddition returns Invalid for duplicate card`() {
    val duplicateCard = Card(Card.Rank.TWO, Card.Suit.CLUBS)
    val selection = CardSelection(
      holeCards = listOf(duplicateCard),
      communityCards = listOf(Card(Card.Rank.THREE, Card.Suit.DIAMONDS))
    )
    
    val result = validationService.validateCommunityCardAddition(selection, duplicateCard)
    
    assertFalse(result.isValid)
    assertTrue(result is ValidationResult.Invalid)
    assertEquals(ValidationError.DUPLICATE_CARD, (result as ValidationResult.Invalid).error)
  }
  
  @Test
  fun `validateCommunityCardAddition returns Invalid when max community cards exceeded`() {
    val selection = CardSelection(
      communityCards = listOf(
        Card(Card.Rank.TWO, Card.Suit.CLUBS),
        Card(Card.Rank.THREE, Card.Suit.DIAMONDS),
        Card(Card.Rank.FOUR, Card.Suit.HEARTS),
        Card(Card.Rank.FIVE, Card.Suit.SPADES),
        Card(Card.Rank.SIX, Card.Suit.CLUBS)
      )
    )
    val cardToAdd = Card(Card.Rank.SEVEN, Card.Suit.DIAMONDS)
    
    val result = validationService.validateCommunityCardAddition(selection, cardToAdd)
    
    assertFalse(result.isValid)
    assertTrue(result is ValidationResult.Invalid)
    assertEquals(ValidationError.MAX_COMMUNITY_CARDS_EXCEEDED, (result as ValidationResult.Invalid).error)
  }
  
  @Test
  fun `validateCardSelection returns Valid for valid selection`() {
    val selection = CardSelection(
      holeCards = listOf(
        Card(Card.Rank.ACE, Card.Suit.SPADES),
        Card(Card.Rank.KING, Card.Suit.HEARTS)
      ),
      communityCards = listOf(
        Card(Card.Rank.TWO, Card.Suit.CLUBS),
        Card(Card.Rank.THREE, Card.Suit.DIAMONDS),
        Card(Card.Rank.FOUR, Card.Suit.HEARTS)
      )
    )
    
    val result = validationService.validateCardSelection(selection)
    
    assertTrue(result.isValid)
    assertEquals(ValidationResult.Valid, result)
  }
  
  @Test
  fun `validateCardSelection returns Invalid for duplicate cards`() {
    val duplicateCard = Card(Card.Rank.ACE, Card.Suit.SPADES)
    val selection = CardSelection(
      holeCards = listOf(duplicateCard),
      communityCards = listOf(duplicateCard)
    )
    
    val result = validationService.validateCardSelection(selection)
    
    assertFalse(result.isValid)
    assertTrue(result is ValidationResult.Invalid)
    assertEquals(ValidationError.DUPLICATE_CARD, (result as ValidationResult.Invalid).error)
  }
  
  @Test
  fun `canAddCard returns true for valid hole card addition`() {
    val selection = CardSelection(
      holeCards = listOf(Card(Card.Rank.ACE, Card.Suit.SPADES))
    )
    val cardToAdd = Card(Card.Rank.KING, Card.Suit.HEARTS)
    
    val canAdd = validationService.canAddCard(selection, cardToAdd, isHoleCard = true)
    
    assertTrue(canAdd)
  }
  
  @Test
  fun `canAddCard returns false for invalid hole card addition`() {
    val selection = CardSelection(
      holeCards = listOf(
        Card(Card.Rank.ACE, Card.Suit.SPADES),
        Card(Card.Rank.KING, Card.Suit.HEARTS)
      )
    )
    val cardToAdd = Card(Card.Rank.QUEEN, Card.Suit.DIAMONDS)
    
    val canAdd = validationService.canAddCard(selection, cardToAdd, isHoleCard = true)
    
    assertFalse(canAdd)
  }
  
  @Test
  fun `getUnavailableCards returns all selected cards`() {
    val holeCard = Card(Card.Rank.ACE, Card.Suit.SPADES)
    val communityCard = Card(Card.Rank.KING, Card.Suit.HEARTS)
    val selection = CardSelection(
      holeCards = listOf(holeCard),
      communityCards = listOf(communityCard)
    )
    
    val unavailableCards = validationService.getUnavailableCards(selection)
    
    assertEquals(setOf(holeCard, communityCard), unavailableCards)
  }
  
  @Test
  fun `isReadyForCalculation returns true when hole cards and at least one community card`() {
    val selection = CardSelection(
      holeCards = listOf(
        Card(Card.Rank.ACE, Card.Suit.SPADES),
        Card(Card.Rank.KING, Card.Suit.HEARTS)
      ),
      communityCards = listOf(Card(Card.Rank.TWO, Card.Suit.CLUBS))
    )
    
    val isReady = validationService.isReadyForCalculation(selection)
    
    assertTrue(isReady)
  }
  
  @Test
  fun `isReadyForCalculation returns false when missing hole cards`() {
    val selection = CardSelection(
      holeCards = listOf(Card(Card.Rank.ACE, Card.Suit.SPADES)),
      communityCards = listOf(Card(Card.Rank.TWO, Card.Suit.CLUBS))
    )
    
    val isReady = validationService.isReadyForCalculation(selection)
    
    assertFalse(isReady)
  }
  
  @Test
  fun `isReadyForCalculation returns false when no community cards`() {
    val selection = CardSelection(
      holeCards = listOf(
        Card(Card.Rank.ACE, Card.Suit.SPADES),
        Card(Card.Rank.KING, Card.Suit.HEARTS)
      ),
      communityCards = emptyList()
    )
    
    val isReady = validationService.isReadyForCalculation(selection)
    
    assertFalse(isReady)
  }
  
  @Test
  fun `analyzeDuplicateAttempt returns null for non-duplicate card`() {
    val selection = CardSelection(
      holeCards = listOf(Card(Card.Rank.ACE, Card.Suit.SPADES))
    )
    val attemptedCard = Card(Card.Rank.KING, Card.Suit.HEARTS)
    
    val result = validationService.analyzeDuplicateAttempt(selection, attemptedCard)
    
    assertNull(result)
  }
  
  @Test
  fun `analyzeDuplicateAttempt returns hole card message for hole card duplicate`() {
    val duplicateCard = Card(Card.Rank.ACE, Card.Suit.SPADES)
    val selection = CardSelection(
      holeCards = listOf(duplicateCard)
    )
    
    val result = validationService.analyzeDuplicateAttempt(selection, duplicateCard)
    
    assertEquals("This card is already selected as a hole card", result)
  }
  
  @Test
  fun `analyzeDuplicateAttempt returns community card message for community card duplicate`() {
    val duplicateCard = Card(Card.Rank.ACE, Card.Suit.SPADES)
    val selection = CardSelection(
      communityCards = listOf(duplicateCard)
    )
    
    val result = validationService.analyzeDuplicateAttempt(selection, duplicateCard)
    
    assertEquals("This card is already selected as a community card", result)
  }
}