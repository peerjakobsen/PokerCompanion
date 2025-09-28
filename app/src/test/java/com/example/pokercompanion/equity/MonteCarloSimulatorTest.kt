package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.*

class MonteCarloSimulatorTest {

    private val simulator = MonteCarloSimulator()
    private val handEvaluator = PokerHandEvaluator()

    @Test
    fun `simulate equity with pocket aces vs random hand`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.ACE, Card.Suit.HEARTS)),
            emptyList<Card>() // Random hand
        )
        val communityCards = emptyList<Card>()
        
        val result = simulator.simulateEquity(
            playerHands = playerHands,
            communityCards = communityCards,
            iterations = 10000,
            handEvaluator = handEvaluator
        )
        
        assertEquals(2, result.playerEquities.size)
        assertTrue("Pocket aces should have >70% equity", result.playerEquities[0] > 0.70)
        assertTrue("Random hand should have <30% equity", result.playerEquities[1] < 0.30)
        assertEquals(10000, result.iterations)
    }

    @Test
    fun `simulate equity with identical hands results in tie`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            listOf(Card(Card.Rank.ACE, Card.Suit.HEARTS), Card(Card.Rank.KING, Card.Suit.SPADES))
        )
        val communityCards = listOf(
            Card(Card.Rank.QUEEN, Card.Suit.DIAMONDS),
            Card(Card.Rank.JACK, Card.Suit.CLUBS),
            Card(Card.Rank.TEN, Card.Suit.SPADES)
        )
        
        val result = simulator.simulateEquity(
            playerHands = playerHands,
            communityCards = communityCards,
            iterations = 1000,
            handEvaluator = handEvaluator
        )
        
        // Both players should have similar equity (around 50% each)
        assertTrue("Player 1 equity should be around 50%", 
            result.playerEquities[0] > 0.4 && result.playerEquities[0] < 0.6)
        assertTrue("Player 2 equity should be around 50%", 
            result.playerEquities[1] > 0.4 && result.playerEquities[1] < 0.6)
    }

    @Test
    fun `simulate with different iteration counts`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.ACE, Card.Suit.HEARTS)),
            listOf(Card(Card.Rank.TWO, Card.Suit.SPADES), Card(Card.Rank.THREE, Card.Suit.HEARTS))
        )
        val communityCards = emptyList<Card>()
        
        val result1000 = simulator.simulateEquity(
            playerHands = playerHands,
            communityCards = communityCards,
            iterations = 1000,
            handEvaluator = handEvaluator
        )
        
        val result10000 = simulator.simulateEquity(
            playerHands = playerHands,
            communityCards = communityCards,
            iterations = 10000,
            handEvaluator = handEvaluator
        )
        
        assertEquals(1000, result1000.iterations)
        assertEquals(10000, result10000.iterations)
        
        // Results should be similar but 10K iterations should be more accurate
        val diff = kotlin.math.abs(result1000.playerEquities[0] - result10000.playerEquities[0])
        assertTrue("Results should be reasonably close", diff < 0.1)
    }

    @Test
    fun `simulate with three players`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.ACE, Card.Suit.HEARTS)),
            listOf(Card(Card.Rank.KING, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            listOf(Card(Card.Rank.TWO, Card.Suit.SPADES), Card(Card.Rank.THREE, Card.Suit.HEARTS))
        )
        val communityCards = emptyList<Card>()
        
        val result = simulator.simulateEquity(
            playerHands = playerHands,
            communityCards = communityCards,
            iterations = 5000,
            handEvaluator = handEvaluator
        )
        
        assertEquals(3, result.playerEquities.size)
        assertTrue("Pocket aces should have highest equity", 
            result.playerEquities[0] > result.playerEquities[1])
        assertTrue("Pocket kings should have higher equity than 2-3", 
            result.playerEquities[1] > result.playerEquities[2])
        
        // Sum of equities should be approximately 1.0
        val totalEquity = result.playerEquities.sum()
        assertTrue("Total equity should be close to 1.0", 
            kotlin.math.abs(totalEquity - 1.0) < 0.01)
    }

    @Test
    fun `simulate with community cards affects equity`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.SPADES)),
            listOf(Card(Card.Rank.TWO, Card.Suit.HEARTS), Card(Card.Rank.THREE, Card.Suit.HEARTS))
        )
        
        // No community cards
        val resultPreflop = simulator.simulateEquity(
            playerHands = playerHands,
            communityCards = emptyList(),
            iterations = 5000,
            handEvaluator = handEvaluator
        )
        
        // Flop favors AK
        val resultFlop = simulator.simulateEquity(
            playerHands = playerHands,
            communityCards = listOf(
                Card(Card.Rank.ACE, Card.Suit.HEARTS),
                Card(Card.Rank.KING, Card.Suit.HEARTS),
                Card(Card.Rank.SEVEN, Card.Suit.DIAMONDS)
            ),
            iterations = 5000,
            handEvaluator = handEvaluator
        )
        
        assertTrue("AK should have higher equity after favorable flop",
            resultFlop.playerEquities[0] > resultPreflop.playerEquities[0])
    }

    @Test
    fun `simulate handles edge case with all community cards dealt`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.SPADES)),
            listOf(Card(Card.Rank.TWO, Card.Suit.HEARTS), Card(Card.Rank.THREE, Card.Suit.HEARTS))
        )
        val communityCards = listOf(
            Card(Card.Rank.QUEEN, Card.Suit.SPADES),
            Card(Card.Rank.JACK, Card.Suit.SPADES),
            Card(Card.Rank.TEN, Card.Suit.SPADES),
            Card(Card.Rank.FOUR, Card.Suit.DIAMONDS),
            Card(Card.Rank.FIVE, Card.Suit.CLUBS)
        )
        
        val result = simulator.simulateEquity(
            playerHands = playerHands,
            communityCards = communityCards,
            iterations = 1,
            handEvaluator = handEvaluator
        )
        
        // With all cards known, result should be deterministic
        // Player 1 has royal flush (AS, KS, QS, JS, 10S)
        // Player 2 has high card Ace
        assertEquals(1, result.iterations)
        assertTrue("Player 1 should have 100% equity with royal flush", 
            result.playerEquities[0] == 1.0)
    }
}
