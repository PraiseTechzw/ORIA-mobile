package com.example.ui.profile

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.core.components.NeumorphicAccordion
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.rememberOriaClipboardCopy
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset

const val ORIA_DEVELOPER_NAME = "Praise Masunga"
const val ORIA_DEVELOPER_WHATSAPP_DISPLAY = "+263 78 622 3289"
const val ORIA_DEVELOPER_WHATSAPP_RAW = "+263786223289"
const val ORIA_DEVELOPER_WHATSAPP_URL = "https://wa.me/263786223289?text=Hello%20Praise%2C%20I%20am%20reaching%20out%20about%20ORIA%20Bible%20App."

enum class LegalDocumentType(
    val shortLabel: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
) {
    PRIVACY(
        shortLabel = "Privacy",
        title = "Privacy Policy",
        subtitle = "Effective December 21, 2026 · Offline-first design",
        icon = Icons.Outlined.Security
    ),
    TERMS(
        shortLabel = "Terms",
        title = "Terms of Service",
        subtitle = "Effective December 21, 2026 · Usage & community terms",
        icon = Icons.Outlined.Gavel
    ),
    LICENSES(
        shortLabel = "Licenses",
        title = "Scripture & Open-Source Licenses",
        subtitle = "Public domain, CC BY-SA 4.0 & third-party libraries",
        icon = Icons.Outlined.MenuBook
    ),
    SECURITY(
        shortLabel = "Security",
        title = "Data Safety, Encryption & Permissions",
        subtitle = "Exact permissions & on-device encryption summary",
        icon = Icons.Outlined.Description
    ),
    AI_NOTICE(
        shortLabel = "AI Notice",
        title = "AI Study Companion Disclosure",
        subtitle = "How cloud AI requests work & study guidance limits",
        icon = Icons.Rounded.AutoAwesome
    ),
    ABOUT(
        shortLabel = "About",
        title = "About ORIA & Developer Support",
        subtitle = "Created by $ORIA_DEVELOPER_NAME",
        icon = Icons.Outlined.Info
    )
}

@Composable
fun LegalCenterSheet(
    initialTab: LegalDocumentType = LegalDocumentType.PRIVACY,
    onDismiss: () -> Unit,
    onNotify: ((String) -> Unit)? = null
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = activeTab.title,
        subtitle = activeTab.subtitle
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(LegalDocumentType.entries) { tab ->
                    val selected = tab == activeTab
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(tokens.radius.pill))
                            .background(if (selected) colors.primaryAccent else colors.surfaceElevated)
                            .border(
                                width = 1.dp,
                                color = if (selected) colors.primaryAccent else colors.divider,
                                shape = RoundedCornerShape(tokens.radius.pill)
                            )
                            .clickable(role = Role.Tab) { activeTab = tab }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("legal_tab_${tab.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (selected) colors.onPrimaryAccent else colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tab.shortLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) colors.onPrimaryAccent else colors.textPrimary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeTab) {
                    LegalDocumentType.PRIVACY -> PrivacyPolicyContent(onNotify = onNotify)
                    LegalDocumentType.TERMS -> TermsOfServiceContent(onNotify = onNotify)
                    LegalDocumentType.LICENSES -> LicensesContent()
                    LegalDocumentType.SECURITY -> DataSecurityContent()
                    LegalDocumentType.AI_NOTICE -> AiDisclosureContent()
                    LegalDocumentType.ABOUT -> AboutDeveloperContent(onNotify = onNotify)
                }
            }

            NeumorphicButton(
                text = "Close",
                style = NeumorphicButtonStyle.PRIMARY,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                testTag = "legal_close_btn"
            )
        }
    }
}

