package com.example.pokercompanion.service

import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.equity.EquityResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class CalculationHistoryServiceTest {

    private lateinit var historyService: CalculationHistoryService

    @Before
    fun setup() {
        historyService = CalculationHistoryService()
    }

    @Test
    fun `addCalculation adds entry to history`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS))
        )
        val communityCards = listOf(Card(Card.Rank.QUEEN, Card.Suit.SPADES))
        val result = EquityResult(listOf(0.7), 1000, 100)
        
        historyService.addCalculation(playerHands, communityCards, result)
        
        val history = historyService.history.first()
        assertEquals(1, history.size)
        assertEquals(playerHands, history[0].playerHands)
        assertEquals(communityCards, history[0].communityCards)
        assertEquals(result, history[0].result)
    }

    @Test
    fun `addCalculation maintains chronological order`() = runTest {
        val playerHands1 = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS))
        )
        val playerHands2 = listOf(
            listOf(Card(Card.Rank.TWO, Card.Suit.CLUBS), Card(Card.Rank.THREE, Card.Suit.DIAMONDS))
        )
        val result1 = EquityResult(listOf(0.7), 1000, 100)
        val result2 = EquityResult(listOf(0.3), 2000, 150)
        
        historyService.addCalculation(playerHands1, emptyList(), result1)
        Thread.sleep(1) // Ensure different timestamps
        historyService.addCalculation(playerHands2, emptyList(), result2)
        
        val history = historyService.history.first()
        assertEquals(2, history.size)
        // Most recent should be first
        assertEquals(playerHands2, history[0].playerHands)
        assertEquals(playerHands1, history[1].playerHands)
        assertTrue(history[0].timestamp > history[1].timestamp)
    }

    @Test
    fun `addCalculation limits history size`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS))
        )
        val result = EquityResult(listOf(0.7), 1000, 100)
        
        // Add more than max size (50)
        repeat(55) {
            historyService.addCalculation(playerHands, emptyList(), result)
        }
        
        val history = historyService.history.first()
        assertEquals(50, history.size)
    }

    @Test
    fun `getRecentCalculations returns limited results`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS))
        )
        val result = EquityResult(listOf(0.7), 1000, 100)
        
        repeat(15) {
            historyService.addCalculation(playerHands, emptyList(), result)
        }
        
        val recent = historyService.getRecentCalculations(5)
        assertEquals(5, recent.size)
    }

    @Test
    fun `findSimilarCalculations filters by hand and community card count`() = runTest {
        val twoPlayerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            listOf(Card(Card.Rank.TWO, Card.Suit.CLUBS), Card(Card.Rank.THREE, Card.Suit.DIAMONDS))
        )
        val onePlayerHands = listOf(
            listOf(Card(Card.Rank.QUEEN, Card.Suit.SPADES), Card(Card.Rank.JACK, Card.Suit.HEARTS))
        )
        val communityCards = listOf(Card(Card.Rank.TEN, Card.Suit.SPADES))
        val result = EquityResult(listOf(0.7), 1000, 100)
        
        historyService.addCalculation(twoPlayerHands, communityCards, result)
        historyService.addCalculation(onePlayerHands, emptyList(), result)
        historyService.addCalculation(twoPlayerHands, emptyList(), result)
        
        val similar = historyService.findSimilarCalculations(twoPlayerHands, communityCards)
        assertEquals(1, similar.size)
        assertEquals(2, similar[0].playerHands.size)
        assertEquals(1, similar[0].communityCards.size)
    }

    @Test
    fun `clearHistory removes all entries`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS))
        )
        val result = EquityResult(listOf(0.7), 1000, 100)
        
        historyService.addCalculation(playerHands, emptyList(), result)
        historyService.clearHistory()
        
        val history = historyService.history.first()
        assertTrue(history.isEmpty())
        assertEquals(0, historyService.getHistorySize())
    }

    @Test
    fun `getHistorySize returns correct count`() = runTest {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS))
        )
        val result = EquityResult(listOf(0.7), 1000, 100)
        
        assertEquals(0, historyService.getHistorySize())
        
        historyService.addCalculation(playerHands, emptyList(), result)
        assertEquals(1, historyService.getHistorySize())
        
        historyService.addCalculation(playerHands, emptyList(), result)
        assertEquals(2, historyService.getHistorySize())
    }
}
