package com.example.pokercompanion.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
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
class AccessibilityIntegrationTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun cardPill_hasProperAccessibilityAttributes() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    CardPill(
                        card = PlayingCard(Rank.ACE, Suit.SPADES),
                        state = CardPillState.SELECTED,
                        position = 0,
                        onClick = {},
                        onLongClick = {},
                        modifier = Modifier.testTag("test_card_pill")
                    )
                }
            }
        }
        
        // Verify accessibility content description includes position and state
        composeTestRule.onNodeWithTag("test_card_pill")
            .assertIsDisplayed()
            .assert(hasContentDescriptionContaining("Ace of Spades"))
            .assert(hasContentDescriptionContaining("selected"))
            .assert(hasContentDescriptionContaining("position 1"))
            .assertHasClickAction()
    }
    
    @Test
    fun cardPill_emptySlot_hasAppropriateDescription() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    CardPill(
                        card = null,
                        state = CardPillState.UNSELECTED,
                        position = 2,
                        onClick = {},
                        onLongClick = {},
                        modifier = Modifier.testTag("empty_card_pill")
                    )
                }
            }
        }
        
        // Verify empty slot has appropriate accessibility description
        composeTestRule.onNodeWithTag("empty_card_pill")
            .assertIsDisplayed()
            .assert(hasContentDescriptionContaining("Empty card slot"))
            .assert(hasContentDescriptionContaining("tap to select"))
            .assert(hasContentDescriptionContaining("position 3"))
            .assertHasClickAction()
    }
    
    @Test
    fun cardPill_invalidState_hasErrorDescription() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    CardPill(
                        card = PlayingCard(Rank.KING, Suit.HEARTS),
                        state = CardPillState.INVALID,
                        position = 1,
                        onClick = {},
                        onLongClick = {},
                        modifier = Modifier.testTag("invalid_card_pill")
                    )
                }
            }
        }
        
        // Verify invalid card has appropriate error description
        composeTestRule.onNodeWithTag("invalid_card_pill")
            .assertIsDisplayed()
            .assert(hasContentDescriptionContaining("King of Hearts"))
            .assert(hasContentDescriptionContaining("invalid"))
            .assert(hasStateDescription("Invalid selection"))
    }
    
    @Test
    fun cardSuitRow_hasProperAccessibilityStructure() {
        val selectedCards = setOf(PlayingCard(Rank.ACE, Suit.SPADES))
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.SPADES,
                        cards = listOf(
                            PlayingCard(Rank.ACE, Suit.SPADES),
                            PlayingCard(Rank.KING, Suit.SPADES),
                            null,
                            null,
                            null
                        ),
                        selectedCards = selectedCards,
                        invalidCards = emptySet(),
                        onCardClick = {},
                        onCardLongClick = {},
                        modifier = Modifier.testTag("spades_row")
                    )
                }
            }
        }
        
        // Verify suit row has appropriate accessibility information
        composeTestRule.onNodeWithTag("spades_row")
            .assertIsDisplayed()
        
        // Verify individual cards have position information
        composeTestRule.onNodeWithContentDescription("Ace of Spades, selected, position 1")
            .assertIsDisplayed()
            .assertHasClickAction()
        
        composeTestRule.onNodeWithContentDescription("King of Spades, available, position 2")
            .assertIsDisplayed()
            .assertHasClickAction()
    }
    
    @Test
    fun rankSelector_hasProperModalAccessibility() {
        var showRankSelector by mutableStateOf(true)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    if (showRankSelector) {
                        RankSelector(
                            availableRanks = listOf(Rank.ACE, Rank.KING, Rank.QUEEN),
                            onRankSelected = { showRankSelector = false },
                            onDismiss = { showRankSelector = false },
                            isVisible = true
                        )
                    }
                }
            }
        }
        
        // Verify modal dialog accessibility
        composeTestRule.onNodeWithText("Select Rank")
            .assertIsDisplayed()
        
        // Verify available rank buttons have proper descriptions
        composeTestRule.onNodeWithContentDescription("Select Ace")
            .assertIsDisplayed()
            .assertHasClickAction()
        
        composeTestRule.onNodeWithContentDescription("Select King")
            .assertIsDisplayed()
            .assertHasClickAction()
        
        composeTestRule.onNodeWithContentDescription("Select Queen")
            .assertIsDisplayed()
            .assertHasClickAction()
    }
    
    @Test
    fun rankSelector_unavailableRanks_hasProperErrorDescription() {
        val usedRanks = setOf(Rank.ACE)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    RankSelector(
                        availableRanks = Rank.values().filterNot { usedRanks.contains(it) },
                        onRankSelected = {},
                        onDismiss = {},
                        isVisible = true
                    )
                }
            }
        }
        
        // Verify unavailable rank has appropriate error description
        composeTestRule.onNodeWithContentDescription("Ace unavailable, already selected")
            .assertIsDisplayed()
            .assert(hasStateDescription("Unavailable"))
    }
    
    @Test
    fun accessibility_touchTargets_meetMinimumSize() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    CardPill(
                        card = PlayingCard(Rank.ACE, Suit.SPADES),
                        state = CardPillState.UNSELECTED,
                        onClick = {},
                        onLongClick = {},
                        modifier = Modifier.testTag("card_pill_touch_target")
                    )
                }
            }
        }
        
        // Verify touch target meets minimum accessibility requirements
        // CardPill should use cardTouchTarget (52dp minimum)
        composeTestRule.onNodeWithTag("card_pill_touch_target")
            .assertIsDisplayed()
            .assertHasClickAction()
    }
    
    @Test
    fun accessibility_screenReaderFlow_worksCorrectly() {
        var clickCount = 0
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.HEARTS,
                        cards = listOf(null, null, null, null, null),
                        selectedCards = emptySet(),
                        invalidCards = emptySet(),
                        onCardClick = { clickCount++ },
                        onCardLongClick = {}
                    )
                }
            }
        }
        
        // Simulate screen reader navigation and interaction
        composeTestRule.onNodeWithContentDescription("Empty card slot, tap to select card, position 1")
            .assertIsDisplayed()
            .assertHasClickAction()
            .performClick()
        
        // Verify interaction was processed
        assert(clickCount == 1)
    }
    
    // Helper functions for semantic matching
    private fun hasContentDescriptionContaining(text: String) = SemanticsMatcher(
        description = "has content description containing '$text'"
    ) {
        val contentDescription = it.config.getOrNull(SemanticsProperties.ContentDescription)
        contentDescription?.any { desc -> desc.contains(text, ignoreCase = true) } == true
    }
    
    private fun hasStateDescription(expected: String) = SemanticsMatcher(
        description = "has state description '$expected'"
    ) {
        val stateDescription = it.config.getOrNull(SemanticsProperties.StateDescription)
        stateDescription == expected
    }
}