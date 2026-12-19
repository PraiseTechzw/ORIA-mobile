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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicModal
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import androidx.compose.foundation.layout.padding

/**
 * Plain-language in-app Privacy, Security, Permissions & Attribution guide.
 */
@Composable
fun PrivacySecuritySheet(onDismiss: () -> Unit) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    NeumorphicModal(
        onDismissRequest = onDismiss,
        title = "Privacy & Security",
        subtitle = "ORIA v1.0.0 · Offline-first architecture",
        testTag = "privacy_security_sheet"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 440.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PrivacySection(
                title = "PRIVATE ON-DEVICE DATA",
                body = "Your Scripture reading, bookmarks, highlights, notes, memory verses, reading plans, and prayer journals live locally in SQLite on this device. Prayer journals are encrypted with AES-256-GCM using Android Keystore whenever hardware keystore support is available. Unencrypted cloud auto-backup excludes the private database."
            )
            PrivacySection(
                title = "PERMISSIONS WE USE (MINIMAL SET)",
                body = "• INTERNET / ACCESS_NETWORK_STATE: Optional online Bible downloads and AI Study Companion requests.\n" +
                    "• WAKE_LOCK: Keeps local Audio Bible (TTS) steady while the screen dims.\n" +
                    "• POST_NOTIFICATIONS (Android 13+): Optional reading plan reminders and audio playback controls.\n\n" +
                    "Zero location, contacts, storage, camera, microphone, or advertising ID permissions are requested."
            )
            PrivacySection(
                title = "AI & NETWORK SECURITY",
                body = "All network traffic enforces HTTPS-only TLS. When you ask the AI Study Companion a question, only your prompt and selected passage context are sent to Gemini through Firebase AI Logic with App Check protection. Your private prayer journals are never automatically transmitted."
            )
            PrivacySection(
                title = "BACKUP & CLOUD SYNC HONESTY",
                body = "Optional cloud account sync (Firebase Auth + Firestore) is not enabled in this build. Use Export/Restore Backup (JSON) via Android's document picker to save your study data securely. Private prayer journals stay encrypted on this device and are intentionally excluded from plain JSON exports."
            )
            PrivacySection(
                title = "SCRIPTURE LICENSING & ATTRIBUTION",
                body = "• KJV (1769), ASV (1901), WEB: Public domain editions.\n" +
                    "• Shona Contemporary Bible (Biblica Open) & Ndebele Contemporary Bible (Biblica Open): Licensed under Creative Commons Attribution-ShareAlike 4.0 (CC BY-SA 4.0). Check Translation Library for full attribution details."
            )
            Spacer(modifier = Modifier.height(4.dp))
            NeumorphicButton(
                text = "Close",
                style = NeumorphicButtonStyle.PRIMARY,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PrivacySection(title: String, body: String) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.primaryAccent
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
    }
}
