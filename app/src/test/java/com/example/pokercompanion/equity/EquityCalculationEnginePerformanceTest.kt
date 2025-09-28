package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class EquityCalculationEnginePerformanceTest {

    private lateinit var handEvaluator: PokerHandEvaluator
    private lateinit var simulator: MonteCarloSimulator
    private lateinit var cache: EquityCache
    private lateinit var performanceMonitor: PerformanceMonitor
    private lateinit var engine: EquityCalculationEngine

    @Before
    fun setup() {
        handEvaluator = PokerHandEvaluator()
        simulator = MonteCarloSimulator()
        cache = LRUEquityCache()
        performanceMonitor = PerformanceMonitor()
        engine = EquityCalculationEngine(handEvaluator, simulator, cache, performanceMonitor)
    }

    @Test
    fun `calculateEquity uses cache for identical requests`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            listOf(Card(Card.Rank.TWO, Card.Suit.CLUBS), Card(Card.Rank.THREE, Card.Suit.DIAMONDS))
        )
        
        // First calculation
        val result1 = engine.calculateEquity(playerHands, iterations = 1000)
        
        // Second identical calculation should use cache
        val result2 = engine.calculateEquity(playerHands, iterations = 1000)
        
        assertEquals(result1.playerEquities, result2.playerEquities)
        assertEquals(result1.iterations, result2.iterations)
        assertEquals(1, engine.getCacheSize())
        
        // Check performance metrics
        val metrics = engine.getPerformanceMetrics()
        assertEquals(0.5, metrics.getCacheHitRate(), 0.01) // 1 hit out of 2 calls
    }

    @Test
    fun `calculateEquity handles obvious outcomes efficiently`() = runTest {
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
        
        val result = engine.calculateEquity(playerHands, communityCards, iterations = 10000)
        
        // Should use only 1 iteration for obvious outcome
        assertEquals(1, result.iterations)
        assertEquals(0, result.calculationTimeMs)
        assertEquals(1.0, result.playerEquities[0], 0.01) // Royal flush wins
        assertEquals(0.0, result.playerEquities[1], 0.01)
    }

    @Test
    fun `calculateEquity performance meets requirements for 2-player scenario`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            emptyList<Card>()
        )
        
        val result = engine.calculateEquity(playerHands, iterations = 5000)
        
        // Should complete in reasonable time
        assertTrue("Calculation should complete in <300ms", result.calculationTimeMs < 300)
        assertTrue("Should have reasonable equity", result.playerEquities[0] > 0.5)
    }

    @Test
    fun `calculateEquity optimizes iterations based on player count`() = runTest {
        val twoPlayerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            emptyList<Card>()
        )
        
        val ninePlayerHands = List(9) { emptyList<Card>() }
        
        val result2 = engine.calculateEquity(twoPlayerHands, iterations = 20000)
        val result9 = engine.calculateEquity(ninePlayerHands, iterations = 20000)
        
        // 2-player should use more iterations than 9-player for same request
        assertTrue("2-player should use more iterations", result2.iterations >= result9.iterations)
    }

    @Test
    fun `cache key generation is consistent and efficient`() {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            listOf(Card(Card.Rank.TWO, Card.Suit.CLUBS), Card(Card.Rank.THREE, Card.Suit.DIAMONDS))
        )
        val communityCards = listOf(Card(Card.Rank.QUEEN, Card.Suit.SPADES))
        
        val key1 = CacheKeyGenerator.generateKey(playerHands, communityCards, 1000)
        val key2 = CacheKeyGenerator.generateKey(playerHands, communityCards, 1000)
        
        assertEquals(key1, key2)
        assertTrue("Key should be reasonably short", key1.length < 200)
    }

    @Test
    fun `performance monitor tracks metrics correctly`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            emptyList<Card>()
        )
        
        // Perform multiple calculations
        repeat(3) {
            engine.calculateEquity(playerHands, iterations = 1000)
        }
        
        val metrics = engine.getPerformanceMetrics()
        assertTrue("Should have recorded metrics", metrics.getAverageCalculationTime() > 0)
        assertTrue("Should have cache hits", metrics.getCacheHitRate() > 0)
    }

    @Test
    fun `cache management functions work correctly`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            emptyList<Card>()
        )
        
        engine.calculateEquity(playerHands, iterations = 1000)
        assertTrue("Cache should have entries", engine.getCacheSize() > 0)
        
        engine.clearCache()
        assertEquals("Cache should be empty after clear", 0, engine.getCacheSize())
    }
}
