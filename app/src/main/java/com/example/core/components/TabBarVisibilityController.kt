package com.example.core.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember

/**
 * Tracks active focus flows (settings sub-screens, multi-select editors, active quizzes,
 * spaced-repetition practice, full-screen editors) that should hide the root tab bar
 * and navigation rail so users cannot accidentally tap away mid-task.
 */
@Stable
class TabBarVisibilityController {
    private val activeHiders = mutableStateMapOf<Any, Unit>()

    val isTabBarVisible: Boolean
        get() = activeHiders.isEmpty()

    fun acquire(token: Any) {
        activeHiders[token] = Unit
    }

    fun release(token: Any) {
        activeHiders.remove(token)
    }
}

val LocalTabBarVisibilityController = compositionLocalOf<TabBarVisibilityController?> { null }

/**
 * Declaratively hides the root bottom navigation bar and navigation rail while [active] is true.
 * Automatically releases on disposal so exiting a screen or dismissing a flow restores tabs cleanly.
 */
@Composable
fun HideTabBarWhile(active: Boolean) {
    val controller = LocalTabBarVisibilityController.current ?: return
    val token = remember { Any() }
    DisposableEffect(controller, token, active) {
        if (active) {
            controller.acquire(token)
        } else {
            controller.release(token)
        }
        onDispose {
            controller.release(token)
        }
    }
}
