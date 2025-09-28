package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.model.PlayingCard
import org.junit.Test
import org.junit.Assert.*

class CardConverterTest {

    @Test
    fun `toEquityCard converts all ranks correctly`() {
        val testCases = mapOf(
            com.example.pokercompanion.model.Rank.TWO to Card.Rank.TWO,
            com.example.pokercompanion.model.Rank.THREE to Card.Rank.THREE,
            com.example.pokercompanion.model.Rank.FOUR to Card.Rank.FOUR,
            com.example.pokercompanion.model.Rank.FIVE to Card.Rank.FIVE,
            com.example.pokercompanion.model.Rank.SIX to Card.Rank.SIX,
            com.example.pokercompanion.model.Rank.SEVEN to Card.Rank.SEVEN,
            com.example.pokercompanion.model.Rank.EIGHT to Card.Rank.EIGHT,
            com.example.pokercompanion.model.Rank.NINE to Card.Rank.NINE,
            com.example.pokercompanion.model.Rank.TEN to Card.Rank.TEN,
            com.example.pokercompanion.model.Rank.JACK to Card.Rank.JACK,
            com.example.pokercompanion.model.Rank.QUEEN to Card.Rank.QUEEN,
            com.example.pokercompanion.model.Rank.KING to Card.Rank.KING,
            com.example.pokercompanion.model.Rank.ACE to Card.Rank.ACE
        )

        testCases.forEach { (playingRank, expectedEquityRank) ->
            val playingCard = PlayingCard(playingRank, com.example.pokercompanion.model.Suit.SPADES)
            val equityCard = CardConverter.toEquityCard(playingCard)
            
            assertEquals(expectedEquityRank, equityCard.rank)
        }
    }

    @Test
    fun `toEquityCard converts all suits correctly`() {
        val testCases = mapOf(
            com.example.pokercompanion.model.Suit.SPADES to Card.Suit.SPADES,
            com.example.pokercompanion.model.Suit.HEARTS to Card.Suit.HEARTS,
            com.example.pokercompanion.model.Suit.DIAMONDS to Card.Suit.DIAMONDS,
            com.example.pokercompanion.model.Suit.CLUBS to Card.Suit.CLUBS
        )

        testCases.forEach { (playingSuit, expectedEquitySuit) ->
            val playingCard = PlayingCard(com.example.pokercompanion.model.Rank.ACE, playingSuit)
            val equityCard = CardConverter.toEquityCard(playingCard)
            
            assertEquals(expectedEquitySuit, equityCard.suit)
        }
    }

    @Test
    fun `toEquityCard converts specific card correctly`() {
        val playingCard = PlayingCard(
            com.example.pokercompanion.model.Rank.ACE,
            com.example.pokercompanion.model.Suit.SPADES
        )
        
        val equityCard = CardConverter.toEquityCard(playingCard)
        
        assertEquals(Card.Rank.ACE, equityCard.rank)
        assertEquals(Card.Suit.SPADES, equityCard.suit)
    }

    @Test
    fun `toEquityCards converts list of cards correctly`() {
        val playingCards = listOf(
            PlayingCard(com.example.pokercompanion.model.Rank.ACE, com.example.pokercompanion.model.Suit.SPADES),
            PlayingCard(com.example.pokercompanion.model.Rank.KING, com.example.pokercompanion.model.Suit.HEARTS),
            PlayingCard(com.example.pokercompanion.model.Rank.QUEEN, com.example.pokercompanion.model.Suit.DIAMONDS)
        )
        
        val equityCards = CardConverter.toEquityCards(playingCards)
        
        assertEquals(3, equityCards.size)
        assertEquals(Card.Rank.ACE, equityCards[0].rank)
        assertEquals(Card.Suit.SPADES, equityCards[0].suit)
        assertEquals(Card.Rank.KING, equityCards[1].rank)
        assertEquals(Card.Suit.HEARTS, equityCards[1].suit)
        assertEquals(Card.Rank.QUEEN, equityCards[2].rank)
        assertEquals(Card.Suit.DIAMONDS, equityCards[2].suit)
    }

    @Test
    fun `toEquityCards handles empty list`() {
        val equityCards = CardConverter.toEquityCards(emptyList())
        
        assertTrue(equityCards.isEmpty())
    }
}
