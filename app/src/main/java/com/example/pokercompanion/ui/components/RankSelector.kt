package com.example.pokercompanion.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.service.rememberHapticFeedbackService
import com.example.pokercompanion.ui.theme.PokerCompanionTheme
import com.example.pokercompanion.ui.utils.minimumTouchTarget
import com.example.pokercompanion.ui.utils.modalAccessibility
import com.example.pokercompanion.ui.utils.rankButtonAccessibility

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RankSelector(
    availableRanks: List<Rank>,
    onRankSelected: (Rank) -> Unit,
    onDismiss: () -> Unit,
    isVisible: Boolean,
    stealthMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val hapticFeedbackService = rememberHapticFeedbackService()
    
    // Animation states
    val scaleAnimation by animateFloatAsState(
        targetValue = if (isVisible) 1.0f else 0.85f,
        animationSpec = spring(dampingRatio = 0.8f),
        label = "scale_animation"
    )
    
    val alphaAnimation by animateFloatAsState(
        targetValue = if (isVisible) 1.0f else 0.0f,
        animationSpec = spring(dampingRatio = 0.9f),
        label = "alpha_animation"
    )
    
    val elevationAnimation by animateDpAsState(
        targetValue = if (isVisible) 8.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.8f),
        label = "elevation_animation"
    )
    
    if (isVisible) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
                usePlatformDefaultWidth = false
            )
        ) {
            // Semi-transparent background with stealth mode support
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(alpha = if (stealthMode) 0.2f else 0.4f)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { 
                        hapticFeedbackService.modalDismiss()
                        onDismiss() 
                    },
                contentAlignment = Alignment.Center
            ) {
                // Modal card content
                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(24.dp)
                        .scale(scaleAnimation)
                        .alpha(alphaAnimation)
                        .zIndex(1f)
                        .modalAccessibility(
                            title = "Select Rank dialog",
                            dismissLabel = "Close rank selector"
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { /* Prevent click through */ },
                    elevation = CardDefaults.cardElevation(defaultElevation = elevationAnimation),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title
                        Text(
                            text = "Select Rank",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Rank grid using FlowRow for optimal layout
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Display ranks in poker order: A, K, Q, J, 10, 9, 8, 7, 6, 5, 4, 3, 2
                            val orderedRanks = remember {
                                listOf(
                                    Rank.ACE, Rank.KING, Rank.QUEEN, Rank.JACK, Rank.TEN,
                                    Rank.NINE, Rank.EIGHT, Rank.SEVEN, Rank.SIX, Rank.FIVE,
                                    Rank.FOUR, Rank.THREE, Rank.TWO
                                )
                            }
                            
                            orderedRanks.forEach { rank ->
                                val isAvailable = availableRanks.contains(rank)
                                
                                // Use stable key for better recomposition performance
                                key(rank) {
                                    RankButton(
                                        rank = rank,
                                        isEnabled = isAvailable,
                                        onClick = {
                                            if (isAvailable) {
                                                hapticFeedbackService.rankSelection()
                                                onRankSelected(rank)
                                            } else {
                                                hapticFeedbackService.validationError()
                                            }
                                        }
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Help text
                        Text(
                            text = if (availableRanks.isEmpty()) {
                                "All ranks selected"
                            } else {
                                "Tap to select • ${availableRanks.size} available"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RankButton(
    rank: Rank,
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (isEnabled) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    val contentColor = if (isEnabled) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    val borderColor = if (isEnabled) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }
    
    val alpha = if (isEnabled) 1.0f else 0.4f
    
    Surface(
        modifier = modifier
            .size(52.dp)
            .minimumTouchTarget()
            .clip(RoundedCornerShape(12.dp))
            .alpha(alpha)
            .border(
                width = if (isEnabled) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = isEnabled) { onClick() }
            .rankButtonAccessibility(
                rank = rank,
                isEnabled = isEnabled
            ),
        color = containerColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = rank.symbol,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = contentColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RankSelectorPreview() {
    PokerCompanionTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            RankSelector(
                availableRanks = listOf(
                    Rank.ACE, Rank.KING, Rank.QUEEN, Rank.JACK, Rank.TEN,
                    Rank.NINE, Rank.EIGHT, Rank.SEVEN
                ),
                onRankSelected = {},
                onDismiss = {},
                isVisible = true
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RankSelectorEmptyPreview() {
    PokerCompanionTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            RankSelector(
                availableRanks = emptyList(),
                onRankSelected = {},
                onDismiss = {},
                isVisible = true
            )
        }
    }
}