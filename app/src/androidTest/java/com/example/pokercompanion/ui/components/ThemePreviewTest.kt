package com.example.pokercompanion.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
import com.example.pokercompanion.ui.theme.PokerCompanionTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemePreviewTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun cardPill_appearanceInLightTheme() {
        composeTestRule.setContent {
            PokerCompanionTheme(darkTheme = false) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Test red cards (Hearts and Diamonds)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CardPill(
                            card = PlayingCard(Rank.ACE, Suit.HEARTS),
                            state = CardPillState.UNSELECTED
                        )
                        CardPill(
                            card = PlayingCard(Rank.KING, Suit.DIAMONDS),
                            state = CardPillState.SELECTED
                        )
                    }
                    
                    // Test black cards (Spades and Clubs)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CardPill(
                            card = PlayingCard(Rank.QUEEN, Suit.SPADES),
                            state = CardPillState.UNSELECTED
                        )
                        CardPill(
                            card = PlayingCard(Rank.JACK, Suit.CLUBS),
                            state = CardPillState.INVALID
                        )
                    }
                }
            }
        }
        
        // Verify cards are displayed correctly in light theme
        composeTestRule.onNodeWithText("A♥").assertIsDisplayed()
        composeTestRule.onNodeWithText("K♦").assertIsDisplayed()
        composeTestRule.onNodeWithText("Q♠").assertIsDisplayed()
        composeTestRule.onNodeWithText("J♣").assertIsDisplayed()
    }
    
    @Test
    fun cardPill_appearanceInDarkTheme() {
        composeTestRule.setContent {
            PokerCompanionTheme(darkTheme = true) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Test red cards (Hearts and Diamonds)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CardPill(
                            card = PlayingCard(Rank.ACE, Suit.HEARTS),
                            state = CardPillState.UNSELECTED
                        )
                        CardPill(
                            card = PlayingCard(Rank.KING, Suit.DIAMONDS),
                            state = CardPillState.SELECTED
                        )
                    }
                    
                    // Test black cards (Spades and Clubs)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CardPill(
                            card = PlayingCard(Rank.QUEEN, Suit.SPADES),
                            state = CardPillState.UNSELECTED
                        )
                        CardPill(
                            card = PlayingCard(Rank.JACK, Suit.CLUBS),
                            state = CardPillState.INVALID
                        )
                    }
                }
            }
        }
        
        // Verify cards are displayed correctly in dark theme
        composeTestRule.onNodeWithText("A♥").assertIsDisplayed()
        composeTestRule.onNodeWithText("K♦").assertIsDisplayed()
        composeTestRule.onNodeWithText("Q♠").assertIsDisplayed()
        composeTestRule.onNodeWithText("J♣").assertIsDisplayed()
    }
    
    @Test
    fun cardPill_stealthModeInLightTheme() {
        composeTestRule.setContent {
            PokerCompanionTheme(darkTheme = false) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CardPill(
                        card = PlayingCard(Rank.ACE, Suit.HEARTS),
                        state = CardPillState.UNSELECTED,
                        stealthMode = true
                    )
                    CardPill(
                        card = PlayingCard(Rank.KING, Suit.SPADES),
                        state = CardPillState.UNSELECTED,
                        stealthMode = true
                    )
                }
            }
        }
        
        // Stealth mode cards should still be displayed but with reduced contrast
        composeTestRule.onNodeWithText("A♥").assertIsDisplayed()
        composeTestRule.onNodeWithText("K♠").assertIsDisplayed()
    }
    
    @Test
    fun cardPill_stealthModeInDarkTheme() {
        composeTestRule.setContent {
            PokerCompanionTheme(darkTheme = true) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CardPill(
                        card = PlayingCard(Rank.ACE, Suit.HEARTS),
                        state = CardPillState.UNSELECTED,
                        stealthMode = true
                    )
                    CardPill(
                        card = PlayingCard(Rank.KING, Suit.SPADES),
                        state = CardPillState.UNSELECTED,
                        stealthMode = true
                    )
                }
            }
        }
        
        // Stealth mode cards should still be displayed but with reduced contrast
        composeTestRule.onNodeWithText("A♥").assertIsDisplayed()
        composeTestRule.onNodeWithText("K♠").assertIsDisplayed()
    }
    
    @Test
    fun cardSuitRow_appearanceInLightTheme() {
        composeTestRule.setContent {
            PokerCompanionTheme(darkTheme = false) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.HEARTS,
                        cards = listOf(
                            PlayingCard(Rank.ACE, Suit.HEARTS),
                            PlayingCard(Rank.KING, Suit.HEARTS),
                            null, null, null
                        ),
                        selectedCards = setOf(PlayingCard(Rank.ACE, Suit.HEARTS)),
                        invalidCards = emptySet(),
                        onCardClick = {},
                        onCardLongClick = {}
                    )
                }
            }
        }
        
        // Verify suit row components in light theme
        composeTestRule.onNodeWithText("♥ Hearts").assertIsDisplayed()
        composeTestRule.onNodeWithText("A♥").assertIsDisplayed()
        composeTestRule.onNodeWithText("K♥").assertIsDisplayed()
    }
    
    @Test
    fun cardSuitRow_appearanceInDarkTheme() {
        composeTestRule.setContent {
            PokerCompanionTheme(darkTheme = true) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.SPADES,
                        cards = listOf(
                            PlayingCard(Rank.ACE, Suit.SPADES),
                            PlayingCard(Rank.KING, Suit.SPADES),
                            null, null, null
                        ),
                        selectedCards = setOf(PlayingCard(Rank.ACE, Suit.SPADES)),
                        invalidCards = emptySet(),
                        onCardClick = {},
                        onCardLongClick = {}
                    )
                }
            }
        }
        
        // Verify suit row components in dark theme
        composeTestRule.onNodeWithText("♠ Spades").assertIsDisplayed()
        composeTestRule.onNodeWithText("A♠").assertIsDisplayed()
        composeTestRule.onNodeWithText("K♠").assertIsDisplayed()
    }
    
    @Test
    fun rankSelector_appearanceInBothThemes() {
        // Test light theme
        composeTestRule.setContent {
            PokerCompanionTheme(darkTheme = false) {
                RankSelector(
                    availableRanks = listOf(Rank.ACE, Rank.KING, Rank.QUEEN),
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        composeTestRule.onNodeWithText("Select Rank").assertIsDisplayed()
        composeTestRule.onNodeWithText("A").assertIsDisplayed()
        
        // Test dark theme
        composeTestRule.setContent {
            PokerCompanionTheme(darkTheme = true) {
                RankSelector(
                    availableRanks = listOf(Rank.ACE, Rank.KING, Rank.QUEEN),
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        composeTestRule.onNodeWithText("Select Rank").assertIsDisplayed()
        composeTestRule.onNodeWithText("A").assertIsDisplayed()
    }
    
    @Test
    fun allComponents_stealthModeInBothThemes() {
        // Test stealth mode in light theme
        composeTestRule.setContent {
            PokerCompanionTheme(darkTheme = false) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.DIAMONDS,
                        cards = listOf(PlayingCard(Rank.ACE, Suit.DIAMONDS)),
                        selectedCards = emptySet(),
                        invalidCards = emptySet(),
                        onCardClick = {},
                        onCardLongClick = {},
                        stealthMode = true
                    )
                    
                    RankSelector(
                        availableRanks = listOf(Rank.ACE, Rank.KING),
                        onRankSelected = {},
                        onDismiss = {},
                        isVisible = true,
                        stealthMode = true
                    )
                }
            }
        }
        
        // Components should still be functional in stealth mode
        composeTestRule.onNodeWithText("♦ Diamonds").assertIsDisplayed()
        composeTestRule.onNodeWithText("A♦").assertIsDisplayed()
        composeTestRule.onNodeWithText("Select Rank").assertIsDisplayed()
        
        // Test stealth mode in dark theme
        composeTestRule.setContent {
            PokerCompanionTheme(darkTheme = true) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.CLUBS,
                        cards = listOf(PlayingCard(Rank.KING, Suit.CLUBS)),
                        selectedCards = emptySet(),
                        invalidCards = emptySet(),
                        onCardClick = {},
                        onCardLongClick = {},
                        stealthMode = true
                    )
                }
            }
        }
        
        // Components should still be functional in dark stealth mode
        composeTestRule.onNodeWithText("♣ Clubs").assertIsDisplayed()
        composeTestRule.onNodeWithText("K♣").assertIsDisplayed()
    }
}