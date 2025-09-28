package com.example.pokercompanion.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pokercompanion.ui.components.*
import com.example.pokercompanion.viewmodel.EnhancedCardInputViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquityScreen(
    modifier: Modifier = Modifier,
    viewModel: EnhancedCardInputViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val equityState by viewModel.equityState.collectAsStateWithLifecycle()
    val configuration by viewModel.equityConfiguration.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            text = "Poker Equity Calculator",
            style = MaterialTheme.typography.headlineMedium
        )

        // Card Input Section (placeholder - would integrate with existing card input)
        Card {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Your Cards",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (uiState.holeCards.isEmpty()) {
                        "Select your hole cards"
                    } else {
                        "Cards: ${uiState.holeCards.joinToString(", ") { it.displayText }}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                if (uiState.communityCards.isNotEmpty()) {
                    Text(
                        text = "Community: ${uiState.communityCards.joinToString(", ") { it.displayText }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Main Equity Display
        if (equityState.hasResult && equityState.result != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Large equity ring for user
                EquityRingDisplay(
                    equity = equityState.result!!.playerEquities.firstOrNull() ?: 0.0,
                    size = 160,
                    strokeWidth = 16f
                )

                // Results panel
                EquityResultsPanel(
                    result = equityState.result!!,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Status indicator
        CalculationStatusIndicator(
            state = equityState,
            onRetry = { viewModel.triggerManualCalculation() }
        )

        // Configuration section
        ConfigurationPanel(
            configuration = configuration,
            onConfigurationChange = { viewModel.updateEquityConfiguration(it) }
        )

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.triggerManualCalculation() },
                enabled = uiState.holeCards.size == 2,
                modifier = Modifier.weight(1f)
            ) {
                Text("Calculate")
            }
            
            OutlinedButton(
                onClick = { viewModel.resetAll() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Reset")
            }
        }
    }
}