@Composable
private fun LegalSectionCard(title: String, body: String) {
    val colors = OriaTheme.tokens.colors
    NeumorphicCard(elevation = OriaElevation.SUBTLE) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.primaryAccent
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun PrivacyPolicyContent(onNotify: ((String) -> Unit)?) {
    LegalSectionCard(
        title = "1. Our Offline-First Promise",
        body = "ORIA is designed so your Scripture reading, study, and personal reflection work offline on your device. We do not sell personal data, show third-party ads, or integrate advertising trackers."
    )
    LegalSectionCard(
        title = "2. Data Stored Locally on Your Device",
        body = "Bookmarks, bookmark folders, favourites, highlights, custom ink colors, study notes, memory verses, reading history, reading plans, reading preferences, and audio voice choices are stored locally in SQLite (Room). Personal prayer journals are encrypted with AES-256-GCM using Android Keystore where supported."
    )
    LegalSectionCard(
        title = "3. Optional Cloud Sync & Authentication",
        body = "If you choose to enable optional Cloud Sync in Settings, Google Sign-In via Android Credential Manager authenticates your account so selected study items can sync to Firebase Firestore under per-user security rules. Private prayer journals remain encrypted on your device and are never included in plain JSON exports."
    )
    LegalSectionCard(
        title = "4. AI Study Companion Requests",
        body = "When you actively send a prompt in the AI Companion tab (or ask AI about a verse), only that prompt and relevant passage context are sent over HTTPS TLS through Firebase AI Logic with App Check protection. Do not enter sensitive personal secrets into AI prompts."
    )
    LegalSectionCard(
        title = "5. Audio Bible & Voice Synthesis",
        body = "Read-along narration uses your device's installed Text-to-Speech engine and does not upload your reading activity. Voice commands use Android's system speech recognizer only when you tap the Voice Command button."
    )
    LegalSectionCard(
        title = "6. Your Control & Deletion Rights",
        body = "You can export your study data to a JSON file, clear search history, reset reading history, delete AI conversation history, or permanently erase all personal study data at any time in Settings → Storage & Data. Uninstalling ORIA also deletes all local data."
    )
    LegalSectionCard(
        title = "7. Children's Privacy & Policy Updates",
        body = "ORIA is intended for general audiences and does not knowingly collect personal information from children under 13. Material privacy updates will be reflected in this in-app policy and in PRIVACY.md on the repository."
    )
    DeveloperSupportCard(onNotify = onNotify)
}

@Composable
private fun TermsOfServiceContent(onNotify: ((String) -> Unit)?) {
    LegalSectionCard(
        title = "1. Acceptance of Terms",
        body = "By downloading, installing, or using ORIA, you agree to these Terms of Service and our Privacy Policy. If you do not agree, please discontinue use and uninstall the application."
    )
    LegalSectionCard(
        title = "2. Permitted Use",
        body = "ORIA is provided for personal Scripture reading, devotional reflection, teaching preparation, church study, and educational use. You may share verse quotes and image cards subject to the licensing terms of the selected Bible translation."
    )
    LegalSectionCard(
        title = "3. Scripture Editions & Attribution",
        body = "Public domain editions (KJV, ASV 1901, WEB) may be freely shared. Open-licensed editions such as Biblica Open Shona and Ndebele editions require retaining their Creative Commons (CC BY-SA 4.0) attribution as shown in the Licenses tab."
    )
    LegalSectionCard(
        title = "4. AI Study Guidance Disclaimer",
        body = "AI-generated explanations, outlines, sermon drafts, quizzes, and lesson notes are study aids only—not infallible doctrine, pastoral counseling, medical advice, or legal counsel. Always verify references directly against Scripture and consult trusted leaders for pastoral care."
    )
    LegalSectionCard(
        title = "5. Intellectual Property & Open-Source Code",
        body = "The ORIA app design, branding, and original source code are created by $ORIA_DEVELOPER_NAME. Third-party Android, Compose, Room, and Firebase libraries remain the property of their respective maintainers under their open-source licenses."
    )
    LegalSectionCard(
        title = "6. Availability, Backups & Warranties",
        body = "ORIA is provided \"as is\" without warranties of uninterrupted availability or error-free output. Please maintain periodic JSON backups via Settings if you store important study notes or teaching material."
    )
    DeveloperSupportCard(onNotify = onNotify)
}

@Composable
private fun LicensesContent() {
    NeumorphicAccordion(
        title = "Bible Translation Licenses",
        subtitle = "Public domain & CC BY-SA 4.0 editions",
        initiallyExpanded = true
    ) {
        Text(
            text = "• King James Version (KJV 1769) — Public Domain.\n" +
                "• American Standard Version (ASV 1901) — Public Domain.\n" +
                "• World English Bible (WEB) — Public Domain.\n" +
                "• Biblica Open Shona Contemporary Bible — CC BY-SA 4.0. Please retain attribution when redistributing or quoting extensively.\n" +
                "• Biblica Open Ndebele Contemporary Bible — CC BY-SA 4.0. Please retain attribution when redistributing or quoting extensively.",
            style = MaterialTheme.typography.bodySmall,
            color = OriaTheme.tokens.colors.textSecondary
        )
    }
    NeumorphicAccordion(
        title = "Android & Open-Source Libraries",
        subtitle = "Apache 2.0 & MIT licensed components",
        initiallyExpanded = false
    ) {
        Text(
            text = "• AndroidX Core, Lifecycle, Activity Compose & Navigation Compose — Apache License 2.0.\n" +
                "• Jetpack Compose UI & Material Design 3 — Apache License 2.0.\n" +
                "• Room Database & KSP — Apache License 2.0.\n" +
                "• Kotlin Coroutines & kotlinx.serialization — Apache License 2.0.\n" +
                "• AndroidX Credential Manager — Apache License 2.0.\n" +
                "• Firebase Android SDKs (Auth, Firestore, AI Logic, App Check) — Apache License 2.0.",
            style = MaterialTheme.typography.bodySmall,
            color = OriaTheme.tokens.colors.textSecondary
        )
    }
    NeumorphicAccordion(
        title = "App Source License (MIT)",
        subtitle = "Copyright © 2026 $ORIA_DEVELOPER_NAME",
        initiallyExpanded = false
    ) {
        Text(
            text = "ORIA source code is distributed under the MIT License as documented in the repository LICENSE file. Scripture texts and third-party libraries remain governed by their respective licenses.",
            style = MaterialTheme.typography.bodySmall,
            color = OriaTheme.tokens.colors.textSecondary
        )
    }
}

@Composable
private fun DataSecurityContent() {
    NeumorphicAccordion(
        title = "Encryption & Local Protection",
        subtitle = "AES-256-GCM + optional Device Privacy Lock",
        initiallyExpanded = true
    ) {
        Text(
            text = "• Prayer journals are encrypted with AES-256-GCM via Android Keystore where hardware support is available.\n" +
                "• Optional Device Privacy Lock protects private content using your PIN, pattern, or biometric authentication and blocks screenshots when enabled.\n" +
                "• Unencrypted Android cloud auto-backup excludes the private local database.",
            style = MaterialTheme.typography.bodySmall,
            color = OriaTheme.tokens.colors.textSecondary
        )
    }
    NeumorphicAccordion(
        title = "Permissions Used",
        subtitle = "Least-privilege Android permission model",
        initiallyExpanded = false
    ) {
        Text(
            text = "• INTERNET / ACCESS_NETWORK_STATE — Optional Bible downloads, AI Companion requests, and optional Cloud Sync.\n" +
                "• WAKE_LOCK — Keeps local Text-to-Speech narration steady when the screen dims.\n" +
                "• POST_NOTIFICATIONS (Android 13+) — Optional daily reading reminders and Audio Bible controls.\n\n" +
                "ORIA does NOT request contacts, location, camera, background microphone, SMS, call logs, or broad media/storage permissions.",
            style = MaterialTheme.typography.bodySmall,
            color = OriaTheme.tokens.colors.textSecondary
        )
    }
    NeumorphicAccordion(
        title = "Network & App Check Security",
        subtitle = "HTTPS TLS & Firebase App Check",
        initiallyExpanded = false
    ) {
        Text(
            text = "All network communication enforces HTTPS TLS. Firebase App Check helps protect cloud AI endpoints against unauthorized traffic, and Firestore security rules restrict cloud records strictly to the signed-in owner.",
            style = MaterialTheme.typography.bodySmall,
            color = OriaTheme.tokens.colors.textSecondary
        )
    }
}

@Composable
private fun AiDisclosureContent() {
    LegalSectionCard(
        title = "How ORIA AI Works",
        body = "The AI Study Companion uses Google Gemini models via Firebase AI Logic with App Check protection. It assists with verse context, topical study, sermon outlines, quizzes, lesson plans, and prayer reflection drafts."
    )
    LegalSectionCard(
        title = "Accuracy & Verification",
        body = "AI outputs can occasionally contain inaccuracies or interpretive bias. ORIA pairs verse citations with local SQLite scripture verification badges whenever possible—always tap through to read the passage directly in context."
    )
    LegalSectionCard(
        title = "Your Privacy in AI Chats",
        body = "Conversations are stored locally on your device so you can review or delete them at any time. Only the active prompt and selected passage context are sent to generate a reply."
    )
}

@Composable
private fun AboutDeveloperContent(onNotify: ((String) -> Unit)?) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_oria_logo),
                contentDescription = "ORIA app icon",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "ORIA",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Text(
                    text = "Offline Bible Sanctuary",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryAccent
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Crafted with warm tactile neumorphism for peaceful daily Scripture reading, multi-translation study, rich visual Bible maps & diagrams, synchronized Audio Bible narration, memory review, and AI-guided reflection.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
    }

    DeveloperSupportCard(onNotify = onNotify)
}

