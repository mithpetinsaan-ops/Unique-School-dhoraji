package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Lightweight subtle haptic feedback helpers for quizzes, flashcards, and key buttons.
 */
@Composable
fun rememberSarthiHaptics(): HapticFeedback = LocalHapticFeedback.current

fun HapticFeedback.tapLight() {
    performHapticFeedback(HapticFeedbackType.TextHandleMove)
}

fun HapticFeedback.confirmPulse() {
    performHapticFeedback(HapticFeedbackType.LongPress)
}
