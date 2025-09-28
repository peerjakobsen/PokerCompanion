package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EquityCalculationEngine @Inject constructor(
    private val handEvaluator: PokerHandEvaluator,
    private val simulator: MonteCarloSimulator,
    private val cache: EquityCache = LRUEquityCache(),
    private val performanceMonitor: PerformanceMonitor = PerformanceMonitor()
) {

    suspend fun calculateEquity(
        playerHands: List<List<Card>>,
        communityCards: List<Card> = emptyList(),
        iterations: Int = 10000
    ): EquityResult {
        require(playerHands.isNotEmpty()) { "At least one player hand required" }
        require(playerHands.size <= 9) { "Maximum 9 players supported" }
        require(iterations >= 1000) { "Minimum 1000 iterations required" }
        require(iterations <= 100000) { "Maximum 100000 iterations allowed" }
        require(communityCards.size <= 5) { "Maximum 5 community cards allowed" }
        
        // Validate no duplicate cards
        val allCards = playerHands.flatten() + communityCards
        require(allCards.size == allCards.distinct().size) { "Duplicate cards detected" }
        
        // Check cache first
        val cacheKey = CacheKeyGenerator.generateKey(playerHands, communityCards, iterations)
        cache.get(cacheKey)?.let { cachedResult ->
            performanceMonitor.recordMetric(
                PerformanceMetrics(
                    calculationTimeMs = 0,
                    iterations = cachedResult.iterations,
                    playerCount = playerHands.size,
                    cacheHit = true
                )
            )
            return cachedResult
        }
        
        // Early termination for obvious outcomes
        if (isObviousOutcome(playerHands, communityCards)) {
            return calculateObviousOutcome(playerHands, communityCards)
        }
        
        // Optimize iterations based on player count for performance
        val optimizedIterations = when (playerHands.size) {
            2 -> minOf(iterations, 10000)
            3, 4 -> minOf(iterations, 8000)
            else -> minOf(iterations, 5000)
        }
        
        val startTime = System.currentTimeMillis()
        val result = simulator.simulateEquity(
            playerHands = playerHands,
            communityCards = communityCards,
            iterations = optimizedIterations,
            handEvaluator = handEvaluator
        )
        val calculationTime = System.currentTimeMillis() - startTime
        
        // Cache result
        cache.put(cacheKey, result)
        
        // Record performance metrics
        performanceMonitor.recordMetric(
            PerformanceMetrics(
                calculationTimeMs = calculationTime,
                iterations = result.iterations,
                playerCount = playerHands.size,
                cacheHit = false
            )
        )
        
        return result
    }

    suspend fun calculateEquityForHoleCards(
        holeCards: List<Card>,
        communityCards: List<Card> = emptyList(),
        opponentCount: Int = 1,
        iterations: Int = 10000
    ): EquityResult {
        require(holeCards.size == 2) { "Exactly 2 hole cards required" }
        require(opponentCount in 1..8) { "Opponent count must be 1-8" }
        
        val playerHands = listOf(holeCards) + List(opponentCount) { emptyList<Card>() }
        return calculateEquity(playerHands, communityCards, iterations)
    }
    
    private fun isObviousOutcome(playerHands: List<List<Card>>, communityCards: List<Card>): Boolean {
        // Check if all cards are known (no simulation needed)
        val communityCardsNeeded = 5 - communityCards.size
        val playerCardsNeeded = playerHands.map { 2 - it.size }
        return communityCardsNeeded == 0 && playerCardsNeeded.all { it == 0 }
    }
    
    private suspend fun calculateObviousOutcome(playerHands: List<List<Card>>, communityCards: List<Card>): EquityResult {
        val handResults = playerHands.map { playerHand ->
            handEvaluator.evaluateHand(playerHand + communityCards)
        }
        
        val maxStrength = handResults.maxOf { it.strength }
        val winners = handResults.mapIndexedNotNull { index, result ->
            if (result.strength == maxStrength) index else null
        }
        
        val playerEquities = DoubleArray(playerHands.size) { 0.0 }
        winners.forEach { playerEquities[it] = 1.0 / winners.size }
        
        return EquityResult(
            playerEquities = playerEquities.toList(),
            iterations = 1,
            calculationTimeMs = 0
        )
    }
    
    fun getPerformanceMetrics(): PerformanceMonitor = performanceMonitor
    fun clearCache() = cache.clear()
    fun getCacheSize(): Int = cache.size()
}
