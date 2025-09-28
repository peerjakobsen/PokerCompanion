package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EquityCalculationEngine @Inject constructor(
    private val handEvaluator: PokerHandEvaluator,
    private val simulator: MonteCarloSimulator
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
        
        // Optimize iterations based on player count for performance
        val optimizedIterations = when (playerHands.size) {
            2 -> minOf(iterations, 10000)
            3, 4 -> minOf(iterations, 8000)
            else -> minOf(iterations, 5000)
        }
        
        return simulator.simulateEquity(
            playerHands = playerHands,
            communityCards = communityCards,
            iterations = optimizedIterations,
            handEvaluator = handEvaluator
        )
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
        
        return calculateEquity(
            playerHands = playerHands,
            communityCards = communityCards,
            iterations = iterations
        )
    }
}
