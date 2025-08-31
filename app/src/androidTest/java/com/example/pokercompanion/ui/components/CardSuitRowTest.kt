package com.example.pokercompanion.ui.components

import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performLongClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
import com.example.pokercompanion.ui.theme.PokerCompanionTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CardSuitRowTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun cardSuitRow_displaysCorrectSuitLabel() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardSuitRow(
                    suit = Suit.SPADES,
                    cards = emptyList(),
                    selectedCards = emptySet(),
                    invalidCards = emptySet(),
                    onCardClick = {},
                    onCardLongClick = {}
                )
            }
        }
        
        composeTestRule
            .onNodeWithText("♠ Spades")
            .assertIsDisplayed()
    }
    
    @Test
    fun cardSuitRow_displaysAllSuits() {
        Suit.values().forEach { suit ->
            composeTestRule.setContent {
                PokerCompanionTheme {
                    CardSuitRow(
                        suit = suit,
                        cards = emptyList(),
                        selectedCards = emptySet(),
                        invalidCards = emptySet(),
                        onCardClick = {},
                        onCardLongClick = {}
                    )
                }
            }
            
            composeTestRule
                .onNodeWithText("${suit.symbol} ${suit.displayName}")
                .assertIsDisplayed()
        }
    }
    
    @Test
    fun cardSuitRow_displaysExactlyFiveCardSlots() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardSuitRow(
                    suit = Suit.HEARTS,
                    cards = emptyList(),
                    selectedCards = emptySet(),
                    invalidCards = emptySet(),
                    onCardClick = {},
                    onCardLongClick = {}
                )
            }
        }
        
        // Should have exactly 5 empty card slots (showing "?" for empty slots)
        composeTestRule
            .onAllNodesWithText("?")
            .assertCountEquals(5)
    }
    
    @Test
    fun cardSuitRow_displaysCardsCorrectly() {
        val cards = listOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.KING, Suit.SPADES),
            null,
            null,
            null
        )
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardSuitRow(
                    suit = Suit.SPADES,
                    cards = cards,
                    selectedCards = emptySet(),
                    invalidCards = emptySet(),
                    onCardClick = {},
                    onCardLongClick = {}
                )
            }
        }
        
        // Check that filled cards are displayed
        composeTestRule
            .onNodeWithText("A♠")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("K♠")
            .assertIsDisplayed()
        
        // Check that empty slots are displayed
        composeTestRule
            .onAllNodesWithText("?")
            .assertCountEquals(3)
    }
    
    @Test
    fun cardSuitRow_handlesCardSelection() {
        val selectedCard = PlayingCard(Rank.ACE, Suit.SPADES)
        val cards = listOf(selectedCard, null, null, null, null)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardSuitRow(
                    suit = Suit.SPADES,
                    cards = cards,
                    selectedCards = setOf(selectedCard),
                    invalidCards = emptySet(),
                    onCardClick = {},
                    onCardLongClick = {}
                )
            }
        }
        
        // The selected card should be displayed
        composeTestRule
            .onNodeWithText("A♠")
            .assertIsDisplayed()
    }
    
    @Test
    fun cardSuitRow_handlesInvalidCards() {
        val invalidCard = PlayingCard(Rank.ACE, Suit.HEARTS)
        val cards = listOf(invalidCard, null, null, null, null)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardSuitRow(
                    suit = Suit.HEARTS,
                    cards = cards,
                    selectedCards = emptySet(),
                    invalidCards = setOf(invalidCard),
                    onCardClick = {},
                    onCardLongClick = {}
                )
            }
        }
        
        // The invalid card should still be displayed
        composeTestRule
            .onNodeWithText("A♥")
            .assertIsDisplayed()
    }
    
    @Test
    fun cardSuitRow_handlesClickInteractions() {
        var clickedIndex = -1
        var longClickedIndex = -1
        
        val cards = listOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            null,
            null,
            null,
            null
        )
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardSuitRow(
                    suit = Suit.SPADES,
                    cards = cards,
                    selectedCards = emptySet(),
                    invalidCards = emptySet(),
                    onCardClick = { index -> clickedIndex = index },
                    onCardLongClick = { index -> longClickedIndex = index }
                )
            }
        }
        
        // Test click on first card
        composeTestRule
            .onNodeWithContentDescription("Ace of Spades")
            .performClick()
        
        assert(clickedIndex == 0)
        
        // Test long click on first card
        composeTestRule
            .onNodeWithContentDescription("Ace of Spades")
            .performLongClick()
        
        assert(longClickedIndex == 0)
    }
    
    @Test
    fun cardSuitRow_hasCorrectAccessibilityDescription() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardSuitRow(
                    suit = Suit.DIAMONDS,
                    cards = emptyList(),
                    selectedCards = emptySet(),
                    invalidCards = emptySet(),
                    onCardClick = {},
                    onCardLongClick = {}
                )
            }
        }
        
        // Check that the row has appropriate accessibility description
        composeTestRule
            .onNode(hasContentDescription("Row of Diamonds cards"))
            .assertExists()
    }
    
    @Test
    fun cardSuitRow_handlesScrolling() {
        // Test with many cards to verify horizontal scrolling works
        val manyCards = listOf(
            PlayingCard(Rank.ACE, Suit.CLUBS),
            PlayingCard(Rank.KING, Suit.CLUBS),
            PlayingCard(Rank.QUEEN, Suit.CLUBS),
            PlayingCard(Rank.JACK, Suit.CLUBS),
            PlayingCard(Rank.TEN, Suit.CLUBS)
        )
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardSuitRow(
                    suit = Suit.CLUBS,
                    cards = manyCards,
                    selectedCards = emptySet(),
                    invalidCards = emptySet(),
                    onCardClick = {},
                    onCardLongClick = {}
                )
            }
        }
        
        // All 5 cards should be displayed
        composeTestRule
            .onNodeWithText("A♣")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("K♣")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Q♣")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("J♣")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("10♣")
            .assertIsDisplayed()
    }
}