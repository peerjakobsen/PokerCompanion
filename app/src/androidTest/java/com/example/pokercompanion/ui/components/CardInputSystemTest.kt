package com.example.pokercompanion.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
class CardInputSystemTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun cardInputSystem_fullWorkflow_cardSelectionAndRankSelector() {
        var selectedCards by mutableStateOf(emptySet<PlayingCard>())
        var showRankSelector by mutableStateOf(false)
        var currentSuit: Suit? by mutableStateOf(null)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Display a complete card input interface
                    Suit.values().forEach { suit ->
                        CardSuitRow(
                            suit = suit,
                            cards = selectedCards.filter { it.suit == suit }
                                .map { it }.take(5) + List(maxOf(0, 5 - selectedCards.filter { it.suit == suit }.size)) { null },
                            selectedCards = selectedCards,
                            invalidCards = emptySet(),
                            onCardClick = { index ->
                                // Show rank selector for empty slots
                                currentSuit = suit
                                showRankSelector = true
                            },
                            onCardLongClick = { index ->
                                // Remove card from selection
                                val cardsForSuit = selectedCards.filter { it.suit == suit }
                                if (index < cardsForSuit.size) {
                                    selectedCards = selectedCards - cardsForSuit[index]
                                }
                            }
                        )
                    }
                    
                    // Rank selector overlay
                    if (showRankSelector && currentSuit != null) {
                        val usedRanks = selectedCards.map { it.rank }.toSet()
                        val availableRanks = Rank.values().filterNot { usedRanks.contains(it) }
                        
                        RankSelector(
                            availableRanks = availableRanks,
                            onRankSelected = { rank ->
                                selectedCards = selectedCards + PlayingCard(rank, currentSuit!!)
                                showRankSelector = false
                                currentSuit = null
                            },
                            onDismiss = {
                                showRankSelector = false
                                currentSuit = null
                            },
                            isVisible = true
                        )
                    }
                }
            }
        }
        
        // Initially, no cards should be selected
        composeTestRule.onAllNodesWithText("?").assertCountEquals(20) // 4 suits × 5 cards each
        
        // All suit labels should be displayed
        composeTestRule.onNodeWithText("♠ Spades").assertIsDisplayed()
        composeTestRule.onNodeWithText("♥ Hearts").assertIsDisplayed()
        composeTestRule.onNodeWithText("♦ Diamonds").assertIsDisplayed()
        composeTestRule.onNodeWithText("♣ Clubs").assertIsDisplayed()
        
        // Rank selector should not be visible initially
        composeTestRule.onNodeWithText("Select Rank").assertIsNotDisplayed()
    }
    
    @Test
    fun cardInputSystem_rankSelectorWorkflow() {
        var selectedCards by mutableStateOf(emptySet<PlayingCard>())
        var showRankSelector by mutableStateOf(false)
        var currentSuit: Suit? by mutableStateOf(null)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.SPADES,
                        cards = selectedCards.filter { it.suit == Suit.SPADES }
                            .map { it }.take(5) + List(maxOf(0, 5 - selectedCards.filter { it.suit == Suit.SPADES }.size)) { null },
                        selectedCards = selectedCards,
                        invalidCards = emptySet(),
                        onCardClick = { index ->
                            currentSuit = Suit.SPADES
                            showRankSelector = true
                        },
                        onCardLongClick = { }
                    )
                    
                    if (showRankSelector && currentSuit != null) {
                        val usedRanks = selectedCards.map { it.rank }.toSet()
                        val availableRanks = Rank.values().filterNot { usedRanks.contains(it) }
                        
                        RankSelector(
                            availableRanks = availableRanks,
                            onRankSelected = { rank ->
                                selectedCards = selectedCards + PlayingCard(rank, currentSuit!!)
                                showRankSelector = false
                                currentSuit = null
                            },
                            onDismiss = {
                                showRankSelector = false
                                currentSuit = null
                            },
                            isVisible = true
                        )
                    }
                }
            }
        }
        
        // Click on empty card slot to open rank selector
        composeTestRule.onNodeWithContentDescription("Empty card slot").performClick()
        
        // Rank selector should now be visible
        composeTestRule.onNodeWithText("Select Rank").assertIsDisplayed()
        composeTestRule.onNodeWithText("A").assertIsDisplayed()
        
        // Select Ace
        composeTestRule.onNodeWithContentDescription("Select Ace").performClick()
        
        // Rank selector should close and Ace of Spades should be selected
        composeTestRule.onNodeWithText("Select Rank").assertIsNotDisplayed()
        composeTestRule.onNodeWithText("A♠").assertIsDisplayed()
    }
    
    @Test
    fun cardInputSystem_validationPreventsSelection() {
        var selectedCards by mutableStateOf(setOf(PlayingCard(Rank.ACE, Suit.HEARTS)))
        var showRankSelector by mutableStateOf(false)
        var currentSuit: Suit? by mutableStateOf(null)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.SPADES,
                        cards = emptyList(),
                        selectedCards = selectedCards,
                        invalidCards = emptySet(),
                        onCardClick = { index ->
                            currentSuit = Suit.SPADES
                            showRankSelector = true
                        },
                        onCardLongClick = { }
                    )
                    
                    if (showRankSelector && currentSuit != null) {
                        val usedRanks = selectedCards.map { it.rank }.toSet()
                        val availableRanks = Rank.values().filterNot { usedRanks.contains(it) }
                        
                        RankSelector(
                            availableRanks = availableRanks,
                            onRankSelected = { rank ->
                                selectedCards = selectedCards + PlayingCard(rank, currentSuit!!)
                                showRankSelector = false
                                currentSuit = null
                            },
                            onDismiss = {
                                showRankSelector = false
                                currentSuit = null
                            },
                            isVisible = true
                        )
                    }
                }
            }
        }
        
        // Click to open rank selector
        composeTestRule.onNodeWithContentDescription("Empty card slot").performClick()
        
        // Ace should not be available (already selected as Hearts)
        composeTestRule.onNodeWithContentDescription("Ace unavailable").assertIsDisplayed()
        
        // Other ranks should be available
        composeTestRule.onNodeWithContentDescription("Select King").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Select Queen").assertIsDisplayed()
    }
    
    @Test
    fun cardInputSystem_accessibilityAndSemantics() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.HEARTS,
                        cards = listOf(PlayingCard(Rank.ACE, Suit.HEARTS)),
                        selectedCards = setOf(PlayingCard(Rank.ACE, Suit.HEARTS)),
                        invalidCards = emptySet(),
                        onCardClick = {},
                        onCardLongClick = {}
                    )
                    
                    RankSelector(
                        availableRanks = listOf(Rank.KING, Rank.QUEEN),
                        onRankSelected = {},
                        onDismiss = {},
                        isVisible = true
                    )
                }
            }
        }
        
        // Verify accessibility descriptions
        composeTestRule.onNodeWithContentDescription("Ace of Hearts").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Select King").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Select Queen").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Jack unavailable").assertIsDisplayed()
    }
}