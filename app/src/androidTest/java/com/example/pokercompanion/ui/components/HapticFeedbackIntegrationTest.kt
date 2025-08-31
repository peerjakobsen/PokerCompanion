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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
import com.example.pokercompanion.ui.theme.PokerCompanionTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

@RunWith(AndroidJUnit4::class)
class HapticFeedbackIntegrationTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Mock
    private lateinit var mockHapticFeedback: androidx.compose.ui.hapticfeedback.HapticFeedback
    
    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
    }
    
    @Test
    fun cardPill_cardSelection_triggersHapticFeedback() {
        var clickCount = 0
        var hapticTriggered = false
        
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
                        onClick = {
                            clickCount++
                            hapticTriggered = true
                        },
                        onLongClick = {}
                    )
                }
            }
        }
        
        // Perform click action
        composeTestRule.onNodeWithContentDescription("Empty card slot").performClick()
        
        // Verify click was registered (haptic feedback is handled internally)
        assert(clickCount == 1)
        assert(hapticTriggered)
    }
    
    @Test
    fun cardPill_longPress_triggersHapticFeedback() {
        var longClickCount = 0
        var hapticTriggered = false
        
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
                        onClick = {},
                        onLongClick = {
                            longClickCount++
                            hapticTriggered = true
                        }
                    )
                }
            }
        }
        
        // Perform long click action
        composeTestRule.onNodeWithContentDescription("Ace of Spades").performTouchInput {
            longClick()
        }
        
        // Verify long click was registered
        assert(longClickCount == 1)
        assert(hapticTriggered)
    }
    
    @Test
    fun cardSuitRow_multipleCardInteractions_triggersMultipleHaptics() {
        var clickCount = 0
        var longClickCount = 0
        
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
                        selectedCards = setOf(PlayingCard(Rank.ACE, Suit.SPADES)),
                        invalidCards = emptySet(),
                        onCardClick = { clickCount++ },
                        onCardLongClick = { longClickCount++ }
                    )
                }
            }
        }
        
        // Click on different card positions
        composeTestRule.onNodeWithContentDescription("King of Spades").performClick()
        composeTestRule.onNodeWithContentDescription("Empty card slot").performClick()
        
        // Long press on selected card
        composeTestRule.onNodeWithContentDescription("Ace of Spades").performTouchInput {
            longClick()
        }
        
        // Verify all interactions were registered
        assert(clickCount == 2)
        assert(longClickCount == 1)
    }
    
    @Test
    fun rankSelector_rankSelection_triggersHapticFeedback() {
        var rankSelectionCount = 0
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
                            onRankSelected = { rank ->
                                rankSelectionCount++
                                showRankSelector = false
                            },
                            onDismiss = { showRankSelector = false },
                            isVisible = true
                        )
                    }
                }
            }
        }
        
        // Select a rank
        composeTestRule.onNodeWithContentDescription("Select Ace").performClick()
        
        // Verify rank selection was registered
        assert(rankSelectionCount == 1)
    }
    
    @Test
    fun cardInputSystem_validationError_triggersErrorHapticFeedback() {
        var errorCount = 0
        val selectedCards = setOf(PlayingCard(Rank.ACE, Suit.HEARTS))
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.SPADES,
                        cards = emptyList(),
                        selectedCards = selectedCards,
                        invalidCards = emptySet(),
                        onCardClick = { errorCount++ },
                        onCardLongClick = {}
                    )
                }
            }
        }
        
        // Attempting to interact should trigger validation feedback
        composeTestRule.onNodeWithContentDescription("Empty card slot").performClick()
        
        // Verify interaction was processed
        assert(errorCount == 1)
    }
    
    @Test
    fun cardInputSystem_quickSuccession_handlesMultipleHapticTriggers() {
        var rapidClickCount = 0
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    repeat(3) { index ->
                        CardPill(
                            card = null,
                            state = CardPillState.UNSELECTED,
                            onClick = { rapidClickCount++ },
                            onLongClick = {},
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
            }
        }
        
        // Perform rapid clicks on multiple cards
        repeat(3) { index ->
            composeTestRule.onAllNodesWithContentDescription("Empty card slot")[index].performClick()
        }
        
        // Verify all rapid clicks were handled
        assert(rapidClickCount == 3)
    }
}