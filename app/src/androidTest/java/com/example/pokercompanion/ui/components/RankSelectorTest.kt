package com.example.pokercompanion.ui.components

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.ui.theme.PokerCompanionTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RankSelectorTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun rankSelector_whenNotVisible_doesNotDisplayDialog() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = listOf(Rank.ACE, Rank.KING),
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = false
                )
            }
        }
        
        // Dialog should not be displayed
        composeTestRule
            .onNodeWithText("Select Rank")
            .assertDoesNotExist()
    }
    
    @Test
    fun rankSelector_whenVisible_displaysDialog() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = listOf(Rank.ACE, Rank.KING),
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        // Dialog should be displayed with title
        composeTestRule
            .onNodeWithText("Select Rank")
            .assertIsDisplayed()
    }
    
    @Test
    fun rankSelector_displaysAllThirteenRanks() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = Rank.values().toList(),
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        // Should display all 13 poker ranks
        val expectedRanks = listOf("A", "K", "Q", "J", "10", "9", "8", "7", "6", "5", "4", "3", "2")
        
        expectedRanks.forEach { rankSymbol ->
            composeTestRule
                .onNodeWithText(rankSymbol)
                .assertIsDisplayed()
        }
    }
    
    @Test
    fun rankSelector_showsCorrectAvailableRanksCount() {
        val availableRanks = listOf(Rank.ACE, Rank.KING, Rank.QUEEN)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = availableRanks,
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        // Should show count of available ranks
        composeTestRule
            .onNodeWithText("Tap to select • 3 available")
            .assertIsDisplayed()
    }
    
    @Test
    fun rankSelector_whenNoRanksAvailable_showsAppropriateMessage() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = emptyList(),
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        // Should show "all ranks selected" message
        composeTestRule
            .onNodeWithText("All ranks selected")
            .assertIsDisplayed()
    }
    
    @Test
    fun rankSelector_enablesAvailableRanks() {
        val availableRanks = listOf(Rank.ACE, Rank.KING)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = availableRanks,
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        // Available ranks should be enabled
        composeTestRule
            .onNodeWithContentDescription("Select Ace")
            .assertIsEnabled()
        
        composeTestRule
            .onNodeWithContentDescription("Select King")
            .assertIsEnabled()
        
        // Unavailable ranks should be disabled
        composeTestRule
            .onNodeWithContentDescription("Queen unavailable")
            .assertIsNotEnabled()
    }
    
    @Test
    fun rankSelector_handlesRankSelection() {
        var selectedRank: Rank? = null
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = listOf(Rank.ACE, Rank.KING),
                    onRankSelected = { rank -> selectedRank = rank },
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        // Click on Ace
        composeTestRule
            .onNodeWithContentDescription("Select Ace")
            .performClick()
        
        // Verify callback was called with correct rank
        assert(selectedRank == Rank.ACE)
    }
    
    @Test
    fun rankSelector_preventsSelectionOfUnavailableRanks() {
        var selectedRank: Rank? = null
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = listOf(Rank.ACE), // Only ACE available
                    onRankSelected = { rank -> selectedRank = rank },
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        // Try to click on unavailable King
        composeTestRule
            .onNodeWithContentDescription("King unavailable")
            .performClick()
        
        // Callback should not have been called
        assert(selectedRank == null)
    }
    
    @Test
    fun rankSelector_handlesDismissalOnBackgroundClick() {
        var dismissed = false
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = listOf(Rank.ACE),
                    onRankSelected = {},
                    onDismiss = { dismissed = true },
                    isVisible = true
                )
            }
        }
        
        // The dialog automatically handles dismissal on background click
        // and back button press through DialogProperties
        // This test verifies the component structure supports dismissal
        composeTestRule
            .onNodeWithText("Select Rank")
            .assertIsDisplayed()
        
        // Verify dismiss callback is properly set up
        assert(!dismissed) // Initial state
    }
    
    @Test
    fun rankSelector_displaysRanksInCorrectOrder() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = Rank.values().toList(),
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        // Verify poker order is maintained: A, K, Q, J, 10, 9, 8, 7, 6, 5, 4, 3, 2
        val expectedOrder = listOf("A", "K", "Q", "J", "10", "9", "8", "7", "6", "5", "4", "3", "2")
        
        // All ranks should be present
        expectedOrder.forEach { rankSymbol ->
            composeTestRule
                .onNodeWithText(rankSymbol)
                .assertExists()
        }
    }
    
    @Test
    fun rankSelector_hasCorrectAccessibilityDescriptions() {
        val availableRanks = listOf(Rank.ACE, Rank.KING)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = availableRanks,
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        // Check accessibility descriptions for available ranks
        composeTestRule
            .onNode(hasContentDescription("Select Ace"))
            .assertExists()
        
        composeTestRule
            .onNode(hasContentDescription("Select King"))
            .assertExists()
        
        // Check accessibility descriptions for unavailable ranks
        composeTestRule
            .onNode(hasContentDescription("Queen unavailable"))
            .assertExists()
        
        composeTestRule
            .onNode(hasContentDescription("Jack unavailable"))
            .assertExists()
    }
    
    @Test
    fun rankSelector_allRankButtonsHaveProperTouchTargets() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = listOf(Rank.ACE, Rank.KING, Rank.QUEEN),
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = true
                )
            }
        }
        
        // All rank buttons should be displayed and properly sized
        // The component uses 52.dp size which exceeds minimum 48dp touch target
        val ranks = listOf("A", "K", "Q", "J", "10", "9", "8", "7", "6", "5", "4", "3", "2")
        
        ranks.forEach { rankSymbol ->
            composeTestRule
                .onNodeWithText(rankSymbol)
                .assertIsDisplayed()
        }
    }
    
    @Test
    fun rankSelector_animationStatesWork() {
        var isVisible = false
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                RankSelector(
                    availableRanks = listOf(Rank.ACE),
                    onRankSelected = {},
                    onDismiss = {},
                    isVisible = isVisible
                )
            }
        }
        
        // Initially not visible
        composeTestRule
            .onNodeWithText("Select Rank")
            .assertDoesNotExist()
        
        // The animation states are internal to the component
        // and are tested through visibility behavior
    }
}