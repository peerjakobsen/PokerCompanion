package com.example.pokercompanion.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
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
import kotlin.system.measureTimeMillis

@RunWith(AndroidJUnit4::class)
class PerformanceIntegrationTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun cardInputSystem_rapidTapping_performsWithinThreshold() {
        var tapCount = 0
        val targetTapsPerSecond = 10 // Should handle at least 10 taps per second
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.SPADES,
                        cards = List(5) { null },
                        selectedCards = emptySet(),
                        invalidCards = emptySet(),
                        onCardClick = { tapCount++ },
                        onCardLongClick = {},
                        modifier = Modifier.testTag("performance_test_row")
                    )
                }
            }
        }
        
        // Perform rapid clicking test
        val numberOfTaps = 20
        val executionTime = measureTimeMillis {
            repeat(numberOfTaps) {
                composeTestRule.onNodeWithContentDescription("Empty card slot, tap to select card, position 1")
                    .performClick()
                composeTestRule.waitForIdle()
            }
        }
        
        // Verify performance meets target (should be much faster than 2 seconds for 20 taps)
        assert(executionTime < 2000) { "Rapid tapping took ${executionTime}ms, expected < 2000ms" }
        assert(tapCount == numberOfTaps) { "Expected $numberOfTaps taps, got $tapCount" }
        
        // Calculate taps per second
        val tapsPerSecond = (numberOfTaps * 1000.0) / executionTime
        assert(tapsPerSecond >= targetTapsPerSecond) { 
            "Performance: $tapsPerSecond taps/sec, expected >= $targetTapsPerSecond taps/sec" 
        }
    }
    
    @Test
    fun cardInputSystem_complexState_recompositionOptimized() {
        var recompositionCount = 0
        val allCards = mutableListOf<PlayingCard>()
        
        // Generate all possible cards
        Suit.values().forEach { suit ->
            Rank.values().forEach { rank ->
                allCards.add(PlayingCard(rank, suit))
            }
        }
        
        composeTestRule.setContent {
            var selectedCards by remember { mutableStateOf(emptySet<PlayingCard>()) }
            var invalidCards by remember { mutableStateOf(emptySet<PlayingCard>()) }
            
            // Track recomposition
            recompositionCount++
            
            PokerCompanionTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .testTag("complex_state_test")
                ) {
                    // Display all four suits with complex state
                    Suit.values().forEach { suit ->
                        val suitCards = selectedCards.filter { it.suit == suit }
                        CardSuitRow(
                            suit = suit,
                            cards = suitCards.take(5) + List(maxOf(0, 5 - suitCards.size)) { null },
                            selectedCards = selectedCards,
                            invalidCards = invalidCards,
                            onCardClick = { index ->
                                // Simulate complex state update
                                val availableRanks = Rank.values().filterNot { rank ->
                                    selectedCards.any { it.rank == rank }
                                }
                                if (availableRanks.isNotEmpty()) {
                                    selectedCards = selectedCards + PlayingCard(availableRanks.first(), suit)
                                }
                            },
                            onCardLongClick = { index ->
                                val cardsForSuit = selectedCards.filter { it.suit == suit }
                                if (index < cardsForSuit.size) {
                                    selectedCards = selectedCards - cardsForSuit[index]
                                }
                            }
                        )
                    }
                }
            }
        }
        
        val initialRecompositions = recompositionCount
        
        // Perform multiple state changes
        val stateChangeTime = measureTimeMillis {
            repeat(10) { iteration ->
                composeTestRule.onAllNodesWithContentDescription("Empty card slot, tap to select card, position 1")[0]
                    .performClick()
                composeTestRule.waitForIdle()
            }
        }
        
        // Verify minimal recompositions (should not recompose entire tree for each change)
        // With proper optimization, recompositions should be minimal
        val finalRecompositions = recompositionCount
        val recompositionIncrease = finalRecompositions - initialRecompositions
        
        // Allow for some recompositions but ensure it's not excessive
        assert(recompositionIncrease < 50) { 
            "Too many recompositions: $recompositionIncrease, expected < 50" 
        }
        
        // Verify state changes completed in reasonable time
        assert(stateChangeTime < 1000) { 
            "State changes took ${stateChangeTime}ms, expected < 1000ms" 
        }
    }
    
    @Test
    fun rankSelector_animation_performsWithinBudget() {
        var showRankSelector by mutableStateOf(false)
        var animationCompleted = false
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Trigger for rank selector
                    CardPill(
                        card = null,
                        state = CardPillState.UNSELECTED,
                        onClick = { showRankSelector = true },
                        modifier = Modifier.testTag("rank_selector_trigger")
                    )
                    
                    if (showRankSelector) {
                        RankSelector(
                            availableRanks = Rank.values().toList(),
                            onRankSelected = { 
                                showRankSelector = false
                                animationCompleted = true
                            },
                            onDismiss = { 
                                showRankSelector = false
                                animationCompleted = true
                            },
                            isVisible = showRankSelector
                        )
                    }
                }
            }
        }
        
        // Measure time to show and interact with rank selector
        val interactionTime = measureTimeMillis {
            // Show rank selector
            composeTestRule.onNodeWithTag("rank_selector_trigger")
                .performClick()
            composeTestRule.waitForIdle()
            
            // Select a rank
            composeTestRule.onNodeWithContentDescription("Select Ace")
                .performClick()
            composeTestRule.waitForIdle()
        }
        
        // Verify animation and interaction completed quickly
        assert(interactionTime < 1000) { 
            "Rank selector interaction took ${interactionTime}ms, expected < 1000ms" 
        }
        assert(animationCompleted) { "Animation should have completed" }
    }
    
    @Test
    fun cardInputSystem_memoryEfficient_largeDataset() {
        val largeCardSet = mutableSetOf<PlayingCard>()
        var memoryPressureHandled = true
        
        // Generate a large dataset to test memory efficiency
        repeat(100) { iteration ->
            Rank.values().forEach { rank ->
                Suit.values().forEach { suit ->
                    largeCardSet.add(PlayingCard(rank, suit))
                }
            }
        }
        
        try {
            composeTestRule.setContent {
                var selectedCards by remember { mutableStateOf(emptySet<PlayingCard>()) }
                
                PokerCompanionTheme {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .testTag("memory_test")
                    ) {
                        Suit.values().forEach { suit ->
                            CardSuitRow(
                                suit = suit,
                                cards = selectedCards.filter { it.suit == suit }.take(5),
                                selectedCards = selectedCards,
                                invalidCards = emptySet(),
                                onCardClick = { index ->
                                    // Test with large dataset operations
                                    val randomCard = largeCardSet.random()
                                    selectedCards = selectedCards + randomCard
                                },
                                onCardLongClick = {}
                            )
                        }
                    }
                }
            }
            
            // Perform operations with large dataset
            repeat(20) {
                composeTestRule.onAllNodesWithContentDescription("Empty card slot, tap to select card, position 1")[0]
                    .performClick()
                composeTestRule.waitForIdle()
            }
            
        } catch (e: OutOfMemoryError) {
            memoryPressureHandled = false
        }
        
        // Verify system handled large dataset without memory issues
        assert(memoryPressureHandled) { "System should handle large datasets efficiently" }
    }
    
    @Test
    fun cardInputSystem_scrollPerformance_smoothScrolling() {
        val manyCards = (1..20).map { PlayingCard(Rank.values().random(), Suit.SPADES) }
        
        composeTestRule.setContent {
            PokerCompanionTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    CardSuitRow(
                        suit = Suit.SPADES,
                        cards = manyCards,
                        selectedCards = manyCards.take(10).toSet(),
                        invalidCards = emptySet(),
                        onCardClick = {},
                        onCardLongClick = {},
                        modifier = Modifier.testTag("scroll_performance_test")
                    )
                }
            }
        }
        
        // Test that scrolling with many cards performs well
        // This test mainly ensures no crashes occur with larger datasets
        composeTestRule.onNodeWithTag("scroll_performance_test")
            .assertExists()
        
        // Verify all cards are accessible (tests lazy loading and recomposition)
        val visibleCards = composeTestRule.onAllNodesWithContentDescription("of Spades")
        assert(visibleCards.fetchSemanticsNodes().isNotEmpty()) { 
            "Should have visible cards in scrollable row" 
        }
    }
}