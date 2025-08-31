package com.example.pokercompanion.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
import com.example.pokercompanion.ui.components.CardPillState

/**
 * Accessibility utilities for the poker card input system.
 * Provides comprehensive screen reader support and semantic information.
 */
object AccessibilityUtils {
    
    /**
     * Generates a detailed accessibility description for a card pill component.
     */
    fun getCardPillDescription(
        card: PlayingCard?,
        state: CardPillState,
        position: Int? = null
    ): String {
        val baseDescription = when {
            card != null -> card.contentDescription
            else -> "Empty card slot"
        }
        
        val stateDescription = when (state) {
            CardPillState.SELECTED -> "selected"
            CardPillState.INVALID -> "invalid - already selected"
            CardPillState.UNSELECTED -> if (card != null) "available" else "tap to select card"
        }
        
        val positionDescription = position?.let { "position ${it + 1}" } ?: ""
        
        return listOf(baseDescription, stateDescription, positionDescription)
            .filter { it.isNotEmpty() }
            .joinToString(", ")
    }
    
    /**
     * Generates accessibility description for rank selection buttons.
     */
    fun getRankButtonDescription(rank: Rank, isEnabled: Boolean): String {
        return if (isEnabled) {
            "Select ${rank.displayName}"
        } else {
            "${rank.displayName} unavailable, already selected"
        }
    }
    
    /**
     * Generates accessibility description for card suit rows.
     */
    fun getSuitRowDescription(suit: Suit, cardCount: Int, selectedCount: Int): String {
        val suitName = suit.displayName
        return when {
            cardCount == 0 && selectedCount == 0 -> 
                "$suitName row, empty, tap any slot to add card"
            selectedCount > 0 -> 
                "$suitName row, $selectedCount of $cardCount cards selected"
            else -> 
                "$suitName row, $cardCount cards available"
        }
    }
    
    /**
     * Generates accessibility action descriptions for card interactions.
     */
    fun getCardActionDescription(state: CardPillState): Pair<String?, String?> {
        return when (state) {
            CardPillState.UNSELECTED -> "Tap to open rank selector" to "Long press for options"
            CardPillState.SELECTED -> "Tap to modify card" to "Long press to remove card"
            CardPillState.INVALID -> "Cannot select, card already used" to null
        }
    }
    
    /**
     * Describes the current validation state for accessibility.
     */
    fun getValidationStateDescription(invalidCards: Set<PlayingCard>): String? {
        return when {
            invalidCards.isEmpty() -> null
            invalidCards.size == 1 -> 
                "Validation error: ${invalidCards.first().contentDescription} already selected"
            else -> 
                "Validation error: ${invalidCards.size} cards already selected"
        }
    }
}

/**
 * Modifier extension for enhanced card pill accessibility.
 */
fun Modifier.cardPillAccessibility(
    card: PlayingCard?,
    state: CardPillState,
    position: Int? = null,
    onClickLabel: String? = null,
    onLongClickLabel: String? = null
): Modifier = semantics(mergeDescendants = true) {
    // Main content description
    contentDescription = AccessibilityUtils.getCardPillDescription(card, state, position)
    
    // Role identification
    role = Role.Button
    
    // State description
    val stateDesc = when (state) {
        CardPillState.SELECTED -> "Selected"
        CardPillState.INVALID -> "Invalid selection"
        CardPillState.UNSELECTED -> if (card != null) "Available" else "Empty"
    }
    stateDescription = stateDesc
    
    // Disable when invalid
    if (state == CardPillState.INVALID) {
        disabled()
    }
    
    // Action labels
    val (clickLabel, longClickLabel) = AccessibilityUtils.getCardActionDescription(state)
    clickLabel?.let { onClick(label = onClickLabel ?: it) { true } }
    longClickLabel?.let { onLongClick(label = onLongClickLabel ?: it) { true } }
}

/**
 * Modifier extension for enhanced rank button accessibility.
 */
fun Modifier.rankButtonAccessibility(
    rank: Rank,
    isEnabled: Boolean,
    onClickLabel: String? = null
): Modifier = semantics {
    // Content description
    contentDescription = AccessibilityUtils.getRankButtonDescription(rank, isEnabled)
    
    // Role
    role = Role.Button
    
    // State
    stateDescription = if (isEnabled) "Available" else "Unavailable"
    
    if (!isEnabled) {
        disabled()
    }
    
    // Action label
    if (isEnabled) {
        onClick(label = onClickLabel ?: "Select rank") { true }
    }
}

/**
 * Modifier extension for enhanced suit row accessibility.
 */
fun Modifier.suitRowAccessibility(
    suit: Suit,
    cardCount: Int,
    selectedCount: Int
): Modifier = semantics(mergeDescendants = false) {
    // Content description for the entire row
    contentDescription = AccessibilityUtils.getSuitRowDescription(suit, cardCount, selectedCount)
    
    // Role as a button for interaction
    role = Role.Button
}

/**
 * Modifier extension for modal dialog accessibility.
 */
fun Modifier.modalAccessibility(
    title: String,
    dismissLabel: String = "Close"
): Modifier = semantics {
    contentDescription = title
    // Note: Role.Dialog not available, using generic role
    
    // Add dismiss action
    onClick(label = dismissLabel) { true }
}