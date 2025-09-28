package com.example.pokercompanion.ui.components

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pokercompanion.equity.EquityResult
import com.example.pokercompanion.equity.EquityState
import com.example.pokercompanion.ui.theme.PokerCompanionTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalculationStatusIndicatorTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun calculationStatusIndicator_showsLoadingState() {
        val state = EquityState(isCalculating = true)

        composeTestRule.setContent {
            PokerCompanionTheme {
                CalculationStatusIndicator(
                    state = state,
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Calculating equity...").assertIsDisplayed()
    }

    @Test
    fun calculationStatusIndicator_showsErrorState() {
        val state = EquityState(
            isCalculating = false,
            error = "Test error message"
        )

        composeTestRule.setContent {
            PokerCompanionTheme {
                CalculationStatusIndicator(
                    state = state,
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Calculation Error").assertIsDisplayed()
        composeTestRule.onNodeWithText("Test error message").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").assertIsDisplayed()
    }

    @Test
    fun calculationStatusIndicator_showsSuccessState() {
        val result = EquityResult(listOf(0.7), 1000, 150)
        val state = EquityState(
            isCalculating = false,
            result = result,
            lastCalculationTimeMs = 150,
            iterations = 1000
        )

        composeTestRule.setContent {
            PokerCompanionTheme {
                CalculationStatusIndicator(
                    state = state,
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Calculated in 150ms").assertIsDisplayed()
        composeTestRule.onNodeWithText("1,000 iterations").assertIsDisplayed()
    }

    @Test
    fun calculationStatusIndicator_retryButtonWorks() {
        val state = EquityState(error = "Test error")
        var retryClicked = false

        composeTestRule.setContent {
            PokerCompanionTheme {
                CalculationStatusIndicator(
                    state = state,
                    onRetry = { retryClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Retry").performClick()
        assert(retryClicked)
    }
}
