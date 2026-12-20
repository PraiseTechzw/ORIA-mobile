package com.example.core.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue

/**
 * Coordinates premium bottom-tab re-tap navigation:
 * - First tap on the active tab when scrolled down smoothly scrolls the visible list to the top.
 * - Tapping again once already at the top resets back to that tab's root/first screen.
 */
@Stable
class TabRetapCoordinator {
    private var activeListState: LazyListState? = null

    fun attach(listState: LazyListState) {
        activeListState = listState
    }

    fun detach(listState: LazyListState) {
        if (activeListState === listState) {
            activeListState = null
        }
    }

    fun isScrolledFromTop(): Boolean {
        val state = activeListState ?: return false
        return state.firstVisibleItemIndex > 0 || state.firstVisibleItemScrollOffset > 0
    }

    suspend fun scrollToTop() {
        val state = activeListState ?: return
        state.animateScrollToItem(0)
    }
}

val LocalTabRetapCoordinator = compositionLocalOf<TabRetapCoordinator?> { null }

/**
 * Registers a screen's primary [LazyListState] so re-tapping its parent bottom tab
 * scrolls this list smoothly to the top before popping back to the tab's first screen.
 */
@Composable
fun RegisterScrollToTop(listState: LazyListState) {
    val coordinator = LocalTabRetapCoordinator.current ?: return
    DisposableEffect(coordinator, listState) {
        coordinator.attach(listState)
        onDispose { coordinator.detach(listState) }
    }
}

/**
 * Listens for monotonic [reTapSignal] increments on a root tab.
 * Uses a remembered last-handled counter so configuration/recomposition never double-fires.
 */
@Composable
fun TabRetapEffect(
    reTapSignal: Int,
    coordinator: TabRetapCoordinator,
    onResetToFirstScreen: () -> Unit
) {
    val currentOnReset by rememberUpdatedState(onResetToFirstScreen)
    var lastHandledSignal by remember { mutableIntStateOf(reTapSignal) }

    LaunchedEffect(reTapSignal) {
        if (reTapSignal <= lastHandledSignal) return@LaunchedEffect
        lastHandledSignal = reTapSignal
        if (coordinator.isScrolledFromTop()) {
            coordinator.scrollToTop()
        } else {
            currentOnReset()
        }
    }
}
