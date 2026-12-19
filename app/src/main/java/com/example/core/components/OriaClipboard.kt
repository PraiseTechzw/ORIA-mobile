package com.example.core.components

import android.content.ClipData
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import kotlinx.coroutines.launch

/**
 * Returns a callback that copies plain text using the non-deprecated
 * Compose [LocalClipboard] API with a [ClipEntry].
 */
@Composable
fun rememberOriaClipboardCopy(defaultLabel: String = "ORIA"): (text: String) -> Unit {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    return remember(clipboard, scope, defaultLabel) {
        { text ->
            scope.launch {
                clipboard.setClipEntry(
                    ClipEntry(ClipData.newPlainText(defaultLabel, text))
                )
            }
        }
    }
}
