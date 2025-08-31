package com.example.pokercompanion.viewmodel

import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
import com.example.pokercompanion.service.ValidationErrorType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class CardInputViewModelIntegrationTest {

    private lateinit var viewModel: CardInputViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = CardInputViewModel()
    }

    @Test
    fun `complete poker hand selection workflow`() = runTest {
        // Test a complete workflow: select hole cards, then community cards
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        val queenDiamonds = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        val jackClubs = PlayingCard(Rank.JACK, Suit.CLUBS)
        val tenSpades = PlayingCard(Rank.TEN, Suit.SPADES)
        
        // Select hole cards
        viewModel.selectCard(aceSpades, CardType.HOLE)
        viewModel.selectCard(kingHearts, CardType.HOLE)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertEquals(2, state.holeCards.size)
        assertEquals(0, state.communityCards.size)
        assertFalse(state.hasValidationError)
        
        // Select community cards
        viewModel.selectCard(queenDiamonds, CardType.COMMUNITY)
        viewModel.selectCard(jackClubs, CardType.COMMUNITY)
        viewModel.selectCard(tenSpades, CardType.COMMUNITY)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertEquals(2, state.holeCards.size)
        assertEquals(3, state.communityCards.size)
        assertFalse(state.hasValidationError)
        
        // Verify selection summary
        val summary = viewModel.getSelectionSummary()
        assertEquals("Hole: 2/2, Community: 3/5", summary)
    }

    @Test
    fun `validation integration across different operations`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        
        // Normal selection
        viewModel.selectCard(aceSpades, CardType.HOLE)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertFalse(state.hasValidationError)
        
        // Try to select duplicate
        viewModel.selectCard(aceSpades, CardType.COMMUNITY)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue(state.hasValidationError)
        assertEquals(ValidationErrorType.DUPLICATE_CARD, state.validationErrorType)
        
        // Clear the error by deselecting
        viewModel.deselectCard(aceSpades)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertFalse(state.hasValidationError)
        assertTrue(state.holeCards.isEmpty())
    }

    @Test
    fun `gesture and validation integration`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Use gesture to select card
        viewModel.handleTapGesture(aceSpades, CardType.HOLE)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertTrue(state.gestureMessage!!.contains("Card selected"))
        
        // Long press to enter modification mode
        viewModel.handleLongPressGesture(aceSpades)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue(state.isModificationModeActive)
        assertEquals(aceSpades, state.selectedCardForModification)
        
        // Replace card using tap gesture
        viewModel.handleTapGesture(kingHearts, CardType.HOLE)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertFalse(state.isModificationModeActive)
        assertEquals(1, state.holeCards.size)
        assertEquals(kingHearts, state.holeCards.first())
        assertTrue(state.gestureMessage!!.contains("Replaced"))
    }

    @Test
    fun `clear operations integration with validation`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        val queenDiamonds = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Select cards
        viewModel.selectCard(aceSpades, CardType.HOLE)
        viewModel.selectCard(kingHearts, CardType.HOLE)
        viewModel.selectCard(queenDiamonds, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Clear by type
        viewModel.clearCardsByType(CardType.HOLE)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertEquals(1, state.communityCards.size)
        
        // Clear by suit
        viewModel.clearBySuit(Suit.DIAMONDS)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue(state.communityCards.isEmpty())
        assertTrue(state.gestureMessage!!.contains("Removed 1 Diamonds cards"))
    }

    @Test
    fun `maximum card limits validation integration`() = runTest {
        val cards = listOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.KING, Suit.HEARTS),
            PlayingCard(Rank.QUEEN, Suit.DIAMONDS),
            PlayingCard(Rank.JACK, Suit.CLUBS),
            PlayingCard(Rank.TEN, Suit.SPADES),
            PlayingCard(Rank.NINE, Suit.HEARTS),
            PlayingCard(Rank.EIGHT, Suit.DIAMONDS)
        )
        
        // Select maximum hole cards
        viewModel.selectCard(cards[0], CardType.HOLE)
        viewModel.selectCard(cards[1], CardType.HOLE)
        advanceUntilIdle()
        
        // Try to select one more hole card
        viewModel.selectCard(cards[2], CardType.HOLE)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertEquals(2, state.holeCards.size)
        assertTrue(state.hasValidationError)
        assertEquals(ValidationErrorType.MAX_HOLE_CARDS_EXCEEDED, state.validationErrorType)
        
        // Select maximum community cards
        viewModel.selectCard(cards[2], CardType.COMMUNITY)
        viewModel.selectCard(cards[3], CardType.COMMUNITY)
        viewModel.selectCard(cards[4], CardType.COMMUNITY)
        viewModel.selectCard(cards[5], CardType.COMMUNITY)
        viewModel.selectCard(cards[6], CardType.COMMUNITY)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertEquals(5, state.communityCards.size)
        assertFalse(state.hasValidationError) // Previous error should be cleared
        
        // Try to select one more community card
        val extraCard = PlayingCard(Rank.SEVEN, Suit.CLUBS)
        viewModel.selectCard(extraCard, CardType.COMMUNITY)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertEquals(5, state.communityCards.size)
        assertTrue(state.hasValidationError)
        assertEquals(ValidationErrorType.MAX_COMMUNITY_CARDS_EXCEEDED, state.validationErrorType)
    }

    @Test
    fun `swipe gesture integration workflow`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        val queenDiamonds = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Select cards
        viewModel.selectCard(aceSpades, CardType.HOLE)
        viewModel.selectCard(kingHearts, CardType.COMMUNITY)
        viewModel.selectCard(queenDiamonds, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Swipe up to enter modification mode on last selected
        viewModel.handleSwipeGesture(GestureType.SWIPE_UP)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertTrue(state.isModificationModeActive)
        assertEquals(queenDiamonds, state.selectedCardForModification)
        
        // Swipe down to exit modification mode
        viewModel.handleSwipeGesture(GestureType.SWIPE_DOWN)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertFalse(state.isModificationModeActive)
        assertTrue(state.gestureMessage!!.contains("Exited modify mode"))
        
        // Swipe left to clear hole cards
        viewModel.handleSwipeGesture(GestureType.SWIPE_LEFT)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertEquals(2, state.communityCards.size)
        
        // Swipe right to clear community cards
        viewModel.handleSwipeGesture(GestureType.SWIPE_RIGHT)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue(state.communityCards.isEmpty())
    }

    @Test
    fun `modification mode validation integration`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        val queenDiamonds = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Set up initial state
        viewModel.selectCard(aceSpades, CardType.HOLE)
        viewModel.selectCard(kingHearts, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Enter modification mode
        viewModel.handleLongPressGesture(aceSpades)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertTrue(state.isModificationModeActive)
        
        // Try to replace with already selected card (should fail validation)
        viewModel.handleTapGesture(kingHearts, CardType.HOLE)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue(state.hasValidationError)
        assertTrue(state.gestureMessage!!.contains("Cannot replace"))
        assertTrue(state.isModificationModeActive) // Should remain in modification mode
        
        // Replace with valid card
        viewModel.handleTapGesture(queenDiamonds, CardType.HOLE)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertFalse(state.hasValidationError)
        assertFalse(state.isModificationModeActive)
        assertEquals(queenDiamonds, state.holeCards.first())
        assertTrue(state.gestureMessage!!.contains("Replaced"))
    }

    @Test
    fun `complete reset operations integration`() = runTest {
        val cards = listOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.KING, Suit.HEARTS),
            PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        )
        
        // Set up complex state
        viewModel.selectCard(cards[0], CardType.HOLE)
        viewModel.selectCard(cards[1], CardType.COMMUNITY)
        viewModel.handleLongPressGesture(cards[0]) // Enter modification mode
        // Try to select duplicate card to create validation error
        viewModel.selectCard(cards[1], CardType.HOLE) // This should create duplicate error
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertTrue(viewModel.hasAnyCards())
        assertTrue(state.isModificationModeActive)
        assertTrue(state.hasValidationError)
        
        // Smart reset should clear everything
        viewModel.smartReset()
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertFalse(viewModel.hasAnyCards())
        assertFalse(state.isModificationModeActive)
        assertFalse(state.hasValidationError)
        assertNull(state.selectedCardForModification)
        assertTrue(state.gestureMessage!!.contains("Smart reset"))
    }

    @Test
    fun `utility methods integration with state changes`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Initially empty
        assertFalse(viewModel.hasAnyCards())
        assertFalse(viewModel.canClearMore())
        assertFalse(viewModel.isCardSelected(aceSpades))
        assertEquals("Hole: 0/2, Community: 0/5", viewModel.getSelectionSummary())
        
        // Add some cards
        viewModel.selectCard(aceSpades, CardType.HOLE)
        viewModel.selectCard(kingHearts, CardType.COMMUNITY)
        advanceUntilIdle()
        
        assertTrue(viewModel.hasAnyCards())
        assertTrue(viewModel.canClearMore())
        assertTrue(viewModel.isCardSelected(aceSpades))
        assertTrue(viewModel.isCardSelected(kingHearts))
        assertEquals("Hole: 1/2, Community: 1/5", viewModel.getSelectionSummary())
        
        // Test canSelectCard utility
        val queenDiamonds = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        assertTrue(viewModel.canSelectCard(queenDiamonds, CardType.HOLE))
        assertTrue(viewModel.canSelectCard(queenDiamonds, CardType.COMMUNITY))
        assertFalse(viewModel.canSelectCard(aceSpades, CardType.COMMUNITY)) // Duplicate
    }

    @Test
    fun `error state persistence and clearing integration`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        
        // Create duplicate card error
        viewModel.selectCard(aceSpades, CardType.HOLE)
        viewModel.selectCard(aceSpades, CardType.COMMUNITY)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertTrue(state.hasValidationError)
        assertNotNull(state.validationMessage)
        assertEquals(ValidationErrorType.DUPLICATE_CARD, state.validationErrorType)
        
        // Error should persist across other operations that don't clear it
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        assertTrue(viewModel.canSelectCard(kingHearts, CardType.HOLE))
        
        // Clear gesture message but validation error should remain
        viewModel.clearGestureMessage()
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue(state.hasValidationError) // Validation error should remain
        assertNull(state.gestureMessage) // Gesture message should be cleared
        
        // Operations that clear validation state
        viewModel.deselectCard(aceSpades)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertFalse(state.hasValidationError)
        assertNull(state.validationMessage)
        assertNull(state.validationErrorType)
    }

    @Test
    fun `double tap gesture integration with all states`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Double tap to quick select
        viewModel.handleDoubleTapGesture(aceSpades, CardType.HOLE)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertEquals(aceSpades, state.holeCards.first())
        assertTrue(state.gestureMessage!!.contains("Quick select"))
        
        // Double tap on selected card to enter modification mode
        viewModel.handleDoubleTapGesture(aceSpades, CardType.HOLE)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue(state.isModificationModeActive)
        assertEquals(aceSpades, state.selectedCardForModification)
        assertTrue(state.gestureMessage!!.contains("Modify"))
        
        // Now use regular tap to replace in modification mode
        viewModel.handleTapGesture(kingHearts, CardType.HOLE)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertFalse(state.isModificationModeActive)
        assertEquals(kingHearts, state.holeCards.first())
    }
}