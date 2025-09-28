package com.example.pokercompanion.ui.components

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pokercompanion.equity.EquityResult
import com.example.pokercompanion.ui.theme.PokerCompanionTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EquityResultsPanelTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun equityResultsPanel_displaysTwoPlayerEquities() {
        val result = EquityResult(
            playerEquities = listOf(0.7, 0.3),
            iterations = 10000,
            calculationTimeMs = 150
        )

        composeTestRule.setContent {
            PokerCompanionTheme {
                EquityResultsPanel(result = result)
            }
        }

        composeTestRule.onNodeWithText("Equity Results").assertIsDisplayed()
        composeTestRule.onNodeWithText("You").assertIsDisplayed()
        composeTestRule.onNodeWithText("Player 2").assertIsDisplayed()
        composeTestRule.onNodeWithText("70%").assertIsDisplayed()
        composeTestRule.onNodeWithText("30%").assertIsDisplayed()
    }

    @Test
    fun equityResultsPanel_showsCalculationDetails() {
        val result = EquityResult(
            playerEquities = listOf(0.6),
            iterations = 5000,
            calculationTimeMs = 75
        )

        composeTestRule.setContent {
            PokerCompanionTheme {
                EquityResultsPanel(result = result, showDetails = true)
            }
        }

        composeTestRule.onNodeWithText("5,000").assertIsDisplayed()
        composeTestRule.onNodeWithText("75ms").assertIsDisplayed()
    }

    @Test
    fun equityResultsPanel_hidesDetailsWhenRequested() {
        val result = EquityResult(
            playerEquities = listOf(0.6),
            iterations = 5000,
            calculationTimeMs = 75
        )

        composeTestRule.setContent {
            PokerCompanionTheme {
                EquityResultsPanel(result = result, showDetails = false)
            }
        }

        composeTestRule.onNodeWithText("5,000").assertDoesNotExist()
        composeTestRule.onNodeWithText("75ms").assertDoesNotExist()
    }
}
