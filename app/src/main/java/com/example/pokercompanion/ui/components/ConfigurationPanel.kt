package com.example.pokercompanion.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pokercompanion.equity.EquityConfiguration

@Composable
fun ConfigurationPanel(
    configuration: EquityConfiguration,
    onConfigurationChange: (EquityConfiguration) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleMedium
            )

            // Calculation method toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Calculation Method",
                        style = MaterialTheme.typography.bodyMedium
                    )
                        Text(
                            text = if (configuration.useMonteCarloCalculation) "Monte Carlo (Precise)" else "Simple (Fast)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = configuration.useMonteCarloCalculation,
                        onCheckedChange = { useMonteCarlo ->
                            onConfigurationChange(
                                configuration.copy(useMonteCarloCalculation = useMonteCarlo)
                            )
                        }
                    )
                }

                // Auto-calculate toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Auto-calculate",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = configuration.autoCalculate,
                        onCheckedChange = { autoCalculate ->
                            onConfigurationChange(
                                configuration.copy(autoCalculate = autoCalculate)
                            )
                        }
                    )
                }

                // Iterations slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Iterations",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${configuration.iterations}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Slider(
                        value = configuration.iterations.toFloat(),
                        onValueChange = { iterations ->
                            onConfigurationChange(
                                configuration.copy(iterations = iterations.toInt())
                            )
                        },
                        valueRange = 100f..10000f,
                        steps = 98, // 100-step increments
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Auto-Calculate Delay slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Auto-Calculate Delay",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${configuration.debounceDelayMs}ms",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Slider(
                        value = configuration.debounceDelayMs.toFloat(),
                        onValueChange = { delay ->
                            onConfigurationChange(
                                configuration.copy(debounceDelayMs = delay.toLong())
                            )
                        },
                        valueRange = 100f..1000f,
                        steps = 17, // 50ms steps
                        modifier = Modifier.fillMaxWidth()
                    )
                }
        }
    }
}
