package com.example.pokercompanion.data.integration

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.test.core.app.ApplicationProvider
import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.data.model.CardSelection
import com.example.pokercompanion.data.repository.CardInputRepositoryImpl
import com.example.pokercompanion.data.service.CardValidationService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

private val Context.testDataStore: DataStore<Preferences> by preferencesDataStore(name = "test_card_input")

class DataLayerIntegrationTest {
  
  private lateinit var repository: CardInputRepositoryImpl
  private lateinit var validationService: CardValidationService
  private lateinit var dataStore: DataStore<Preferences>
  
  private val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = false
    coerceInputValues = true
  }
  
  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    dataStore = context.testDataStore
    validationService = CardValidationService()
    repository = CardInputRepositoryImpl(dataStore, validationService, json)
  }
  
  @Test
  fun testCompleteCardSelectionWorkflow() = runTest {
    // Start with empty selection
    val initialSelection = repository.observeCardSelection().first()
    assertTrue(initialSelection.isEmpty)
    
    // Add first hole card
    val holeCard1 = Card(Card.Rank.ACE, Card.Suit.SPADES)
    val result1 = repository.addHoleCard(holeCard1)
    assertTrue(result1.isSuccess)
    
    // Verify the card was added
    val selectionAfterFirst = repository.observeCardSelection().first()
    assertEquals(1, selectionAfterFirst.holeCards.size)
    assertTrue(selectionAfterFirst.holeCards.contains(holeCard1))
    
    // Add second hole card
    val holeCard2 = Card(Card.Rank.KING, Card.Suit.HEARTS)
    val result2 = repository.addHoleCard(holeCard2)
    assertTrue(result2.isSuccess)
    
    // Verify both hole cards are present
    val selectionAfterSecond = repository.observeCardSelection().first()
    assertEquals(2, selectionAfterSecond.holeCards.size)
    assertTrue(selectionAfterSecond.holeCards.contains(holeCard1))
    assertTrue(selectionAfterSecond.holeCards.contains(holeCard2))
    
    // Try to add a third hole card (should fail)
    val holeCard3 = Card(Card.Rank.QUEEN, Card.Suit.DIAMONDS)
    val result3 = repository.addHoleCard(holeCard3)
    assertTrue(result3.isFailure)
    
    // Add community cards
    val communityCard1 = Card(Card.Rank.TWO, Card.Suit.CLUBS)
    val communityResult1 = repository.addCommunityCard(communityCard1)
    assertTrue(communityResult1.isSuccess)
    
    // Verify community card was added
    val selectionWithCommunity = repository.observeCardSelection().first()
    assertEquals(2, selectionWithCommunity.holeCards.size)
    assertEquals(1, selectionWithCommunity.communityCards.size)
    assertTrue(selectionWithCommunity.communityCards.contains(communityCard1))
    
    // Test duplicate card validation
    val duplicateResult = repository.addCommunityCard(holeCard1)
    assertTrue(duplicateResult.isFailure)
    
    // Test clearing specific card types
    val clearHoleResult = repository.clearHoleCards()
    assertTrue(clearHoleResult.isSuccess)
    
    val selectionAfterClearHole = repository.observeCardSelection().first()
    assertTrue(selectionAfterClearHole.holeCards.isEmpty())
    assertEquals(1, selectionAfterClearHole.communityCards.size)
    
    // Test clearing all cards
    val clearAllResult = repository.clearAllCards()
    assertTrue(clearAllResult.isSuccess)
    
    val finalSelection = repository.observeCardSelection().first()
    assertTrue(finalSelection.isEmpty)
  }
  
  @Test
  fun testCardValidationIntegration() = runTest {
    // Test maximum community cards
    val cards = listOf(
      Card(Card.Rank.TWO, Card.Suit.CLUBS),
      Card(Card.Rank.THREE, Card.Suit.DIAMONDS),
      Card(Card.Rank.FOUR, Card.Suit.HEARTS),
      Card(Card.Rank.FIVE, Card.Suit.SPADES),
      Card(Card.Rank.SIX, Card.Suit.CLUBS),
      Card(Card.Rank.SEVEN, Card.Suit.DIAMONDS) // This should fail
    )
    
    // Add 5 community cards successfully
    for (i in 0..4) {
      val result = repository.addCommunityCard(cards[i])
      assertTrue("Failed to add card ${i + 1}", result.isSuccess)
    }
    
    // The 6th card should fail
    val sixthCardResult = repository.addCommunityCard(cards[5])
    assertTrue(sixthCardResult.isFailure)
    
    // Verify we have exactly 5 community cards
    val finalSelection = repository.observeCardSelection().first()
    assertEquals(5, finalSelection.communityCards.size)
  }
  
  @Test
  fun testDataPersistence() = runTest {
    // Add some cards
    val holeCard = Card(Card.Rank.ACE, Card.Suit.SPADES)
    val communityCard = Card(Card.Rank.KING, Card.Suit.HEARTS)
    
    repository.addHoleCard(holeCard)
    repository.addCommunityCard(communityCard)
    
    // Create new repository instance (simulating app restart)
    val newRepository = CardInputRepositoryImpl(dataStore, validationService, json)
    
    // Verify data is persisted
    val persistedSelection = newRepository.getCardSelection()
    assertTrue(persistedSelection.holeCards.contains(holeCard))
    assertTrue(persistedSelection.communityCards.contains(communityCard))
  }
  
  @Test
  fun testValidationServiceIntegration() = runTest {
    val selection = CardSelection(
      holeCards = listOf(Card(Card.Rank.ACE, Card.Suit.SPADES)),
      communityCards = listOf(Card(Card.Rank.KING, Card.Suit.HEARTS))
    )
    
    // Test that validation service correctly identifies available cards
    val unavailableCards = validationService.getUnavailableCards(selection)
    assertEquals(2, unavailableCards.size)
    
    // Test ready for calculation
    assertTrue(validationService.isReadyForCalculation(selection))
    
    // Test duplicate analysis
    val duplicateMessage = validationService.analyzeDuplicateAttempt(
      selection, 
      Card(Card.Rank.ACE, Card.Suit.SPADES)
    )
    assertNotNull(duplicateMessage)
    assertEquals("This card is already selected as a hole card", duplicateMessage)
  }
}