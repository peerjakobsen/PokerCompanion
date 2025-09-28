package com.example.pokercompanion.ui.components

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pokercompanion.ui.theme.PokerCompanionTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EquityRingDisplayTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun equityRingDisplay_showsCorrectPercentage() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                EquityRingDisplay(equity = 0.75)
            }
        }

        composeTestRule.onNodeWithText("75%").assertIsDisplayed()
        composeTestRule.onNodeWithText("Equity").assertIsDisplayed()
    }

    @Test
    fun equityRingDisplay_showsZeroPercentage() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                EquityRingDisplay(equity = 0.0)
            }
        }

        composeTestRule.onNodeWithText("0%").assertIsDisplayed()
    }

    @Test
    fun equityRingDisplay_showsFullPercentage() {
        composeTestRule.setContent {
            PokerCompanionTheme {
                EquityRingDisplay(equity = 1.0)
            }
        }

        composeTestRule.onNodeWithText("100%").assertIsDisplayed()
    }
}
