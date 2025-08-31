package com.example.pokercompanion.viewmodel

import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.service.ValidationErrorType

data class CardInputState(
    val holeCards: List<PlayingCard> = emptyList(),
    val communityCards: List<PlayingCard> = emptyList(),
    val hasValidationError: Boolean = false,
    val validationMessage: String? = null,
    val validationErrorType: ValidationErrorType? = null,
    val selectedCardForModification: PlayingCard? = null,
    val isModificationModeActive: Boolean = false,
    val gestureMessage: String? = null
)

enum class CardType {
    HOLE,
    COMMUNITY
}

enum class GestureType {
    TAP,
    LONG_PRESS,
    SWIPE_LEFT,
    SWIPE_RIGHT,
    SWIPE_UP,
    SWIPE_DOWN
}

data class GestureAction(
    val gestureType: GestureType,
    val card: PlayingCard? = null,
    val cardType: CardType? = null,
    val message: String? = null
)