@Composable
fun DeveloperSupportCard(
    modifier: Modifier = Modifier,
    onNotify: ((String) -> Unit)? = null
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val context = LocalContext.current
    val copyToClipboard = rememberOriaClipboardCopy("ORIA Developer Contact")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 2.5.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.primaryAccentSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "DEVELOPER & SUPPORT",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textTertiary
                )
                Text(
                    text = ORIA_DEVELOPER_NAME,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Text(
                    text = "WhatsApp: $ORIA_DEVELOPER_WHATSAPP_RAW",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.primaryAccent
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NeumorphicButton(
                text = "WhatsApp",
                leadingIcon = Icons.Outlined.Chat,
                style = NeumorphicButtonStyle.PRIMARY,
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(ORIA_DEVELOPER_WHATSAPP_URL))
                    runCatching {
                        context.startActivity(intent)
                    }.onFailure {
                        copyToClipboard(ORIA_DEVELOPER_WHATSAPP_RAW)
                        onNotify?.invoke("WhatsApp unavailable. Copied $ORIA_DEVELOPER_WHATSAPP_RAW")
                    }
                },
                modifier = Modifier.weight(1f),
                testTag = "developer_whatsapp_btn"
            )
            NeumorphicButton(
                text = "Copy Number",
                leadingIcon = Icons.Outlined.ContentCopy,
                style = NeumorphicButtonStyle.SECONDARY,
                onClick = {
                    copyToClipboard(ORIA_DEVELOPER_WHATSAPP_RAW)
                    onNotify?.invoke("Copied $ORIA_DEVELOPER_WHATSAPP_RAW")
                },
                modifier = Modifier.weight(1f),
                testTag = "developer_copy_whatsapp_btn"
            )
        }
    }
}
