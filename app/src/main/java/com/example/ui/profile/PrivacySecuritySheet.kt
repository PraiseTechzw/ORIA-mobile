package com.example.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.components.NeumorphicAccordion
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.designsystem.OriaTheme

/**
 * Plain-language in-app Privacy, Security, Permissions & Attribution guide.
 */
@Composable
fun PrivacySecuritySheet(onDismiss: () -> Unit) {
    val colors = OriaTheme.tokens.colors

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = "Privacy & Security",
        subtitle = "ORIA v1.0.0 · Offline-first architecture"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NeumorphicAccordion(
                title = "Private On-Device Data",
                subtitle = "SQLite & Android Keystore encryption",
                initiallyExpanded = true
            ) {
                Text(
                    text = "Your Scripture reading, bookmarks, highlights, notes, memory verses, reading plans, and prayer journals live locally in SQLite on this device. Prayer journals are encrypted with AES-256-GCM using Android Keystore whenever hardware keystore support is available. Unencrypted cloud auto-backup excludes the private database.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            NeumorphicAccordion(
                title = "Permissions We Use",
                subtitle = "Minimal permission set",
                initiallyExpanded = false
            ) {
                Text(
                    text = "• INTERNET / ACCESS_NETWORK_STATE: Optional online Bible downloads and AI Study Companion requests.\n" +
                        "• WAKE_LOCK: Keeps local Audio Bible (TTS) steady while the screen dims.\n" +
                        "• POST_NOTIFICATIONS (Android 13+): Optional reading plan reminders and audio playback controls.\n\n" +
                        "Zero location, contacts, storage, camera, microphone, or advertising ID permissions are requested.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            NeumorphicAccordion(
                title = "AI & Network Security",
                subtitle = "HTTPS TLS & Firebase App Check",
                initiallyExpanded = false
            ) {
                Text(
                    text = "All network traffic enforces HTTPS-only TLS. When you ask the AI Study Companion a question, only your prompt and selected passage context are sent to Gemini through Firebase AI Logic with App Check protection. Your private prayer journals are never automatically transmitted.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            NeumorphicAccordion(
                title = "Backup & Cloud Sync",
                subtitle = "Optional Google Sign-In + JSON export",
                initiallyExpanded = false
            ) {
                Text(
                    text = "You can back up study data locally via Export/Restore Backup (JSON) using Android's document picker, or enable optional Google Sign-In cloud sync in Settings. Private prayer journals stay encrypted on this device and are intentionally excluded from plain JSON exports.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            NeumorphicAccordion(
                title = "Scripture Licensing & Attribution",
                subtitle = "Public domain & CC BY-SA 4.0 editions",
                initiallyExpanded = false
            ) {
                Text(
                    text = "• KJV (1769), ASV (1901), WEB: Public domain editions.\n" +
                        "• Shona Contemporary Bible (Biblica Open) & Ndebele Contemporary Bible (Biblica Open): Licensed under Creative Commons Attribution-ShareAlike 4.0 (CC BY-SA 4.0). Check Translation Library for full attribution details.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            NeumorphicButton(
                text = "Close",
                style = NeumorphicButtonStyle.PRIMARY,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
