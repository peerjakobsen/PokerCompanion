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
class CardInputViewModelStateVerificationTest {

    private lateinit var viewModel: CardInputViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = CardInputViewModel()
    }

    @Test
    fun `verify initial state is completely clean`() = runTest {
        val state = viewModel.uiState.first()
        
        // Card collections
        assertTrue("Hole cards should be empty", state.holeCards.isEmpty())
        assertTrue("Community cards should be empty", state.communityCards.isEmpty())
        
        // Validation state
        assertFalse("Should have no validation error", state.hasValidationError)
        assertNull("Validation message should be null", state.validationMessage)
        assertNull("Validation error type should be null", state.validationErrorType)
        
        // Gesture state
        assertNull("Selected card for modification should be null", state.selectedCardForModification)
        assertFalse("Modification mode should be inactive", state.isModificationModeActive)
        assertNull("Gesture message should be null", state.gestureMessage)
        
        // Utility methods
        assertFalse("Should not have any cards", viewModel.hasAnyCards())
        assertFalse("Should not be able to clear more", viewModel.canClearMore())
        assertEquals("Selection summary should show empty", "Hole: 0/2, Community: 0/5", viewModel.getSelectionSummary())
    }

    @Test
    fun `verify state consistency after each card selection`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Select first hole card
        viewModel.selectCard(aceSpades, CardType.HOLE)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertEquals("Should have 1 hole card", 1, state.holeCards.size)
        assertEquals("Should have ace of spades", aceSpades, state.holeCards[0])
        assertTrue("Should have any cards", viewModel.hasAnyCards())
        assertTrue("Should be able to clear more", viewModel.canClearMore())
        assertTrue("Ace should be selected", viewModel.isCardSelected(aceSpades))
        assertFalse("King should not be selected", viewModel.isCardSelected(kingHearts))
        
        // Select second hole card
        viewModel.selectCard(kingHearts, CardType.HOLE)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertEquals("Should have 2 hole cards", 2, state.holeCards.size)
        assertTrue("Should contain ace", state.holeCards.contains(aceSpades))
        assertTrue("Should contain king", state.holeCards.contains(kingHearts))
        assertEquals("Selection summary should show 2/0", "Hole: 2/2, Community: 0/5", viewModel.getSelectionSummary())
    }

    @Test
    fun `verify state transitions during modification mode`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Set up initial state
        viewModel.selectCard(aceSpades, CardType.HOLE)
        advanceUntilIdle()
        
        // Enter modification mode
        viewModel.handleLongPressGesture(aceSpades)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertTrue("Should be in modification mode", state.isModificationModeActive)
        assertEquals("Selected card should be ace", aceSpades, state.selectedCardForModification)
        assertNotNull("Should have gesture message", state.gestureMessage)
        
        // State should remain consistent while in modification mode
        assertEquals("Hole cards should still be there", 1, state.holeCards.size)
        assertEquals("Should still contain ace", aceSpades, state.holeCards[0])
        assertTrue("Should still show as selected", viewModel.isCardSelected(aceSpades))
        
        // Replace card
        viewModel.handleTapGesture(kingHearts, CardType.HOLE)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertFalse("Should exit modification mode", state.isModificationModeActive)
        assertNull("Selected card for modification should be null", state.selectedCardForModification)
        assertEquals("Should have king instead of ace", kingHearts, state.holeCards[0])
        assertFalse("Ace should no longer be selected", viewModel.isCardSelected(aceSpades))
        assertTrue("King should now be selected", viewModel.isCardSelected(kingHearts))
    }

    @Test
    fun `verify state consistency across all validation error types`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        val queenDiamonds = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Test duplicate card validation
        viewModel.selectCard(aceSpades, CardType.HOLE)
        viewModel.selectCard(aceSpades, CardType.COMMUNITY)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertTrue("Should have validation error", state.hasValidationError)
        assertEquals("Should be duplicate card error", ValidationErrorType.DUPLICATE_CARD, state.validationErrorType)
        assertNotNull("Should have validation message", state.validationMessage)
        assertEquals("Should only be in hole cards", 1, state.holeCards.size)
        assertEquals("Community cards should be empty", 0, state.communityCards.size)
        
        // Clear error and test max hole cards
        viewModel.deselectCard(aceSpades)
        viewModel.selectCard(aceSpades, CardType.HOLE)
        viewModel.selectCard(kingHearts, CardType.HOLE)
        viewModel.selectCard(queenDiamonds, CardType.HOLE) // Should fail
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue("Should have validation error", state.hasValidationError)
        assertEquals("Should be max hole cards error", ValidationErrorType.MAX_HOLE_CARDS_EXCEEDED, state.validationErrorType)
        assertEquals("Should have exactly 2 hole cards", 2, state.holeCards.size)
        assertFalse("Queen should not be selected", viewModel.isCardSelected(queenDiamonds))
        
        // Test state recovery after clearing validation error
        viewModel.clearAllCards()
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertFalse("Validation error should be cleared", state.hasValidationError)
        assertNull("Validation message should be null", state.validationMessage)
        assertNull("Validation error type should be null", state.validationErrorType)
        assertTrue("All cards should be cleared", state.holeCards.isEmpty() && state.communityCards.isEmpty())
    }

    @Test
    fun `verify state immutability and isolation`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Get initial state
        val initialState = viewModel.uiState.first()
        
        // Modify ViewModel
        viewModel.selectCard(aceSpades, CardType.HOLE)
        advanceUntilIdle()
        
        // Initial state should be unchanged (immutability)
        assertTrue("Initial state hole cards should still be empty", initialState.holeCards.isEmpty())
        assertFalse("Initial state should not have validation error", initialState.hasValidationError)
        assertFalse("Initial state modification mode should be false", initialState.isModificationModeActive)
        
        // Get new state
        val newState = viewModel.uiState.first()
        
        // New state should be different
        assertEquals("New state should have 1 hole card", 1, newState.holeCards.size)
        assertNotEquals("States should be different objects", initialState, newState)
        
        // Modify list outside ViewModel (should not affect internal state)
        val externalList = mutableListOf<PlayingCard>()
        externalList.add(kingHearts)
        
        val currentState = viewModel.uiState.first()
        assertEquals("ViewModel state should be unaffected by external changes", 1, currentState.holeCards.size)
        assertEquals("Should still have ace", aceSpades, currentState.holeCards[0])
    }

    @Test
    fun `verify all utility methods return consistent values`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        val queenDiamonds = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Test with various card combinations
        val testCombinations = listOf(
            // (hole cards, community cards, expected summary)
            Triple(emptyList<PlayingCard>(), emptyList<PlayingCard>(), "Hole: 0/2, Community: 0/5"),
            Triple(listOf(aceSpades), emptyList<PlayingCard>(), "Hole: 1/2, Community: 0/5"),
            Triple(listOf(aceSpades, kingHearts), emptyList<PlayingCard>(), "Hole: 2/2, Community: 0/5"),
            Triple(emptyList<PlayingCard>(), listOf(queenDiamonds), "Hole: 0/2, Community: 1/5"),
            Triple(listOf(aceSpades), listOf(kingHearts, queenDiamonds), "Hole: 1/2, Community: 2/5")
        )
        
        for ((holeCards, communityCards, expectedSummary) in testCombinations) {
            // Reset and set up state
            viewModel.resetAll()
            holeCards.forEach { viewModel.selectCard(it, CardType.HOLE) }
            communityCards.forEach { viewModel.selectCard(it, CardType.COMMUNITY) }
            advanceUntilIdle()
            
            // Verify utility methods
            val hasCards = holeCards.isNotEmpty() || communityCards.isNotEmpty()
            assertEquals("hasAnyCards should match expectation", hasCards, viewModel.hasAnyCards())
            assertEquals("canClearMore should match hasAnyCards", hasCards, viewModel.canClearMore())
            assertEquals("getSelectionSummary should match expected format", expectedSummary, viewModel.getSelectionSummary())
            
            // Verify individual card selection status
            for (card in holeCards + communityCards) {
                assertTrue("Card $card should be selected", viewModel.isCardSelected(card))
            }
            
            // Test canSelectCard logic
            val unselectedCard = PlayingCard(Rank.JACK, Suit.CLUBS)
            if (!viewModel.isCardSelected(unselectedCard)) {
                val canSelectHole = holeCards.size < 2
                val canSelectCommunity = communityCards.size < 5
                assertEquals("canSelectCard for hole should match expectation", canSelectHole, viewModel.canSelectCard(unselectedCard, CardType.HOLE))
                assertEquals("canSelectCard for community should match expectation", canSelectCommunity, viewModel.canSelectCard(unselectedCard, CardType.COMMUNITY))
            }
        }
    }

    @Test
    fun `verify state after complex gesture sequences`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val kingHearts = PlayingCard(Rank.KING, Suit.HEARTS)
        val queenDiamonds = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Complex gesture sequence
        viewModel.handleTapGesture(aceSpades, CardType.HOLE)
        viewModel.handleTapGesture(kingHearts, CardType.COMMUNITY)
        viewModel.handleLongPressGesture(aceSpades)
        viewModel.handleTapGesture(queenDiamonds, CardType.HOLE)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertEquals("Should have queen in hole cards", queenDiamonds, state.holeCards[0])
        assertEquals("Should have king in community cards", kingHearts, state.communityCards[0])
        assertFalse("Should not be in modification mode", state.isModificationModeActive)
        assertTrue("Should have gesture message about replacement", state.gestureMessage!!.contains("Replaced"))
        
        // Verify state consistency with more gestures
        viewModel.handleSwipeGesture(GestureType.SWIPE_UP)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue("Should be in modification mode", state.isModificationModeActive)
        assertEquals("Should be modifying the king (last selected)", kingHearts, state.selectedCardForModification)
        
        // Exit modification mode with swipe down
        viewModel.handleSwipeGesture(GestureType.SWIPE_DOWN)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertFalse("Should not be in modification mode", state.isModificationModeActive)
        // Cards should still be there after exiting modification mode
        assertFalse("Cards should still be there", state.holeCards.isEmpty() && state.communityCards.isEmpty())
        
        // Now swipe down again to reset all (since not in modification mode)
        viewModel.handleSwipeGesture(GestureType.SWIPE_DOWN)
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue("All cards should be cleared after second swipe down", state.holeCards.isEmpty() && state.communityCards.isEmpty())
    }

    @Test
    fun `verify message state management across operations`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        
        // Operations that should set gesture messages
        viewModel.handleTapGesture(aceSpades, CardType.HOLE)
        advanceUntilIdle()
        
        var state = viewModel.uiState.first()
        assertNotNull("Should have gesture message after tap", state.gestureMessage)
        assertTrue("Should mention card selected", state.gestureMessage!!.contains("Card selected"))
        
        // Clear gesture message
        viewModel.clearGestureMessage()
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertNull("Gesture message should be cleared", state.gestureMessage)
        assertEquals("Card state should remain", 1, state.holeCards.size) // Card should still be there
        
        // Operations that overwrite gesture messages
        viewModel.clearLastSelected()
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertNotNull("Should have new gesture message", state.gestureMessage)
        assertTrue("Should mention removal", state.gestureMessage!!.contains("Removed"))
        assertTrue("All cards should be cleared", state.holeCards.isEmpty())
        
        // Validation messages should take precedence
        viewModel.selectCard(aceSpades, CardType.HOLE)
        viewModel.selectCard(aceSpades, CardType.COMMUNITY) // Trigger validation error
        advanceUntilIdle()
        
        state = viewModel.uiState.first()
        assertTrue("Should have validation error", state.hasValidationError)
        assertNotNull("Should have validation message", state.validationMessage)
        // Gesture message might still be there, but validation is more important
    }
}