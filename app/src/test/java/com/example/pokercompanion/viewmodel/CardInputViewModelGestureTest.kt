package com.example.pokercompanion.viewmodel

import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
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
class CardInputViewModelGestureTest {

    private lateinit var viewModel: CardInputViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = CardInputViewModel()
    }

    @Test
    fun `handleTapGesture selects unselected card`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        viewModel.handleTapGesture(card, CardType.HOLE)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertEquals(card, state.holeCards.first())
        assertTrue(state.gestureMessage!!.contains("Card selected"))
    }

    @Test
    fun `handleTapGesture deselects selected card`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        // First select the card
        viewModel.selectCard(card, CardType.HOLE)
        advanceUntilIdle()
        
        // Then tap to deselect
        viewModel.handleTapGesture(card, CardType.HOLE)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertTrue(state.gestureMessage!!.contains("Card deselected"))
    }

    @Test
    fun `handleLongPressGesture enters modification mode for selected card`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        // First select the card
        viewModel.selectCard(card, CardType.HOLE)
        advanceUntilIdle()
        
        // Then long press
        viewModel.handleLongPressGesture(card)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.isModificationModeActive)
        assertEquals(card, state.selectedCardForModification)
        assertTrue(state.gestureMessage!!.contains("Modify"))
    }

    @Test
    fun `handleLongPressGesture shows info for unselected card`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        viewModel.handleLongPressGesture(card)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertFalse(state.isModificationModeActive)
        assertNull(state.selectedCardForModification)
        assertTrue(state.gestureMessage!!.contains("Ace of Spades"))
    }

    @Test
    fun `handleTapGesture in modification mode replaces card`() = runTest {
        val originalCard = PlayingCard(Rank.ACE, Suit.SPADES)
        val newCard = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Select and enter modification mode
        viewModel.selectCard(originalCard, CardType.HOLE)
        viewModel.handleLongPressGesture(originalCard)
        advanceUntilIdle()
        
        // Tap new card to replace
        viewModel.handleTapGesture(newCard, CardType.HOLE)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertFalse(state.isModificationModeActive)
        assertEquals(1, state.holeCards.size)
        assertEquals(newCard, state.holeCards.first())
        assertTrue(state.gestureMessage!!.contains("Replaced"))
    }

    @Test
    fun `handleSwipeGesture SWIPE_LEFT removes selected card`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        // First select the card
        viewModel.selectCard(card, CardType.HOLE)
        advanceUntilIdle()
        
        // Then swipe left on it
        viewModel.handleSwipeGesture(GestureType.SWIPE_LEFT, card)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertTrue(state.gestureMessage!!.contains("Card removed"))
    }

    @Test
    fun `handleSwipeGesture SWIPE_LEFT on empty area clears hole cards`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Select some hole cards
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.HOLE)
        advanceUntilIdle()
        
        // Swipe left on empty area
        viewModel.handleSwipeGesture(GestureType.SWIPE_LEFT)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertTrue(state.gestureMessage!!.contains("Hole cards cleared"))
    }

    @Test
    fun `handleSwipeGesture SWIPE_RIGHT on empty area clears community cards`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Select some community cards
        viewModel.selectCard(card1, CardType.COMMUNITY)
        viewModel.selectCard(card2, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Swipe right on empty area
        viewModel.handleSwipeGesture(GestureType.SWIPE_RIGHT)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.communityCards.isEmpty())
        assertTrue(state.gestureMessage!!.contains("Community cards cleared"))
    }

    @Test
    fun `handleSwipeGesture SWIPE_UP enters modification mode for last selected card`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        // First select a card
        viewModel.selectCard(card, CardType.HOLE)
        advanceUntilIdle()
        
        // Swipe up
        viewModel.handleSwipeGesture(GestureType.SWIPE_UP)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.isModificationModeActive)
        assertEquals(card, state.selectedCardForModification)
        assertTrue(state.gestureMessage!!.contains("Modify mode"))
    }

    @Test
    fun `handleSwipeGesture SWIPE_DOWN exits modification mode`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        // Enter modification mode
        viewModel.selectCard(card, CardType.HOLE)
        viewModel.handleLongPressGesture(card)
        advanceUntilIdle()
        
        // Swipe down to exit
        viewModel.handleSwipeGesture(GestureType.SWIPE_DOWN)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertFalse(state.isModificationModeActive)
        assertNull(state.selectedCardForModification)
        assertTrue(state.gestureMessage!!.contains("Exited modify mode"))
    }

    @Test
    fun `handleSwipeGesture SWIPE_DOWN resets all when not in modification mode`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        // Select some cards
        viewModel.selectCard(card, CardType.HOLE)
        advanceUntilIdle()
        
        // Swipe down to reset
        viewModel.handleSwipeGesture(GestureType.SWIPE_DOWN)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertTrue(state.communityCards.isEmpty())
        assertTrue(state.gestureMessage!!.contains("All cards cleared"))
    }

    @Test
    fun `handleDoubleTapGesture quick selects unselected card`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        viewModel.handleDoubleTapGesture(card, CardType.HOLE)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertEquals(card, state.holeCards.first())
        assertTrue(state.gestureMessage!!.contains("Quick select"))
    }

    @Test
    fun `handleDoubleTapGesture enters modification mode for selected card`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        // First select the card
        viewModel.selectCard(card, CardType.HOLE)
        advanceUntilIdle()
        
        // Then double tap
        viewModel.handleDoubleTapGesture(card, CardType.HOLE)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.isModificationModeActive)
        assertEquals(card, state.selectedCardForModification)
        assertTrue(state.gestureMessage!!.contains("Modify"))
    }

    @Test
    fun `clearGestureMessage clears the gesture message`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        // Generate a gesture message
        viewModel.handleTapGesture(card, CardType.HOLE)
        advanceUntilIdle()
        
        val stateWithMessage = viewModel.uiState.first()
        assertNotNull(stateWithMessage.gestureMessage)
        
        // Clear the message
        viewModel.clearGestureMessage()
        advanceUntilIdle()
        
        val stateAfterClear = viewModel.uiState.first()
        assertNull(stateAfterClear.gestureMessage)
    }

    @Test
    fun `modification mode prevents invalid replacements`() = runTest {
        val originalCard = PlayingCard(Rank.ACE, Suit.SPADES)
        val duplicateCard = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Set up a scenario where replacement would create duplicate
        viewModel.selectCard(originalCard, CardType.HOLE)
        viewModel.selectCard(duplicateCard, CardType.COMMUNITY)
        viewModel.handleLongPressGesture(originalCard)
        advanceUntilIdle()
        
        // Try to replace with duplicate card
        viewModel.handleTapGesture(duplicateCard, CardType.HOLE)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.hasValidationError)
        assertTrue(state.gestureMessage!!.contains("Cannot replace"))
        // Original card should still be there
        assertTrue(state.holeCards.contains(originalCard))
    }
}