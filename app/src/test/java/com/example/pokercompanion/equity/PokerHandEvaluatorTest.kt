package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card
import org.junit.Test
import org.junit.Assert.*

class PokerHandEvaluatorTest {

    private val evaluator = PokerHandEvaluator()

    @Test
    fun `evaluate royal flush returns highest strength`() {
        val cards = listOf(
            Card(Card.Rank.ACE, Card.Suit.SPADES),
            Card(Card.Rank.KING, Card.Suit.SPADES),
            Card(Card.Rank.QUEEN, Card.Suit.SPADES),
            Card(Card.Rank.JACK, Card.Suit.SPADES),
            Card(Card.Rank.TEN, Card.Suit.SPADES),
            Card(Card.Rank.TWO, Card.Suit.HEARTS),
            Card(Card.Rank.THREE, Card.Suit.CLUBS)
        )
        
        val result = evaluator.evaluateHand(cards)
        assertEquals(HandStrength.ROYAL_FLUSH, result.handType)
        assertTrue(result.strength > 0)
    }

    @Test
    fun `evaluate straight flush returns correct strength`() {
        val cards = listOf(
            Card(Card.Rank.NINE, Card.Suit.HEARTS),
            Card(Card.Rank.EIGHT, Card.Suit.HEARTS),
            Card(Card.Rank.SEVEN, Card.Suit.HEARTS),
            Card(Card.Rank.SIX, Card.Suit.HEARTS),
            Card(Card.Rank.FIVE, Card.Suit.HEARTS),
            Card(Card.Rank.ACE, Card.Suit.SPADES),
            Card(Card.Rank.KING, Card.Suit.CLUBS)
        )
        
        val result = evaluator.evaluateHand(cards)
        assertEquals(HandStrength.STRAIGHT_FLUSH, result.handType)
    }

    @Test
    fun `evaluate four of a kind returns correct strength`() {
        val cards = listOf(
            Card(Card.Rank.ACE, Card.Suit.SPADES),
            Card(Card.Rank.ACE, Card.Suit.HEARTS),
            Card(Card.Rank.ACE, Card.Suit.DIAMONDS),
            Card(Card.Rank.ACE, Card.Suit.CLUBS),
            Card(Card.Rank.KING, Card.Suit.SPADES),
            Card(Card.Rank.TWO, Card.Suit.HEARTS),
            Card(Card.Rank.THREE, Card.Suit.CLUBS)
        )
        
        val result = evaluator.evaluateHand(cards)
        assertEquals(HandStrength.FOUR_OF_A_KIND, result.handType)
    }

    @Test
    fun `evaluate full house returns correct strength`() {
        val cards = listOf(
            Card(Card.Rank.KING, Card.Suit.SPADES),
            Card(Card.Rank.KING, Card.Suit.HEARTS),
            Card(Card.Rank.KING, Card.Suit.DIAMONDS),
            Card(Card.Rank.QUEEN, Card.Suit.CLUBS),
            Card(Card.Rank.QUEEN, Card.Suit.SPADES),
            Card(Card.Rank.TWO, Card.Suit.HEARTS),
            Card(Card.Rank.THREE, Card.Suit.CLUBS)
        )
        
        val result = evaluator.evaluateHand(cards)
        assertEquals(HandStrength.FULL_HOUSE, result.handType)
    }

    @Test
    fun `evaluate flush returns correct strength`() {
        val cards = listOf(
            Card(Card.Rank.ACE, Card.Suit.SPADES),
            Card(Card.Rank.JACK, Card.Suit.SPADES),
            Card(Card.Rank.NINE, Card.Suit.SPADES),
            Card(Card.Rank.SEVEN, Card.Suit.SPADES),
            Card(Card.Rank.FIVE, Card.Suit.SPADES),
            Card(Card.Rank.TWO, Card.Suit.HEARTS),
            Card(Card.Rank.THREE, Card.Suit.CLUBS)
        )
        
        val result = evaluator.evaluateHand(cards)
        assertEquals(HandStrength.FLUSH, result.handType)
    }

    @Test
    fun `evaluate straight returns correct strength`() {
        val cards = listOf(
            Card(Card.Rank.TEN, Card.Suit.SPADES),
            Card(Card.Rank.NINE, Card.Suit.HEARTS),
            Card(Card.Rank.EIGHT, Card.Suit.DIAMONDS),
            Card(Card.Rank.SEVEN, Card.Suit.CLUBS),
            Card(Card.Rank.SIX, Card.Suit.SPADES),
            Card(Card.Rank.TWO, Card.Suit.HEARTS),
            Card(Card.Rank.THREE, Card.Suit.CLUBS)
        )
        
        val result = evaluator.evaluateHand(cards)
        assertEquals(HandStrength.STRAIGHT, result.handType)
    }

