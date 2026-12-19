package com.example.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.data.repository.OriaRepository
import com.example.data.sync.OriaCloudSyncRepository
import com.example.data.sync.OriaGoogleAuthHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Optional Google Sign-In + Firestore Cloud Sync card inside App Settings.
 * Offline reading and local SQLite study tools always work without signing in.
 */
@Composable
fun CloudSyncSettingsCard(
    repository: OriaRepository,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    val syncRepo = remember(context, repository) { OriaCloudSyncRepository(context.applicationContext, repository) }
    var currentUserEmail by remember { mutableStateOf(OriaGoogleAuthHelper.currentUser()?.email) }
    var isWorking by remember { mutableStateOf(false) }
    var statusNote by remember { mutableStateOf<String?>(null) }

    NeumorphicCard(elevation = OriaElevation.SUBTLE, testTag = "settings_cloud_sync_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (currentUserEmail != null) Icons.Rounded.CloudDone else Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = if (currentUserEmail != null) colors.success else colors.primaryAccent,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (currentUserEmail != null) "Cloud Sync Connected" else "Optional Cloud Sync",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Text(
                    text = currentUserEmail ?: "Offline-first · Sign in with Google to back up across devices",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Syncs bookmarks, highlights, study notes, and reading plan progress using Last-Write-Wins conflict resolution. Private Keystore-encrypted prayer journals remain strictly on-device.",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textTertiary
        )

        statusNote?.let { note ->
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = tokens.radius.sm, colors = colors, depth = 2.dp)
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(text = note, style = MaterialTheme.typography.labelSmall, color = colors.textPrimary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        if (currentUserEmail == null) {
            NeumorphicButton(
                text = if (isWorking) "Signing in..." else "Sign in with Google",
                leadingIcon = Icons.Rounded.Login,
                enabled = !isWorking,
                style = NeumorphicButtonStyle.PRIMARY,
                onClick = {
                    isWorking = true
                    statusNote = null
                    scope.launch {
                        val res = OriaGoogleAuthHelper.signInWithGoogle(context)
                        res.onSuccess { user ->
                            currentUserEmail = user.email ?: user.displayName ?: "Google Account"
                            statusNote = "Signed in. Tap 'Sync Now' to back up & merge your study library."
                            onMessage("Cloud Sync connected")
                        }.onFailure { err ->
                            statusNote = err.localizedMessage ?: "Google Sign-In unavailable."
                            onMessage(statusNote.orEmpty())
                        }
                        isWorking = false
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "settings_google_signin_btn"
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeumorphicButton(
                    text = if (isWorking) "Syncing..." else "Sync Now",
                    leadingIcon = Icons.Rounded.CloudSync,
                    enabled = !isWorking,
                    style = NeumorphicButtonStyle.PRIMARY,
                    onClick = {
                        isWorking = true
                        scope.launch {
                            val res = syncRepo.syncNow()
                            res.onSuccess { summary ->
                                val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(summary.syncedAtMs))
                                statusNote = "Synced at $timeStr · ↑ ${summary.pushedCount} pushed · ↓ ${summary.pulledCount} pulled · ${summary.conflictsResolved} merged"
                                onMessage("Cloud Sync complete")
                            }.onFailure { err ->
                                statusNote = "Sync paused (offline or denied): ${err.localizedMessage ?: "retry later"}"
                                onMessage("Cloud Sync unavailable offline")
                            }
                            isWorking = false
                        }
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "settings_sync_now_btn"
                )
                NeumorphicButton(
                    text = "Sign Out",
                    leadingIcon = Icons.Rounded.Logout,
                    enabled = !isWorking,
                    style = NeumorphicButtonStyle.SECONDARY,
                    onClick = {
                        isWorking = true
                        scope.launch {
                            OriaGoogleAuthHelper.signOut(context)
                            currentUserEmail = null
                            statusNote = "Signed out. All local Bibles & notes stay safe offline."
                            onMessage("Signed out of Cloud Sync")
                            isWorking = false
                        }
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "settings_google_signout_btn"
                )
            }
        }
    }
}
