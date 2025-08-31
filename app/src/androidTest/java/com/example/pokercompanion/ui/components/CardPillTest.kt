package com.example.pokercompanion.ui.components

import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performLongClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
import com.example.pokercompanion.ui.theme.PokerCompanionTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CardPillTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var testCard: PlayingCard
    private var clickCount = 0
    private var longClickCount = 0

    @Before
    fun setUp() {
        testCard = PlayingCard(Rank.ACE, Suit.SPADES)
        clickCount = 0
        longClickCount = 0
    }

    @Test
    fun cardPill_displaysCardCorrectly() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = testCard,
                    state = CardPillState.UNSELECTED
                )
            }
        }

        composeTestRule.onNodeWithText("A♠")
            .assertIsDisplayed()
    }

    @Test
    fun cardPill_displaysEmptySlotCorrectly() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = null,
                    state = CardPillState.UNSELECTED
                )
            }
        }

        composeTestRule.onNodeWithText("?")
            .assertIsDisplayed()
    }

    @Test
    fun cardPill_hasClickAction() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = testCard,
                    state = CardPillState.UNSELECTED
                )
            }
        }

        composeTestRule.onNodeWithText("A♠")
            .assertHasClickAction()
    }

    @Test
    fun cardPill_handlesClickEvents() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = testCard,
                    state = CardPillState.UNSELECTED,
                    onClick = { clickCount++ }
                )
            }
        }

        composeTestRule.onNodeWithText("A♠")
            .performClick()

        assert(clickCount == 1)
    }

    @Test
    fun cardPill_handlesLongClickEvents() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = testCard,
                    state = CardPillState.UNSELECTED,
                    onLongClick = { longClickCount++ }
                )
            }
        }

        composeTestRule.onNodeWithText("A♠")
            .performLongClick()

        assert(longClickCount == 1)
    }

    @Test
    fun cardPill_hasCorrectContentDescription() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = testCard,
                    state = CardPillState.UNSELECTED
                )
            }
        }

        composeTestRule.onNodeWithText("A♠")
            .assertContentDescriptionEquals("Ace of Spades")
    }

    @Test
    fun cardPill_emptySlotHasCorrectContentDescription() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = null,
                    state = CardPillState.UNSELECTED
                )
            }
        }

        composeTestRule.onNodeWithText("?")
            .assertContentDescriptionEquals("Empty card slot")
    }

    @Test
    fun cardPill_displaysAllStatesCorrectly() {
        // Test unselected state
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = testCard,
                    state = CardPillState.UNSELECTED
                )
            }
        }
        composeTestRule.onNodeWithText("A♠").assertIsDisplayed()

        // Test selected state
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = testCard,
                    state = CardPillState.SELECTED
                )
            }
        }
        composeTestRule.onNodeWithText("A♠").assertIsDisplayed()

        // Test invalid state
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = testCard,
                    state = CardPillState.INVALID
                )
            }
        }
        composeTestRule.onNodeWithText("A♠").assertIsDisplayed()
    }

    @Test
    fun cardPill_displaysRedCardsCorrectly() {
        val redCard = PlayingCard(Rank.KING, Suit.HEARTS)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = redCard,
                    state = CardPillState.UNSELECTED
                )
            }
        }

        composeTestRule.onNodeWithText("K♥")
            .assertIsDisplayed()
            .assertContentDescriptionEquals("King of Hearts")
    }

    @Test
    fun cardPill_displaysBlackCardsCorrectly() {
        val blackCard = PlayingCard(Rank.QUEEN, Suit.CLUBS)
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = blackCard,
                    state = CardPillState.UNSELECTED
                )
            }
        }

        composeTestRule.onNodeWithText("Q♣")
            .assertIsDisplayed()
            .assertContentDescriptionEquals("Queen of Clubs")
    }

    @Test
    fun cardPill_handlesMultipleClicksCorrectly() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                CardPill(
                    card = testCard,
                    state = CardPillState.UNSELECTED,
                    onClick = { clickCount++ },
                    onLongClick = { longClickCount++ }
                )
            }
        }

        val cardNode = composeTestRule.onNodeWithText("A♠")
        
        // Perform multiple clicks
        cardNode.performClick()
        cardNode.performClick()
        cardNode.performClick()
        
        assert(clickCount == 3)
        assert(longClickCount == 0)
        
        // Perform long click
        cardNode.performLongClick()
        
        assert(clickCount == 3)
        assert(longClickCount == 1)
    }
}