    @Test
    fun `evaluate three of a kind returns correct strength`() {
        val cards = listOf(
            Card(Card.Rank.QUEEN, Card.Suit.SPADES),
            Card(Card.Rank.QUEEN, Card.Suit.HEARTS),
            Card(Card.Rank.QUEEN, Card.Suit.DIAMONDS),
            Card(Card.Rank.JACK, Card.Suit.CLUBS),
            Card(Card.Rank.NINE, Card.Suit.SPADES),
            Card(Card.Rank.TWO, Card.Suit.HEARTS),
            Card(Card.Rank.THREE, Card.Suit.CLUBS)
        )
        
        val result = evaluator.evaluateHand(cards)
        assertEquals(HandStrength.THREE_OF_A_KIND, result.handType)
    }

    @Test
    fun `evaluate two pair returns correct strength`() {
        val cards = listOf(
            Card(Card.Rank.KING, Card.Suit.SPADES),
            Card(Card.Rank.KING, Card.Suit.HEARTS),
            Card(Card.Rank.QUEEN, Card.Suit.DIAMONDS),
            Card(Card.Rank.QUEEN, Card.Suit.CLUBS),
            Card(Card.Rank.JACK, Card.Suit.SPADES),
            Card(Card.Rank.TWO, Card.Suit.HEARTS),
            Card(Card.Rank.THREE, Card.Suit.CLUBS)
        )
        
        val result = evaluator.evaluateHand(cards)
        assertEquals(HandStrength.TWO_PAIR, result.handType)
    }

    @Test
    fun `evaluate one pair returns correct strength`() {
        val cards = listOf(
            Card(Card.Rank.ACE, Card.Suit.SPADES),
            Card(Card.Rank.ACE, Card.Suit.HEARTS),
            Card(Card.Rank.KING, Card.Suit.DIAMONDS),
            Card(Card.Rank.QUEEN, Card.Suit.CLUBS),
            Card(Card.Rank.JACK, Card.Suit.SPADES),
            Card(Card.Rank.TWO, Card.Suit.HEARTS),
            Card(Card.Rank.THREE, Card.Suit.CLUBS)
        )
        
        val result = evaluator.evaluateHand(cards)
        assertEquals(HandStrength.ONE_PAIR, result.handType)
    }

    @Test
    fun `evaluate high card returns correct strength`() {
        val cards = listOf(
            Card(Card.Rank.ACE, Card.Suit.SPADES),
            Card(Card.Rank.KING, Card.Suit.HEARTS),
            Card(Card.Rank.QUEEN, Card.Suit.DIAMONDS),
            Card(Card.Rank.JACK, Card.Suit.CLUBS),
            Card(Card.Rank.NINE, Card.Suit.SPADES),
            Card(Card.Rank.TWO, Card.Suit.HEARTS),
            Card(Card.Rank.THREE, Card.Suit.CLUBS)
        )
        
        val result = evaluator.evaluateHand(cards)
        assertEquals(HandStrength.HIGH_CARD, result.handType)
    }

    @Test
    fun `compare hands returns correct winner`() {
        val royalFlush = listOf(
            Card(Card.Rank.ACE, Card.Suit.SPADES),
            Card(Card.Rank.KING, Card.Suit.SPADES),
            Card(Card.Rank.QUEEN, Card.Suit.SPADES),
            Card(Card.Rank.JACK, Card.Suit.SPADES),
            Card(Card.Rank.TEN, Card.Suit.SPADES)
        )
        
        val fourOfAKind = listOf(
            Card(Card.Rank.ACE, Card.Suit.SPADES),
            Card(Card.Rank.ACE, Card.Suit.HEARTS),
            Card(Card.Rank.ACE, Card.Suit.DIAMONDS),
            Card(Card.Rank.ACE, Card.Suit.CLUBS),
            Card(Card.Rank.KING, Card.Suit.SPADES)
        )
        
        val result1 = evaluator.evaluateHand(royalFlush)
        val result2 = evaluator.evaluateHand(fourOfAKind)
        
        assertTrue(evaluator.compareHands(result1, result2) > 0)
    }

    @Test
    fun `ace low straight is recognized`() {
        val cards = listOf(
            Card(Card.Rank.ACE, Card.Suit.SPADES),
            Card(Card.Rank.TWO, Card.Suit.HEARTS),
            Card(Card.Rank.THREE, Card.Suit.DIAMONDS),
            Card(Card.Rank.FOUR, Card.Suit.CLUBS),
            Card(Card.Rank.FIVE, Card.Suit.SPADES),
            Card(Card.Rank.KING, Card.Suit.HEARTS),
            Card(Card.Rank.QUEEN, Card.Suit.CLUBS)
        )
        
        val result = evaluator.evaluateHand(cards)
        assertEquals(HandStrength.STRAIGHT, result.handType)
    }
}
