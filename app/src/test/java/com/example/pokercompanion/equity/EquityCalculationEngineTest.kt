package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class EquityCalculationEngineTest {

    private lateinit var engine: EquityCalculationEngine
    private lateinit var handEvaluator: PokerHandEvaluator
    private lateinit var simulator: MonteCarloSimulator

    @Before
    fun setup() {
        handEvaluator = PokerHandEvaluator()
        simulator = MonteCarloSimulator()
        engine = EquityCalculationEngine(handEvaluator, simulator)
    }

    @Test
    fun `calculateEquity with pocket aces vs random hand`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.ACE, Card.Suit.HEARTS)),
            emptyList<Card>()
        )
        
        val result = engine.calculateEquity(
            playerHands = playerHands,
            iterations = 5000
        )
        
        assertEquals(2, result.playerEquities.size)
        assertTrue("Pocket aces should have >70% equity", result.playerEquities[0] > 0.70)
        assertTrue("Calculation time should be reasonable", result.calculationTimeMs < 5000)
    }

    @Test
    fun `calculateEquityForHoleCards convenience method works`() = runTest {
        val holeCards = listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.SPADES))
        
        val result = engine.calculateEquityForHoleCards(
            holeCards = holeCards,
            opponentCount = 1,
            iterations = 3000
        )
        
        assertEquals(2, result.playerEquities.size)
        assertTrue("AKs should have >60% equity vs random", result.playerEquities[0] > 0.60)
    }

    @Test
    fun `calculateEquity with community cards`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.SPADES)),
            listOf(Card(Card.Rank.TWO, Card.Suit.HEARTS), Card(Card.Rank.THREE, Card.Suit.HEARTS))
        )
        val communityCards = listOf(
            Card(Card.Rank.ACE, Card.Suit.HEARTS),
            Card(Card.Rank.KING, Card.Suit.HEARTS),
            Card(Card.Rank.SEVEN, Card.Suit.DIAMONDS)
        )
        
        val result = engine.calculateEquity(
            playerHands = playerHands,
            communityCards = communityCards,
            iterations = 5000
        )
        
        assertTrue("AK should have advantage after favorable flop", result.playerEquities[0] > 0.60)
    }

    @Test
    fun `calculateEquity with multiple players`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.ACE, Card.Suit.HEARTS)),
            listOf(Card(Card.Rank.KING, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            listOf(Card(Card.Rank.QUEEN, Card.Suit.SPADES), Card(Card.Rank.QUEEN, Card.Suit.HEARTS)),
            emptyList<Card>()
        )
        
        val result = engine.calculateEquity(
            playerHands = playerHands,
            iterations = 5000
        )
        
        assertEquals(4, result.playerEquities.size)
        assertTrue("AA should have highest equity", result.playerEquities[0] > result.playerEquities[1])
        assertTrue("KK should beat QQ", result.playerEquities[1] > result.playerEquities[2])
        assertTrue("QQ should beat random", result.playerEquities[2] > result.playerEquities[3])
    }

    @Test(expected = IllegalArgumentException::class)
    fun `calculateEquity rejects empty player hands`() = runTest {
        engine.calculateEquity(emptyList())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `calculateEquity rejects too many players`() = runTest {
        val playerHands = List(10) { emptyList<Card>() }
        engine.calculateEquity(playerHands)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `calculateEquity rejects too few iterations`() = runTest {
        val playerHands = listOf(emptyList<Card>(), emptyList<Card>())
        engine.calculateEquity(playerHands, iterations = 500)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `calculateEquity rejects too many iterations`() = runTest {
        val playerHands = listOf(emptyList<Card>(), emptyList<Card>())
        engine.calculateEquity(playerHands, iterations = 200000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `calculateEquity rejects duplicate cards`() = runTest {
        val duplicateCard = Card(Card.Rank.ACE, Card.Suit.SPADES)
        val playerHands = listOf(
            listOf(duplicateCard, Card(Card.Rank.KING, Card.Suit.HEARTS)),
            listOf(duplicateCard, Card(Card.Rank.QUEEN, Card.Suit.HEARTS))
        )
        engine.calculateEquity(playerHands)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `calculateEquity rejects too many community cards`() = runTest {
        val playerHands = listOf(emptyList<Card>(), emptyList<Card>())
        val communityCards = List(6) { Card(Card.Rank.values()[it], Card.Suit.SPADES) }
        engine.calculateEquity(playerHands, communityCards)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `calculateEquityForHoleCards rejects wrong number of hole cards`() = runTest {
        val holeCards = listOf(Card(Card.Rank.ACE, Card.Suit.SPADES))
        engine.calculateEquityForHoleCards(holeCards)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `calculateEquityForHoleCards rejects invalid opponent count`() = runTest {
        val holeCards = listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS))
        engine.calculateEquityForHoleCards(holeCards, opponentCount = 0)
    }

    @Test
    fun `calculateEquity optimizes iterations based on player count`() = runTest {
        val twoPlayerHands = listOf(emptyList<Card>(), emptyList<Card>())
        val ninePlayerHands = List(9) { emptyList<Card>() }
        
        val result2 = engine.calculateEquity(twoPlayerHands, iterations = 100000)
        val result9 = engine.calculateEquity(ninePlayerHands, iterations = 100000)
        
        // 2-player should use more iterations than 9-player for same request
        assertTrue("2-player should use more iterations", result2.iterations >= result9.iterations)
    }

    @Test
    fun `calculateEquity performance meets requirements`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            emptyList<Card>()
        )
        
        val result = engine.calculateEquity(
            playerHands = playerHands,
            iterations = 5000
        )
        
        // Should complete in under 500ms for 2-player scenario
        assertTrue("Calculation should complete in <500ms", result.calculationTimeMs < 500)
    }
}
