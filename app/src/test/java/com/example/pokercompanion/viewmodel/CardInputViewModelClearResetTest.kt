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
class CardInputViewModelClearResetTest {

    private lateinit var viewModel: CardInputViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = CardInputViewModel()
    }

    @Test
    fun `clearSpecificCard removes specific card from hole cards`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Select two hole cards
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.HOLE)
        advanceUntilIdle()
        
        // Clear specific card
        viewModel.clearSpecificCard(card1)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertEquals(card2, state.holeCards.first())
        assertTrue(state.gestureMessage!!.contains("Removed ${card1.displayText}"))
    }

    @Test
    fun `clearSpecificCard removes specific card from community cards`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Select community cards
        viewModel.selectCard(card1, CardType.COMMUNITY)
        viewModel.selectCard(card2, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Clear specific card
        viewModel.clearSpecificCard(card1)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.communityCards.size)
        assertEquals(card2, state.communityCards.first())
        assertTrue(state.gestureMessage!!.contains("Removed ${card1.displayText}"))
    }

    @Test
    fun `clearCardsByType clears hole cards when HOLE type specified`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        val card3 = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Select cards
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.HOLE)
        viewModel.selectCard(card3, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Clear hole cards
        viewModel.clearCardsByType(CardType.HOLE)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertEquals(1, state.communityCards.size)
        assertEquals(card3, state.communityCards.first())
    }

    @Test
    fun `clearCardsByType clears community cards when COMMUNITY type specified`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        val card3 = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Select cards
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.COMMUNITY)
        viewModel.selectCard(card3, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Clear community cards
        viewModel.clearCardsByType(CardType.COMMUNITY)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertTrue(state.communityCards.isEmpty())
    }

    @Test
    fun `clearAllCards removes all cards from both types`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        val card3 = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Select cards
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.HOLE)
        viewModel.selectCard(card3, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Clear all cards
        viewModel.clearAllCards()
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertTrue(state.communityCards.isEmpty())
        assertTrue(state.gestureMessage!!.contains("All cards cleared"))
    }

    @Test
    fun `clearLastSelected removes last community card when available`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        val card3 = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Select cards
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.COMMUNITY)
        viewModel.selectCard(card3, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Clear last selected
        viewModel.clearLastSelected()
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertEquals(1, state.communityCards.size)
        assertEquals(card2, state.communityCards.first())
        assertTrue(state.gestureMessage!!.contains("Removed last community card"))
    }

    @Test
    fun `clearLastSelected removes last hole card when no community cards`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Select only hole cards
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.HOLE)
        advanceUntilIdle()
        
        // Clear last selected
        viewModel.clearLastSelected()
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertEquals(card1, state.holeCards.first())
        assertTrue(state.gestureMessage!!.contains("Removed last hole card"))
    }

    @Test
    fun `clearLastSelected shows message when no cards available`() = runTest {
        // Clear last selected with no cards
        viewModel.clearLastSelected()
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertTrue(state.communityCards.isEmpty())
        assertEquals("No cards to remove", state.gestureMessage)
    }

    @Test
    fun `clearBySuit removes all cards of specified suit`() = runTest {
        val spadesAce = PlayingCard(Rank.ACE, Suit.SPADES)
        val spadesKing = PlayingCard(Rank.KING, Suit.SPADES)
        val heartsQueen = PlayingCard(Rank.QUEEN, Suit.HEARTS)
        
        // Select cards including multiple spades
        viewModel.selectCard(spadesAce, CardType.HOLE)
        viewModel.selectCard(spadesKing, CardType.COMMUNITY)
        viewModel.selectCard(heartsQueen, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Clear all spades
        viewModel.clearBySuit(Suit.SPADES)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertEquals(1, state.communityCards.size)
        assertEquals(heartsQueen, state.communityCards.first())
        assertTrue(state.gestureMessage!!.contains("Removed 2 Spades cards"))
    }

    @Test
    fun `clearBySuit shows message when no cards of suit found`() = runTest {
        val heartsQueen = PlayingCard(Rank.QUEEN, Suit.HEARTS)
        
        // Select only hearts
        viewModel.selectCard(heartsQueen, CardType.HOLE)
        advanceUntilIdle()
        
        // Try to clear spades
        viewModel.clearBySuit(Suit.SPADES)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertEquals("No Spades cards to remove", state.gestureMessage)
    }

    @Test
    fun `clearByRank removes all cards of specified rank`() = runTest {
        val aceSpades = PlayingCard(Rank.ACE, Suit.SPADES)
        val aceHearts = PlayingCard(Rank.ACE, Suit.HEARTS)
        val kingSpades = PlayingCard(Rank.KING, Suit.SPADES)
        
        // Select cards including multiple aces
        viewModel.selectCard(aceSpades, CardType.HOLE)
        viewModel.selectCard(aceHearts, CardType.COMMUNITY)
        viewModel.selectCard(kingSpades, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Clear all aces
        viewModel.clearByRank(Rank.ACE)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertEquals(1, state.communityCards.size)
        assertEquals(kingSpades, state.communityCards.first())
        assertTrue(state.gestureMessage!!.contains("Removed 2 Ace cards"))
    }

    @Test
    fun `clearByRank shows message when no cards of rank found`() = runTest {
        val kingSpades = PlayingCard(Rank.KING, Suit.SPADES)
        
        // Select only king
        viewModel.selectCard(kingSpades, CardType.HOLE)
        advanceUntilIdle()
        
        // Try to clear aces
        viewModel.clearByRank(Rank.ACE)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertEquals("No Ace cards to remove", state.gestureMessage)
    }

    @Test
    fun `smartReset clears everything and shows message`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Select cards and create error state
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.COMMUNITY)
        viewModel.selectCard(card1, CardType.COMMUNITY) // This should create error
        advanceUntilIdle()
        
        // Smart reset
        viewModel.smartReset()
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertTrue(state.communityCards.isEmpty())
        assertFalse(state.hasValidationError)
        assertNull(state.validationMessage)
        assertFalse(state.isModificationModeActive)
        assertTrue(state.gestureMessage!!.contains("Smart reset"))
    }

    @Test
    fun `resetWithHistory shows count of cleared cards`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        val card3 = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Select 3 cards
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.HOLE)
        viewModel.selectCard(card3, CardType.COMMUNITY)
        advanceUntilIdle()
        
        // Reset with history
        viewModel.resetWithHistory()
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertTrue(state.communityCards.isEmpty())
        assertTrue(state.gestureMessage!!.contains("3 cards cleared"))
    }

    @Test
    fun `getSelectionSummary returns correct format`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        
        // Select cards
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.COMMUNITY)
        advanceUntilIdle()
        
        val summary = viewModel.getSelectionSummary()
        assertEquals("Hole: 1/2, Community: 1/5", summary)
    }

    @Test
    fun `hasAnyCards returns correct values`() = runTest {
        // Initially no cards
        assertFalse(viewModel.hasAnyCards())
        
        // Add a card
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        viewModel.selectCard(card, CardType.HOLE)
        advanceUntilIdle()
        
        assertTrue(viewModel.hasAnyCards())
        
        // Clear all
        viewModel.clearAllCards()
        advanceUntilIdle()
        
        assertFalse(viewModel.hasAnyCards())
    }

    @Test
    fun `canClearMore returns correct values`() = runTest {
        // Initially no cards
        assertFalse(viewModel.canClearMore())
        
        // Add a card
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        viewModel.selectCard(card, CardType.HOLE)
        advanceUntilIdle()
        
        assertTrue(viewModel.canClearMore())
        
        // Clear all
        viewModel.clearAllCards()
        advanceUntilIdle()
        
        assertFalse(viewModel.canClearMore())
    }

    @Test
    fun `undoLastAction shows placeholder message`() = runTest {
        viewModel.undoLastAction()
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.gestureMessage!!.contains("Undo functionality not yet implemented"))
    }
}