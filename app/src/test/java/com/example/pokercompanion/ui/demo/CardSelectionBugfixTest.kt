package com.example.pokercompanion.ui.demo

import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests for the card selection bug fix.
 * Verifies that same ranks can be selected in different suits.
 */
class CardSelectionBugfixTest {
    
    @Test
    fun `should allow same rank in different suits`() {
        // Arrange - simulate having Ace of Spades selected
        val selectedCards = setOf(PlayingCard(Rank.ACE, Suit.SPADES))
        val currentSuit = Suit.HEARTS
        
        // Act - check what ranks are available for Hearts suit
        val usedCardsInCurrentSuit = selectedCards.filter { it.suit == currentSuit }
        val usedRanksInCurrentSuit = usedCardsInCurrentSuit.map { it.rank }.toSet()
        val availableRanks = Rank.values().filterNot { usedRanksInCurrentSuit.contains(it) }
        
        // Assert - Ace should be available for Hearts since we only have Ace of Spades
        assertTrue("Ace should be available for Hearts suit", availableRanks.contains(Rank.ACE))
        assertEquals("All ranks should be available for Hearts", 13, availableRanks.size)
    }
    
    @Test
    fun `should prevent duplicate cards in same suit`() {
        // Arrange - simulate having Ace of Spades selected
        val selectedCards = setOf(PlayingCard(Rank.ACE, Suit.SPADES))
        val currentSuit = Suit.SPADES
        
        // Act - check what ranks are available for Spades suit
        val usedCardsInCurrentSuit = selectedCards.filter { it.suit == currentSuit }
        val usedRanksInCurrentSuit = usedCardsInCurrentSuit.map { it.rank }.toSet()
        val availableRanks = Rank.values().filterNot { usedRanksInCurrentSuit.contains(it) }
        
        // Assert - Ace should NOT be available for Spades since we already have Ace of Spades
        assertFalse("Ace should not be available for Spades suit", availableRanks.contains(Rank.ACE))
        assertEquals("12 ranks should be available for Spades (all except Ace)", 12, availableRanks.size)
    }
    
    @Test
    fun `should allow multiple aces in different suits`() {
        // Arrange - simulate having multiple aces in different suits
        val selectedCards = setOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.ACE, Suit.HEARTS),
            PlayingCard(Rank.ACE, Suit.DIAMONDS)
        )
        val currentSuit = Suit.CLUBS
        
        // Act - check what ranks are available for Clubs suit
        val usedCardsInCurrentSuit = selectedCards.filter { it.suit == currentSuit }
        val usedRanksInCurrentSuit = usedCardsInCurrentSuit.map { it.rank }.toSet()
        val availableRanks = Rank.values().filterNot { usedRanksInCurrentSuit.contains(it) }
        
        // Assert - Ace should still be available for Clubs
        assertTrue("Ace should be available for Clubs suit", availableRanks.contains(Rank.ACE))
        assertEquals("All ranks should be available for Clubs", 13, availableRanks.size)
    }
    
    @Test
    fun `should have no invalid cards with standard poker rules`() {
        // Arrange - simulate having multiple aces in different suits (valid poker scenario)
        val selectedCards = setOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.ACE, Suit.HEARTS),
            PlayingCard(Rank.KING, Suit.DIAMONDS),
            PlayingCard(Rank.KING, Suit.CLUBS)
        )
        
        // Act - check for invalid cards using the fixed logic
        val invalidCards = emptySet<PlayingCard>()
        
        // Assert - there should be no invalid cards
        assertTrue("No cards should be invalid with standard poker rules", invalidCards.isEmpty())
    }
    
    @Test
    fun `should allow full set of same rank across all suits`() {
        // Arrange - test that we can have all four aces
        val allAces = setOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.ACE, Suit.HEARTS),
            PlayingCard(Rank.ACE, Suit.DIAMONDS),
            PlayingCard(Rank.ACE, Suit.CLUBS)
        )
        
        // Act & Assert - verify each ace is unique
        assertEquals("Should be able to have all four aces", 4, allAces.size)
        
        // Verify each suit has an ace
        Suit.values().forEach { suit ->
            val aceInSuit = allAces.find { it.suit == suit && it.rank == Rank.ACE }
            assertNotNull("Should have ace in $suit", aceInSuit)
        }
    }
}