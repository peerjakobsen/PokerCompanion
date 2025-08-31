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
class CardInputViewModelTest {

    private lateinit var viewModel: CardInputViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = CardInputViewModel()
    }

    @Test
    fun `initial state has empty card selections`() = runTest {
        val initialState = viewModel.uiState.first()
        
        assertTrue(initialState.holeCards.isEmpty())
        assertTrue(initialState.communityCards.isEmpty())
        assertFalse(initialState.hasValidationError)
        assertNull(initialState.validationMessage)
    }

    @Test
    fun `selectCard adds card to hole cards when less than 2`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        viewModel.selectCard(card, CardType.HOLE)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertEquals(card, state.holeCards.first())
    }

    @Test
    fun `selectCard adds card to community cards when less than 5`() = runTest {
        val card = PlayingCard(Rank.KING, Suit.HEARTS)
        
        viewModel.selectCard(card, CardType.COMMUNITY)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.communityCards.size)
        assertEquals(card, state.communityCards.first())
    }

    @Test
    fun `selectCard prevents duplicate cards`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        viewModel.selectCard(card, CardType.HOLE)
        viewModel.selectCard(card, CardType.COMMUNITY)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(1, state.holeCards.size)
        assertEquals(0, state.communityCards.size)
        assertTrue(state.hasValidationError)
        assertNotNull(state.validationMessage)
    }

    @Test
    fun `selectCard prevents more than 2 hole cards`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        val card3 = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.HOLE)
        viewModel.selectCard(card3, CardType.HOLE)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(2, state.holeCards.size)
        assertTrue(state.hasValidationError)
        assertNotNull(state.validationMessage)
    }

    @Test
    fun `selectCard prevents more than 5 community cards`() = runTest {
        val cards = listOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.KING, Suit.HEARTS),
            PlayingCard(Rank.QUEEN, Suit.DIAMONDS),
            PlayingCard(Rank.JACK, Suit.CLUBS),
            PlayingCard(Rank.TEN, Suit.SPADES),
            PlayingCard(Rank.NINE, Suit.HEARTS)
        )
        
        cards.forEach { card ->
            viewModel.selectCard(card, CardType.COMMUNITY)
        }
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertEquals(5, state.communityCards.size)
        assertTrue(state.hasValidationError)
        assertNotNull(state.validationMessage)
    }

    @Test
    fun `deselectCard removes card from hole cards`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        viewModel.selectCard(card, CardType.HOLE)
        advanceUntilIdle()
        
        viewModel.deselectCard(card)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
    }

    @Test
    fun `deselectCard removes card from community cards`() = runTest {
        val card = PlayingCard(Rank.KING, Suit.HEARTS)
        
        viewModel.selectCard(card, CardType.COMMUNITY)
        advanceUntilIdle()
        
        viewModel.deselectCard(card)
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.communityCards.isEmpty())
    }

    @Test
    fun `clearHoleCards removes all hole cards`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.HOLE)
        advanceUntilIdle()
        
        viewModel.clearHoleCards()
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
    }

    @Test
    fun `clearCommunityCards removes all community cards`() = runTest {
        val cards = listOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.KING, Suit.HEARTS),
            PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        )
        
        cards.forEach { card ->
            viewModel.selectCard(card, CardType.COMMUNITY)
        }
        advanceUntilIdle()
        
        viewModel.clearCommunityCards()
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.communityCards.isEmpty())
    }

    @Test
    fun `resetAll clears all card selections`() = runTest {
        val holeCard = PlayingCard(Rank.ACE, Suit.SPADES)
        val communityCard = PlayingCard(Rank.KING, Suit.HEARTS)
        
        viewModel.selectCard(holeCard, CardType.HOLE)
        viewModel.selectCard(communityCard, CardType.COMMUNITY)
        advanceUntilIdle()
        
        viewModel.resetAll()
        advanceUntilIdle()
        
        val state = viewModel.uiState.first()
        assertTrue(state.holeCards.isEmpty())
        assertTrue(state.communityCards.isEmpty())
        assertFalse(state.hasValidationError)
        assertNull(state.validationMessage)
    }

    @Test
    fun `isCardSelected returns true for selected cards`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        viewModel.selectCard(card, CardType.HOLE)
        advanceUntilIdle()
        
        assertTrue(viewModel.isCardSelected(card))
    }

    @Test
    fun `isCardSelected returns false for unselected cards`() = runTest {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        
        assertFalse(viewModel.isCardSelected(card))
    }

    @Test
    fun `validation error clears when valid action performed`() = runTest {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        val card3 = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        
        // Trigger validation error
        viewModel.selectCard(card1, CardType.HOLE)
        viewModel.selectCard(card2, CardType.HOLE)
        viewModel.selectCard(card3, CardType.HOLE) // This should trigger error
        advanceUntilIdle()
        
        val errorState = viewModel.uiState.first()
        assertTrue(errorState.hasValidationError)
        
        // Clear error by removing a card
        viewModel.deselectCard(card1)
        advanceUntilIdle()
        
        val clearedState = viewModel.uiState.first()
        assertFalse(clearedState.hasValidationError)
        assertNull(clearedState.validationMessage)
    }
}