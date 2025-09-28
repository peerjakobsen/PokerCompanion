package com.example.pokercompanion.ui.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pokercompanion.equity.CardConverter
import com.example.pokercompanion.model.PlayingCard
import kotlinx.coroutines.delay
import com.example.pokercompanion.viewmodel.EnhancedCardInputViewModel
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
import com.example.pokercompanion.ui.components.CardSuitRow
import com.example.pokercompanion.ui.components.ConfigurationPanel
import com.example.pokercompanion.ui.components.RankSelector
import com.example.pokercompanion.ui.theme.PokerCompanionTheme

@Composable
fun CardInputDemoScreen(
    equityViewModel: EnhancedCardInputViewModel = hiltViewModel()
) {
    var selectedCards by remember { mutableStateOf(emptySet<PlayingCard>()) }
    var showRankSelector by remember { mutableStateOf(false) }
    var currentSuit: Suit? by remember { mutableStateOf(null) }
    var opponentCount by remember { mutableStateOf(1) }
    var showSettings by remember { mutableStateOf(false) }
    
    var isManuallyCalculating by remember { mutableStateOf(false) }
    
    val equityState by equityViewModel.equityState.collectAsStateWithLifecycle()
    val equityConfiguration by equityViewModel.equityConfiguration.collectAsStateWithLifecycle()
    
    // Reset manual calculating state when calculation completes
    LaunchedEffect(equityState.isCalculating) {
        // Only reset when calculation actually finishes (isCalculating goes from true to false)
        if (!equityState.isCalculating && isManuallyCalculating) {
            isManuallyCalculating = false
        }
    }
    
    // Timeout to force reset spinner after 10 seconds
    LaunchedEffect(isManuallyCalculating) {
        if (isManuallyCalculating) {
            delay(10000) // 10 seconds timeout
            isManuallyCalculating = false
        }
    }
    
    // Calculate equity when cards or opponent count changes
    LaunchedEffect(selectedCards, opponentCount, equityConfiguration.useMonteCarloCalculation) {
        val cardsList = selectedCards.toList()
        val holeCardCount = minOf(cardsList.size, 2)
        val communityCardCount = maxOf(0, cardsList.size - 2)
        
        // Only calculate in these scenarios:
        // 1. Have exactly 2 hole cards (pre-flop)
        // 2. Have 2 hole cards + 3+ community cards (flop/turn/river)
        val shouldCalculate = when {
            holeCardCount == 2 && communityCardCount == 0 -> true  // Pre-flop
            holeCardCount == 2 && communityCardCount >= 3 -> true  // Flop or later
            else -> false  // Skip calculations for 3rd and 4th cards
        }
        
        if (shouldCalculate && equityConfiguration.useMonteCarloCalculation) {
            val holeCards = CardConverter.toEquityCards(cardsList.take(2))
            val communityCards = CardConverter.toEquityCards(cardsList.drop(2))
            
            // Clear previous result to prevent immediate reset
            equityViewModel.clearEquityResult()
            
            // Set manual calculating state immediately for UI
            isManuallyCalculating = true
            
            // Use the repository method that takes opponent count
            val playerHands = listOf(holeCards) + List(opponentCount) { emptyList() }
            equityViewModel.calculateEquity(playerHands, communityCards)
        } else {
            // Reset manual calculating state for simple mode
            isManuallyCalculating = false
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🃏 Poker Companion",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Card Input System Demo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        // Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { selectedCards = emptySet() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Clear All")
            }
            
            Button(
                onClick = { showSettings = !showSettings },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (showSettings) "Hide Settings" else "Show Settings")
            }
        }
        
        // Configuration Panel (collapsible) - appears right below the button
        if (showSettings) {
            ConfigurationPanel(
                configuration = equityConfiguration,
                onConfigurationChange = { newConfig ->
                    equityViewModel.updateEquityConfiguration(newConfig)
                }
            )
        }
        
        // Status - Hand Cards and Equity Display
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Hand Cards (smaller)
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedCards.size < 2) 
                        MaterialTheme.colorScheme.primaryContainer 
                    else 
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Hand Cards: ${minOf(selectedCards.size, 2)}/2",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (selectedCards.size < 2) 
                            MaterialTheme.colorScheme.onPrimaryContainer 
                        else 
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (selectedCards.isNotEmpty()) {
                        Text(
                            text = selectedCards.take(2).joinToString(", ") { it.displayText },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selectedCards.size < 2) 
                                MaterialTheme.colorScheme.onPrimaryContainer 
                            else 
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // Equity Display
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedCards.size >= 2) 
                        MaterialTheme.colorScheme.primaryContainer 
                    else 
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (selectedCards.size >= 2) {
                        Text(
                            text = "Your Equity",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        if (equityConfiguration.useMonteCarloCalculation) {
                            // Monte Carlo mode - show spinner during calculation, then result
                            if (isManuallyCalculating || equityState.isCalculating) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(40.dp),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        strokeWidth = 4.dp
                                    )
                                }
                            } else {
                                Text(
                                    text = equityState.result?.playerEquities?.firstOrNull()?.let { equity ->
                                        "${(equity * 100).coerceAtLeast(0.0).toInt()}%"
                                    } ?: "-%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            // Simple estimation mode - instant calculation
                            val cardsList = selectedCards.toList()
                            val card1 = cardsList[0]
                            val card2 = cardsList[1]
                            val isPair = card1.rank == card2.rank
                            val isAce = card1.rank.name == "ACE" || card2.rank.name == "ACE"
                            val isKing = card1.rank.name == "KING" || card2.rank.name == "KING"
                            
                            val estimatedEquity = when {
                                isPair && (isAce || isKing) -> 0.85 - (opponentCount * 0.05) // AA, KK
                                isPair -> 0.70 - (opponentCount * 0.08) // Other pairs
                                isAce && isKing -> 0.65 - (opponentCount * 0.06) // AK
                                isAce || isKing -> 0.55 - (opponentCount * 0.07) // Ace or King high
                                else -> 0.35 - (opponentCount * 0.04) // Other hands
                            }.coerceIn(0.05, 0.95)
                            
                            Text(
                                text = "${(estimatedEquity * 100).toInt()}%",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (equityConfiguration.useMonteCarloCalculation) "vs $opponentCount opponent${if (opponentCount > 1) "s" else ""} (Monte Carlo)" else "vs $opponentCount opponent${if (opponentCount > 1) "s" else ""} (Simple)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    } else {
                        Text(
                            text = "Select 2 cards",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        
        // Opponent Selector
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Opponents: $opponentCount",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { if (opponentCount > 1) opponentCount-- },
                        enabled = opponentCount > 1
                    ) {
                        Text("-")
                    }
                    
                    Text(
                        text = "$opponentCount",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    
                    Button(
                        onClick = { if (opponentCount < 8) opponentCount++ },
                        enabled = opponentCount < 8
                    ) {
                        Text("+")
                    }
                }
            }
        }
        
        // Status - Table Cards
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (selectedCards.size >= 2) 
                    MaterialTheme.colorScheme.primaryContainer 
                else 
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                val tableCards = selectedCards.drop(2)
                Text(
                    text = "Table Cards: ${tableCards.size}/5",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selectedCards.size >= 2) 
                        MaterialTheme.colorScheme.onPrimaryContainer 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (tableCards.isNotEmpty()) {
                    Text(
                        text = tableCards.joinToString(", ") { it.displayText },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selectedCards.size >= 2) 
                            MaterialTheme.colorScheme.onPrimaryContainer 
                        else 
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        // Card Input Interface
        Text(
            text = "Select Cards",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        
        // Display all four suits
        Suit.values().forEach { suit ->
            val suitCards = selectedCards.filter { it.suit == suit }
            // In standard poker, there are no invalid cards since each card is unique
            val invalidCards = emptySet<PlayingCard>()
            
            CardSuitRow(
                suit = suit,
                cards = suitCards.take(5) + List(maxOf(0, 5 - suitCards.size)) { null },
                selectedCards = selectedCards,
                invalidCards = invalidCards,
                onCardClick = { index ->
                    if (index < suitCards.size) {
                        // Click on selected card - remove it
                        selectedCards = selectedCards - suitCards[index]
                    } else {
                        // Click on empty slot - show rank selector
                        currentSuit = suit
                        showRankSelector = true
                    }
                },
                onCardLongClick = { index ->
                    if (index < suitCards.size) {
                        // Long press on selected card - edit it (show rank selector)
                        currentSuit = suit
                        showRankSelector = true
                        // Remove the old card first so user can select new one
                        selectedCards = selectedCards - suitCards[index]
                    }
                }
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
    
    // Rank selector overlay
    if (showRankSelector && currentSuit != null) {
        val usedCardsInCurrentSuit = selectedCards.filter { it.suit == currentSuit }
        val usedRanksInCurrentSuit = usedCardsInCurrentSuit.map { it.rank }.toSet()
        val availableRanks = Rank.values().filterNot { usedRanksInCurrentSuit.contains(it) }
        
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

@Preview(showBackground = true)
@Composable
private fun CardInputDemoScreenPreview() {
    PokerCompanionTheme {
        CardInputDemoScreen()
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CardInputDemoScreenDarkPreview() {
    PokerCompanionTheme {
        CardInputDemoScreen()
    }
}