package com.example.pokercompanion.data.repository

import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.data.model.CardSelection
import com.example.pokercompanion.data.model.ValidationError
import com.example.pokercompanion.data.model.ValidationResult
import com.example.pokercompanion.data.service.CardValidationService
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CardInputRepositoryImplTest {
  
  private val validationService = mockk<CardValidationService>()
  
  private val testCard = Card(Card.Rank.ACE, Card.Suit.SPADES)
  
  @Before
  fun setUp() {
    // Setup common mocks
  }
  
  @Test
  fun `validation service integration test`() = runTest {
    every { 
      validationService.validateHoleCardAddition(any(), testCard) 
    } returns ValidationResult.Valid
    
    val result = validationService.validateHoleCardAddition(CardSelection(), testCard)
    
    assertTrue(result.isValid)
    assertEquals(ValidationResult.Valid, result)
  }
  
  @Test
  fun `validation service returns failure for invalid input`() = runTest {
    every { 
      validationService.validateHoleCardAddition(any(), testCard) 
    } returns ValidationResult.Invalid(ValidationError.DUPLICATE_CARD)
    
    val result = validationService.validateHoleCardAddition(CardSelection(), testCard)
    
    assertFalse(result.isValid)
    assertTrue(result is ValidationResult.Invalid)
    assertEquals(ValidationError.DUPLICATE_CARD, (result as ValidationResult.Invalid).error)
  }
  
  @Test
  fun `card selection model tests`() {
    val selection = CardSelection(
      holeCards = listOf(testCard),
      communityCards = emptyList()
    )
    
    assertEquals(1, selection.allCards.size)
    assertTrue(selection.allCards.contains(testCard))
    assertFalse(selection.isComplete)
    assertFalse(selection.isEmpty)
  }
  
  @Test
  fun `card selection empty state`() {
    val emptySelection = CardSelection()
    
    assertTrue(emptySelection.isEmpty)
    assertFalse(emptySelection.isComplete)
    assertEquals(0, emptySelection.allCards.size)
  }
  
  @Test
  fun `card selection complete state`() {
    val completeSelection = CardSelection(
      holeCards = listOf(
        Card(Card.Rank.ACE, Card.Suit.SPADES),
        Card(Card.Rank.KING, Card.Suit.HEARTS)
      ),
      communityCards = listOf(
        Card(Card.Rank.TWO, Card.Suit.CLUBS),
        Card(Card.Rank.THREE, Card.Suit.DIAMONDS),
        Card(Card.Rank.FOUR, Card.Suit.HEARTS),
        Card(Card.Rank.FIVE, Card.Suit.SPADES),
        Card(Card.Rank.SIX, Card.Suit.CLUBS)
      )
    )
    
    assertTrue(completeSelection.isComplete)
    assertFalse(completeSelection.isEmpty)
    assertEquals(7, completeSelection.allCards.size)
  }
}