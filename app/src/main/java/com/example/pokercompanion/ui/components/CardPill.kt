package com.example.pokercompanion.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
import com.example.pokercompanion.service.rememberHapticFeedbackService
import com.example.pokercompanion.ui.theme.BlackCardDark
import com.example.pokercompanion.ui.theme.BlackCardLight
import com.example.pokercompanion.ui.theme.PokerCompanionTheme
import com.example.pokercompanion.ui.theme.RedCardDark
import com.example.pokercompanion.ui.theme.RedCardLight
import com.example.pokercompanion.ui.utils.cardTouchTarget
import com.example.pokercompanion.ui.utils.cardPillAccessibility

enum class CardPillState {
    UNSELECTED,
    SELECTED,
    INVALID
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CardPill(
    card: PlayingCard?,
    state: CardPillState = CardPillState.UNSELECTED,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    stealthMode: Boolean = false,
    position: Int? = null,
    modifier: Modifier = Modifier
) {
    val hapticFeedbackService = rememberHapticFeedbackService()
    val isSystemInDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
    
    val containerColor = when (state) {
        CardPillState.UNSELECTED -> if (stealthMode) {
            if (isSystemInDarkTheme) androidx.compose.ui.graphics.Color(0xFF1E1E1E)
            else androidx.compose.ui.graphics.Color(0xFFF5F5F5)
        } else {
            MaterialTheme.colorScheme.surface
        }
        CardPillState.SELECTED -> MaterialTheme.colorScheme.primaryContainer
        CardPillState.INVALID -> MaterialTheme.colorScheme.errorContainer
    }
    
    val contentColor = when (state) {
        CardPillState.UNSELECTED -> if (stealthMode) {
            if (isSystemInDarkTheme) androidx.compose.ui.graphics.Color(0xFF9E9E9E)
            else androidx.compose.ui.graphics.Color(0xFF757575)
        } else if (card?.isRed == true) {
            if (isSystemInDarkTheme) RedCardDark else RedCardLight
        } else {
            if (isSystemInDarkTheme) BlackCardDark else BlackCardLight
        }
        CardPillState.SELECTED -> MaterialTheme.colorScheme.onPrimaryContainer
        CardPillState.INVALID -> MaterialTheme.colorScheme.onErrorContainer
    }
    
    val borderColor = when (state) {
        CardPillState.UNSELECTED -> MaterialTheme.colorScheme.outline
        CardPillState.SELECTED -> MaterialTheme.colorScheme.primary
        CardPillState.INVALID -> MaterialTheme.colorScheme.error
    }
    
    val alpha = if (state == CardPillState.INVALID) 0.7f else 1.0f
    
    val displayText = card?.displayText ?: "?"
    val accessibilityDescription = card?.contentDescription ?: "Empty card slot"
    
    Box(
        modifier = modifier
            .cardTouchTarget()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .alpha(alpha)
            .combinedClickable(
                onClick = {
                    // Provide appropriate haptic feedback based on card state
                    when (state) {
                        CardPillState.INVALID -> hapticFeedbackService.validationError()
                        else -> hapticFeedbackService.cardSelection()
                    }
                    onClick()
                },
                onLongClick = {
                    // Strong haptic feedback for card modification/removal
                    hapticFeedbackService.cardModification()
                    onLongClick()
                }
            )
            .cardPillAccessibility(
                card = card,
                state = state,
                position = position
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = displayText,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            color = contentColor
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CardPillPreview() {
    PokerCompanionTheme {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            CardPill(
                card = PlayingCard(Rank.ACE, Suit.SPADES),
                state = CardPillState.UNSELECTED
            )
            CardPill(
                card = PlayingCard(Rank.KING, Suit.HEARTS),
                state = CardPillState.SELECTED
            )
            CardPill(
                card = PlayingCard(Rank.QUEEN, Suit.DIAMONDS),
                state = CardPillState.INVALID
            )
            CardPill(
                card = null,
                state = CardPillState.UNSELECTED
            )
        }
    }
}