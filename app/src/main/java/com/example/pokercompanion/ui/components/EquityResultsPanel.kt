package com.example.pokercompanion.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pokercompanion.equity.EquityResult

@Composable
fun EquityResultsPanel(
    result: EquityResult,
    modifier: Modifier = Modifier,
    showDetails: Boolean = true
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Equity Results",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 200.dp)
            ) {
                itemsIndexed(result.playerEquities) { index, equity ->
                    PlayerEquityRow(
                        playerIndex = index,
                        equity = equity,
                        isHighlighted = index == 0 // Highlight first player (user)
                    )
                }
            }

            if (showDetails) {
                HorizontalDivider()
                CalculationDetails(result = result)
            }
        }
    }
}

@Composable
private fun PlayerEquityRow(
    playerIndex: Int,
    equity: Double,
    isHighlighted: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (playerIndex == 0) "You" else "Player ${playerIndex + 1}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
            color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${(equity * 100).toInt()}%",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )

            EquityRingDisplay(
                equity = equity,
                size = 32,
                strokeWidth = 4f,
                animationDuration = 500
            )
        }
    }
}

@Composable
private fun CalculationDetails(result: EquityResult) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        DetailRow(label = "Iterations", value = "${result.iterations}")
        DetailRow(label = "Calculation Time", value = "${result.calculationTimeMs}ms")
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
