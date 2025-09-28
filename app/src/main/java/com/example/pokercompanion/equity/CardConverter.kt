package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.model.PlayingCard

object CardConverter {
    
    fun toEquityCard(playingCard: PlayingCard): Card {
        val rank = when (playingCard.rank) {
            com.example.pokercompanion.model.Rank.TWO -> Card.Rank.TWO
            com.example.pokercompanion.model.Rank.THREE -> Card.Rank.THREE
            com.example.pokercompanion.model.Rank.FOUR -> Card.Rank.FOUR
            com.example.pokercompanion.model.Rank.FIVE -> Card.Rank.FIVE
            com.example.pokercompanion.model.Rank.SIX -> Card.Rank.SIX
            com.example.pokercompanion.model.Rank.SEVEN -> Card.Rank.SEVEN
            com.example.pokercompanion.model.Rank.EIGHT -> Card.Rank.EIGHT
            com.example.pokercompanion.model.Rank.NINE -> Card.Rank.NINE
            com.example.pokercompanion.model.Rank.TEN -> Card.Rank.TEN
            com.example.pokercompanion.model.Rank.JACK -> Card.Rank.JACK
            com.example.pokercompanion.model.Rank.QUEEN -> Card.Rank.QUEEN
            com.example.pokercompanion.model.Rank.KING -> Card.Rank.KING
            com.example.pokercompanion.model.Rank.ACE -> Card.Rank.ACE
        }
        
        val suit = when (playingCard.suit) {
            com.example.pokercompanion.model.Suit.SPADES -> Card.Suit.SPADES
            com.example.pokercompanion.model.Suit.HEARTS -> Card.Suit.HEARTS
            com.example.pokercompanion.model.Suit.DIAMONDS -> Card.Suit.DIAMONDS
            com.example.pokercompanion.model.Suit.CLUBS -> Card.Suit.CLUBS
        }
        
        return Card(rank, suit)
    }
    
    fun toEquityCards(playingCards: List<PlayingCard>): List<Card> {
        return playingCards.map { toEquityCard(it) }
    }
}
