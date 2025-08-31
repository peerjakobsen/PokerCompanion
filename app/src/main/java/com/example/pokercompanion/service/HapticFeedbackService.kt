package com.example.pokercompanion.service

import androidx.compose.runtime.Composable
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Centralized haptic feedback service providing different patterns for card input interactions.
 * Ensures consistent haptic feedback patterns across the app for optimal user experience.
 */
object HapticFeedbackService {
    
    /**
     * Light haptic feedback for card selection and deselection actions.
     * Provides subtle feedback for successful card interactions.
     */
    fun triggerCardSelection(hapticFeedback: HapticFeedback) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    
    /**
     * Medium haptic feedback for rank selection in the modal selector.
     * Provides confirmation feedback for important selection actions.
     */
    fun triggerRankSelection(hapticFeedback: HapticFeedback) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    
    /**
     * Strong haptic feedback for card modification or removal actions.
     * Provides clear feedback for destructive or important actions.
     */
    fun triggerCardModification(hapticFeedback: HapticFeedback) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    
    /**
     * Error haptic feedback for validation failures.
     * Provides distinct feedback when user attempts invalid actions.
     */
    fun triggerValidationError(hapticFeedback: HapticFeedback) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    
    /**
     * Success haptic feedback for completed actions.
     * Provides positive reinforcement for successful operations.
     */
    fun triggerSuccess(hapticFeedback: HapticFeedback) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    
    /**
     * Modal dismiss haptic feedback for closing overlays.
     * Provides feedback when modals or selectors are dismissed.
     */
    fun triggerModalDismiss(hapticFeedback: HapticFeedback) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    
    /**
     * Swipe gesture haptic feedback for quick actions.
     * Provides feedback for swipe-based interactions.
     */
    fun triggerSwipeGesture(hapticFeedback: HapticFeedback) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
}

/**
 * Composable extension for easy access to HapticFeedbackService within Compose components.
 */
@Composable
fun rememberHapticFeedbackService(): HapticFeedbackServiceWrapper {
    val hapticFeedback = LocalHapticFeedback.current
    return HapticFeedbackServiceWrapper(hapticFeedback)
}

/**
 * Wrapper class providing convenient access to haptic feedback patterns.
 */
class HapticFeedbackServiceWrapper(private val hapticFeedback: HapticFeedback) {
    
    fun cardSelection() = HapticFeedbackService.triggerCardSelection(hapticFeedback)
    
    fun rankSelection() = HapticFeedbackService.triggerRankSelection(hapticFeedback)
    
    fun cardModification() = HapticFeedbackService.triggerCardModification(hapticFeedback)
    
    fun validationError() = HapticFeedbackService.triggerValidationError(hapticFeedback)
    
    fun success() = HapticFeedbackService.triggerSuccess(hapticFeedback)
    
    fun modalDismiss() = HapticFeedbackService.triggerModalDismiss(hapticFeedback)
    
    fun swipeGesture() = HapticFeedbackService.triggerSwipeGesture(hapticFeedback)
}