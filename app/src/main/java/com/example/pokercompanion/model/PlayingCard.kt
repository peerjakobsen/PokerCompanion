package com.example.pokercompanion.model

enum class Suit(val symbol: String, val displayName: String) {
    SPADES("♠", "Spades"),
    HEARTS("♥", "Hearts"),
    DIAMONDS("♦", "Diamonds"),
    CLUBS("♣", "Clubs")
}

enum class Rank(val symbol: String, val displayName: String, val value: Int) {
    TWO("2", "Two", 2),
    THREE("3", "Three", 3),
    FOUR("4", "Four", 4),
    FIVE("5", "Five", 5),
    SIX("6", "Six", 6),
    SEVEN("7", "Seven", 7),
    EIGHT("8", "Eight", 8),
    NINE("9", "Nine", 9),
    TEN("10", "Ten", 10),
    JACK("J", "Jack", 11),
    QUEEN("Q", "Queen", 12),
    KING("K", "King", 13),
    ACE("A", "Ace", 14)
}

data class PlayingCard(
    val rank: Rank,
    val suit: Suit
) {
    val displayText: String
        get() = "${rank.symbol}${suit.symbol}"
    
    val contentDescription: String
        get() = "${rank.displayName} of ${suit.displayName}"
    
    val isRed: Boolean
        get() = suit == Suit.HEARTS || suit == Suit.DIAMONDS
    
    val isBlack: Boolean
        get() = suit == Suit.SPADES || suit == Suit.CLUBS
}