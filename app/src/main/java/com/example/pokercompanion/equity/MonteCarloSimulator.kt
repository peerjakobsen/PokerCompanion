package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card
import kotlinx.coroutines.isActive
import kotlin.coroutines.coroutineContext
import kotlin.random.Random

class MonteCarloSimulator {

    suspend fun simulateEquity(
        playerHands: List<List<Card>>,
        communityCards: List<Card>,
        iterations: Int,
        handEvaluator: PokerHandEvaluator
    ): EquityResult {
        val startTime = System.currentTimeMillis()
        
        val playerCount = playerHands.size
        val wins = DoubleArray(playerCount)
        
        val usedCards = (playerHands.flatten() + communityCards).toSet()
        val availableDeck = createDeck().filter { it !in usedCards }
        
        val communityCardsNeeded = 5 - communityCards.size
        val playerCardsNeeded = playerHands.map { 2 - it.size }
        
        // Handle edge case: all cards known (no simulation needed)
        if (communityCardsNeeded == 0 && playerCardsNeeded.all { it == 0 }) {
            val handResults = playerHands.map { playerHand ->
                handEvaluator.evaluateHand(playerHand + communityCards)
            }
            
            val maxStrength = handResults.maxOf { it.strength }
            val winners = handResults.mapIndexedNotNull { index, result ->
                if (result.strength == maxStrength) index else null
            }
            
            val playerEquities = DoubleArray(playerCount) { 0.0 }
            winners.forEach { playerEquities[it] = 1.0 / winners.size }
            
            return EquityResult(
                playerEquities = playerEquities.toList(),
                iterations = 1,
                calculationTimeMs = System.currentTimeMillis() - startTime
            )
        }
        
        repeat(iterations) {
            // Check for cancellation every 100 iterations
            if (it % 100 == 0 && !coroutineContext.isActive) {
                return EquityResult(
                    playerEquities = wins.map { w -> w / it.coerceAtLeast(1) },
                    iterations = it,
                    calculationTimeMs = System.currentTimeMillis() - startTime
                )
            }
            
            val shuffledDeck = availableDeck.shuffled(Random.Default)
            var deckIndex = 0
            
            // Deal missing community cards
            val fullCommunityCards = communityCards + shuffledDeck.take(communityCardsNeeded)
            deckIndex += communityCardsNeeded
            
            // Deal missing player cards
            val fullPlayerHands = playerHands.mapIndexed { playerIndex, hand ->
                val needed = playerCardsNeeded[playerIndex]
                hand + shuffledDeck.drop(deckIndex).take(needed).also { deckIndex += needed }
            }
            
            // Evaluate all hands
            val handResults = fullPlayerHands.map { playerHand ->
                handEvaluator.evaluateHand(playerHand + fullCommunityCards)
            }
            
            // Determine winners
            val maxStrength = handResults.maxOf { it.strength }
            val winners = handResults.mapIndexedNotNull { index, result ->
                if (result.strength == maxStrength) index else null
            }
            
            if (winners.size == 1) {
                wins[winners[0]] += 1.0
            } else {
                // Tie - each winner gets fractional win
                val tieValue = 1.0 / winners.size
                winners.forEach { wins[it] += tieValue }
            }
        }
        
        val playerEquities = wins.map { w -> w / iterations }
        
        return EquityResult(
            playerEquities = playerEquities,
            iterations = iterations,
            calculationTimeMs = System.currentTimeMillis() - startTime
        )
    }

    private fun createDeck(): List<Card> {
        val deck = mutableListOf<Card>()
        for (suit in Card.Suit.values()) {
            for (rank in Card.Rank.values()) {
                deck.add(Card(rank, suit))
            }
        }
        return deck
    }
}
