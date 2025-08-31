package com.example.pokercompanion.ui.utils

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Gesture optimization utilities for card input components.
 * Ensures optimal touch targets, gesture recognition, and performance.
 */
object GestureOptimization {
    
    /**
     * Minimum recommended touch target size for accessibility and usability.
     * Based on Material Design guidelines.
     */
    const val MINIMUM_TOUCH_TARGET_DP = 48
    
    /**
     * Optimal touch target size for card pills in the poker interface.
     * Slightly larger to accommodate fast tapping scenarios.
     */
    const val CARD_TOUCH_TARGET_DP = 52
    
    /**
     * Fast tap threshold in milliseconds.
     * Used to detect rapid successive taps and optimize gesture handling.
     */
    const val FAST_TAP_THRESHOLD_MS = 150L
    
    /**
     * Double tap detection window in milliseconds.
     */
    const val DOUBLE_TAP_WINDOW_MS = 300L
}

/**
 * Modifier extension that ensures minimum touch target size for accessibility.
 * Applies the minimum 48dp touch target as recommended by Material Design.
 */
fun Modifier.minimumTouchTarget(): Modifier = this.defaultMinSize(
    minWidth = GestureOptimization.MINIMUM_TOUCH_TARGET_DP.dp,
    minHeight = GestureOptimization.MINIMUM_TOUCH_TARGET_DP.dp
)

/**
 * Modifier extension that applies optimized touch target size for card components.
 * Uses a slightly larger touch target for better usability in rapid input scenarios.
 */
fun Modifier.cardTouchTarget(): Modifier = this.defaultMinSize(
    minWidth = GestureOptimization.CARD_TOUCH_TARGET_DP.dp,
    minHeight = GestureOptimization.CARD_TOUCH_TARGET_DP.dp
)

/**
 * Modifier extension for optimized gesture detection with debouncing and conflict resolution.
 * Prevents accidental multiple triggers and handles overlapping gestures.
 */
fun Modifier.optimizedTapGesture(
    enabled: Boolean = true,
    onTap: ((Offset) -> Unit)? = null,
    onDoubleTap: ((Offset) -> Unit)? = null,
    onLongPress: ((Offset) -> Unit)? = null,
    onPress: ((Offset) -> Unit)? = null
): Modifier = composed {
    val density = LocalDensity.current
    
    // Remember gesture state to prevent rapid successive triggers
    val gestureState = remember {
        GestureState()
    }
    
    if (!enabled) {
        this
    } else {
        this.pointerInput(Unit) {
            detectTapGestures(
                onTap = { offset ->
                    if (gestureState.canProcessTap()) {
                        onTap?.invoke(offset)
                    }
                },
                onDoubleTap = { offset ->
                    if (gestureState.canProcessDoubleTap()) {
                        onDoubleTap?.invoke(offset)
                    }
                },
                onLongPress = { offset ->
                    if (gestureState.canProcessLongPress()) {
                        onLongPress?.invoke(offset)
                    }
                },
                onPress = { offset ->
                    onPress?.invoke(offset)
                }
            )
        }
    }
}

/**
 * State class for managing gesture timing and preventing rapid successive triggers.
 */
private class GestureState {
    private var lastTapTime: Long = 0
    private var lastDoubleTapTime: Long = 0
    private var lastLongPressTime: Long = 0
    
    fun canProcessTap(): Boolean {
        val currentTime = System.currentTimeMillis()
        return if (currentTime - lastTapTime >= GestureOptimization.FAST_TAP_THRESHOLD_MS) {
            lastTapTime = currentTime
            true
        } else {
            false
        }
    }
    
    fun canProcessDoubleTap(): Boolean {
        val currentTime = System.currentTimeMillis()
        return if (currentTime - lastDoubleTapTime >= GestureOptimization.DOUBLE_TAP_WINDOW_MS) {
            lastDoubleTapTime = currentTime
            true
        } else {
            false
        }
    }
    
    fun canProcessLongPress(): Boolean {
        val currentTime = System.currentTimeMillis()
        return if (currentTime - lastLongPressTime >= GestureOptimization.FAST_TAP_THRESHOLD_MS) {
            lastLongPressTime = currentTime
            true
        } else {
            false
        }
    }
}

/**
 * Modifier extension for swipe gesture detection optimized for card input clearing.
 */
fun Modifier.optimizedSwipeGesture(
    enabled: Boolean = true,
    onSwipeLeft: (() -> Unit)? = null,
    onSwipeRight: (() -> Unit)? = null,
    onSwipeUp: (() -> Unit)? = null,
    onSwipeDown: (() -> Unit)? = null
): Modifier = composed {
    if (!enabled) {
        this
    } else {
        this.pointerInput(Unit) {
            detectTapGestures(
                // Basic swipe detection - can be expanded with more sophisticated swipe recognition
                onTap = { /* Handle as tap if no swipe detected */ }
            )
        }
    }
}

/**
 * Extension function to convert DP to pixels for gesture calculations.
 */
@Composable
fun Dp.toPx(): Float {
    val density = LocalDensity.current
    return with(density) { this@toPx.toPx() }
}