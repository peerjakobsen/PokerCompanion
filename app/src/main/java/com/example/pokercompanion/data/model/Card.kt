package com.example.pokercompanion.data.model

/**
 * Represents a playing card with rank and suit.
 */
data class Card(
  val rank: Rank,
  val suit: Suit
) {
  enum class Rank(val displayName: String, val value: Int) {
    TWO("2", 2),
    THREE("3", 3),
    FOUR("4", 4),
    FIVE("5", 5),
    SIX("6", 6),
    SEVEN("7", 7),
    EIGHT("8", 8),
    NINE("9", 9),
    TEN("T", 10),
    JACK("J", 11),
    QUEEN("Q", 12),
    KING("K", 13),
    ACE("A", 14)
  }

  enum class Suit(val displayName: String, val symbol: String, val color: CardColor) {
    CLUBS("Clubs", "♣", CardColor.BLACK),
    DIAMONDS("Diamonds", "♦", CardColor.RED),
    HEARTS("Hearts", "♥", CardColor.RED),
    SPADES("Spades", "♠", CardColor.BLACK)
  }

  enum class CardColor {
    RED, BLACK
  }

  /**
   * Returns a human-readable string representation of the card.
   */
  override fun toString(): String = "${rank.displayName}${suit.symbol}"

  companion object {
    /**
     * Creates a card from a string representation (e.g., "As" for Ace of Spades).
     */
    fun fromString(cardString: String): Card? {
      if (cardString.length != 2) return null
      
      val rankChar = cardString[0]
      val suitChar = cardString[1]
      
      val rank = when (rankChar.uppercaseChar()) {
        '2' -> Rank.TWO
        '3' -> Rank.THREE
        '4' -> Rank.FOUR
        '5' -> Rank.FIVE
        '6' -> Rank.SIX
        '7' -> Rank.SEVEN
        '8' -> Rank.EIGHT
        '9' -> Rank.NINE
        'T' -> Rank.TEN
        'J' -> Rank.JACK
        'Q' -> Rank.QUEEN
        'K' -> Rank.KING
        'A' -> Rank.ACE
        else -> return null
      }
      
      val suit = when (suitChar.lowercaseChar()) {
        'c' -> Suit.CLUBS
        'd' -> Suit.DIAMONDS
        'h' -> Suit.HEARTS
        's' -> Suit.SPADES
        else -> return null
      }
      
      return Card(rank, suit)
    }
  }
}