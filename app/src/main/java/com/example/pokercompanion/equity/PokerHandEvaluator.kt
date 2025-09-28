package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card

class PokerHandEvaluator {

    fun evaluateHand(cards: List<Card>): HandEvaluationResult {
        require(cards.size >= 5) { "Need at least 5 cards to evaluate hand" }
        
        val bestHand = findBestFiveCardHand(cards)
        return evaluateFiveCardHand(bestHand)
    }

    fun compareHands(hand1: HandEvaluationResult, hand2: HandEvaluationResult): Int {
        return hand1.strength.compareTo(hand2.strength)
    }

    private fun findBestFiveCardHand(cards: List<Card>): List<Card> {
        if (cards.size == 5) return cards
        
        val combinations = generateCombinations(cards, 5)
        return combinations.maxByOrNull { evaluateFiveCardHand(it).strength } ?: cards.take(5)
    }

    private fun generateCombinations(cards: List<Card>, size: Int): List<List<Card>> {
        if (size == 0) return listOf(emptyList())
        if (cards.isEmpty()) return emptyList()
        
        val head = cards.first()
        val tail = cards.drop(1)
        
        val withHead = generateCombinations(tail, size - 1).map { listOf(head) + it }
        val withoutHead = generateCombinations(tail, size)
        
        return withHead + withoutHead
    }

    private fun evaluateFiveCardHand(cards: List<Card>): HandEvaluationResult {
        require(cards.size == 5) { "Must evaluate exactly 5 cards" }
        
        val sortedCards = cards.sortedByDescending { it.rank.value }
        val ranks = sortedCards.map { it.rank.value }
        val suits = sortedCards.map { it.suit }
        
        val isFlush = suits.distinct().size == 1
        val isStraight = checkStraight(ranks)
        val rankCounts = ranks.groupingBy { it }.eachCount()
        
        return when {
            isFlush && isStraight && ranks[0] == 14 -> // Royal Flush
                HandEvaluationResult(HandStrength.ROYAL_FLUSH, calculateStrength(HandStrength.ROYAL_FLUSH, ranks))
            
            isFlush && isStraight -> // Straight Flush
                HandEvaluationResult(HandStrength.STRAIGHT_FLUSH, calculateStrength(HandStrength.STRAIGHT_FLUSH, ranks))
            
            rankCounts.containsValue(4) -> // Four of a Kind
                HandEvaluationResult(HandStrength.FOUR_OF_A_KIND, calculateStrength(HandStrength.FOUR_OF_A_KIND, ranks))
            
            rankCounts.containsValue(3) && rankCounts.containsValue(2) -> // Full House
                HandEvaluationResult(HandStrength.FULL_HOUSE, calculateStrength(HandStrength.FULL_HOUSE, ranks))
            
            isFlush -> // Flush
                HandEvaluationResult(HandStrength.FLUSH, calculateStrength(HandStrength.FLUSH, ranks))
            
            isStraight -> // Straight
                HandEvaluationResult(HandStrength.STRAIGHT, calculateStrength(HandStrength.STRAIGHT, ranks))
            
            rankCounts.containsValue(3) -> // Three of a Kind
                HandEvaluationResult(HandStrength.THREE_OF_A_KIND, calculateStrength(HandStrength.THREE_OF_A_KIND, ranks))
            
            rankCounts.values.count { it == 2 } == 2 -> // Two Pair
                HandEvaluationResult(HandStrength.TWO_PAIR, calculateStrength(HandStrength.TWO_PAIR, ranks))
            
            rankCounts.containsValue(2) -> // One Pair
                HandEvaluationResult(HandStrength.ONE_PAIR, calculateStrength(HandStrength.ONE_PAIR, ranks))
            
            else -> // High Card
                HandEvaluationResult(HandStrength.HIGH_CARD, calculateStrength(HandStrength.HIGH_CARD, ranks))
        }
    }

    private fun checkStraight(ranks: List<Int>): Boolean {
        val sortedRanks = ranks.sorted()
        
        // Check regular straight
        for (i in 0 until sortedRanks.size - 1) {
            if (sortedRanks[i + 1] - sortedRanks[i] != 1) {
                break
            }
            if (i == sortedRanks.size - 2) return true
        }
        
        // Check ace-low straight (A, 2, 3, 4, 5)
        if (sortedRanks == listOf(2, 3, 4, 5, 14)) {
            return true
        }
        
        return false
    }

    private fun calculateStrength(handType: HandStrength, ranks: List<Int>): Long {
        var strength = handType.value.toLong() shl 20
        
        val rankCounts = ranks.groupingBy { it }.eachCount()
        val sortedByCount = rankCounts.entries.sortedWith(
            compareByDescending<Map.Entry<Int, Int>> { it.value }.thenByDescending { it.key }
        )
        
        // Add primary ranks based on hand type
        sortedByCount.forEachIndexed { index, entry ->
            strength += (entry.key.toLong() shl (16 - index * 4))
        }
        
        return strength
    }
}
