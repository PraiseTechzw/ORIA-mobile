package com.example.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.components.HideTabBarWhile
import com.example.core.components.LocalTabRetapCoordinator
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.RegisterScrollToTop
import com.example.core.components.SectionHeader
import com.example.core.components.TabRetapCoordinator
import com.example.core.components.TabRetapEffect
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.ui.OriaViewModel
import com.example.ui.bible.TranslationLibrarySheet

/**
 * Focused Profile & Sanctuary hub. Detailed appearance, typography, audio, notification,
 * backup, privacy lock, and data controls live cleanly inside [SettingsScreen] to avoid duplication.
 */
@Composable
fun ProfileScreen(
    viewModel: OriaViewModel,
    reTapSignal: Int = 0,
    onClearAiHistory: (() -> Unit)? = null,
    onClearAllPersonalData: (() -> Unit)? = null,
    bottomPadding: PaddingValues = PaddingValues(bottom = 112.dp)
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val stats by viewModel.libraryStats.collectAsStateWithLifecycle()
    val translations by viewModel.translations.collectAsStateWithLifecycle()
    val importProgress by viewModel.importProgress.collectAsStateWithLifecycle()
    val importError by viewModel.importError.collectAsStateWithLifecycle()
    val integrityReports by viewModel.integrityReports.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val favourites by viewModel.favourites.collectAsStateWithLifecycle()
    val highlights by viewModel.highlights.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()

    var showSettings by remember { mutableStateOf(false) }
    var showNameModal by remember { mutableStateOf(false) }
    var showTranslationLibrary by remember { mutableStateOf(false) }
    var showPrivacySheet by remember { mutableStateOf(false) }
    val profileListState = rememberLazyListState()
    val retapCoordinator = remember { TabRetapCoordinator() }

    HideTabBarWhile(showSettings || showTranslationLibrary || showPrivacySheet || showNameModal)

    TabRetapEffect(
        reTapSignal = reTapSignal,
        coordinator = retapCoordinator,
        onResetToFirstScreen = {
            when {
                showTranslationLibrary -> showTranslationLibrary = false
                showPrivacySheet -> showPrivacySheet = false
                showNameModal -> showNameModal = false
                showSettings -> showSettings = false
            }
        }
    )

    if (showSettings) {
        androidx.compose.runtime.CompositionLocalProvider(
            LocalTabRetapCoordinator provides retapCoordinator
        ) {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { showSettings = false },
                onClearAiHistory = onClearAiHistory,
                onClearAllPersonalData = onClearAllPersonalData,
                bottomPadding = bottomPadding
            )
        }
        return
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalTabRetapCoordinator provides retapCoordinator
    ) {
        RegisterScrollToTop(profileListState)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = profileListState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = tokens.dimensions.maxContentWidth)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = tokens.spacing.screenHorizontal,
                end = tokens.spacing.screenHorizontal,
                top = tokens.spacing.md,
                bottom = bottomPadding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(tokens.spacing.section)
        ) {
            // Header
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ORIA · SANCTUARY",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent
                        )
                        Text(
                            text = "Profile",
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.textPrimary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeumorphicIconButton(
                            icon = Icons.Rounded.Settings,
                            contentDescription = "Open App Settings",
                            onClick = { showSettings = true },
                            testTag = "profile_open_settings_btn"
                        )
                        Image(
                            painter = painterResource(id = R.drawable.img_oria_logo),
                            contentDescription = "ORIA app logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                }
            }

            // Reader Identity Card
            item(key = "reader_name") {
                NeumorphicCard(onClick = { showNameModal = true }, testTag = "profile_name_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "READER GREETING",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textTertiary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = settings.userDisplayName.ifBlank { "Set your display name" },
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (settings.userDisplayName.isBlank()) colors.textSecondary else colors.textPrimary
                            )
                            Text(
                                text = "Stored locally on this device",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textTertiary
                            )
                        }
                        NeumorphicIconButton(
                            icon = Icons.Outlined.Edit,
                            contentDescription = "Edit display name",
                            onClick = { showNameModal = true }
                        )
                    }
                }
            }

            // Offline Library Summary
            item(key = "offline_library") {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                    SectionHeader(
                        title = "Offline Library",
                        subtitle = "SQLite architecture · Works without internet"
                    )
                    NeumorphicCard(elevation = OriaElevation.SOFT) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Storage,
                                contentDescription = null,
                                tint = colors.primaryAccent
                            )
                            Text(
                                text = "Local Scripture Store",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatPill("Bibles", "${stats.translationsInstalled}/${stats.translationsTotal}", Modifier.weight(1f))
                            StatPill("Books", "${stats.books}", Modifier.weight(1f))
                            StatPill("Verses", "${stats.verses}", Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatPill("Bookmarks", "${bookmarks.size}", Modifier.weight(1f))
                            StatPill("Favourites", "${favourites.size}", Modifier.weight(1f))
                            StatPill("Notes", "${notes.size}", Modifier.weight(1f))
                            StatPill("Ink", "${highlights.size}", Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        NeumorphicButton(
                            text = "Translation Library & Licenses",
                            onClick = { showTranslationLibrary = true },
                            style = NeumorphicButtonStyle.PRIMARY,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "profile_translation_library_btn"
                        )
                    }
                }
            }

            // Current Preferences Snapshot & Single Source of Truth Settings Entry
            item(key = "settings_summary") {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                    SectionHeader(
                        title = "Preferences & Controls",
                        subtitle = "Single destination for all app configuration"
                    )
                    NeumorphicCard(
                        onClick = { showSettings = true },
                        elevation = OriaElevation.SOFT,
                        testTag = "profile_all_settings_card"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = colors.primaryAccent
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "App Settings",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${settings.themeMode.displayName} theme · ${settings.readerFont.displayName} ${(settings.fontScale * 100).toInt()}% · ${settings.defaultTranslation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = "Reminders, audio voices, privacy lock, backup & data",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textTertiary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Go to Settings",
                                tint = colors.textTertiary
                            )
                        }
                    }

                    NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (settings.appLockEnabled) Icons.Rounded.Lock else Icons.Outlined.CloudOff,
                                contentDescription = null,
                                tint = colors.secondaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (settings.appLockEnabled) "Privacy Lock Enabled" else "Offline-First Storage",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = syncStatus.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(tokens.radius.md))
                                .clickable { showPrivacySheet = true }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Privacy, Terms, Licenses & Support",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.textTertiary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNameModal) {
        var draft by remember { mutableStateOf(settings.userDisplayName) }
        NeumorphicBottomSheet(
            onDismissRequest = { showNameModal = false },
            title = "Display Name",
            subtitle = "Personalizes your Home greeting offline"
        ) {
            NeumorphicInput(
                value = draft,
                onValueChange = { draft = it },
                placeholder = "Your name (optional)",
                imeAction = ImeAction.Done,
                onImeAction = {
                    viewModel.setDisplayName(draft)
                    showNameModal = false
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeumorphicButton(
                    text = "Cancel",
                    onClick = { showNameModal = false },
                    style = NeumorphicButtonStyle.SECONDARY,
                    modifier = Modifier.weight(1f)
                )
                NeumorphicButton(
                    text = "Save",
                    onClick = {
                        viewModel.setDisplayName(draft)
                        showNameModal = false
                    },
                    style = NeumorphicButtonStyle.PRIMARY,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showPrivacySheet) {
        PrivacySecuritySheet(
            onDismiss = { showPrivacySheet = false },
            onNotify = { viewModel.notifyMessage(it) }
        )
    }

    if (showTranslationLibrary) {
        TranslationLibrarySheet(
            translations = translations,
            activeCode = settings.defaultTranslation,
            importProgress = importProgress,
            importError = importError,
            integrityReports = integrityReports,
            onDismiss = { showTranslationLibrary = false },
            onSelectTranslation = { viewModel.switchTranslation(it) },
            onInstallOffline = { viewModel.installTranslation(it, fromNetwork = false) },
            onDownloadOnline = { viewModel.installTranslation(it, fromNetwork = true) },
            onInstallAllOffline = { viewModel.installAllTranslations() },
            onVerify = { viewModel.verifyTranslation(it) },
            onUninstall = { viewModel.uninstallTranslation(it) },
            onDismissError = { viewModel.dismissImportError() }
        )
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    Column(
        modifier = modifier
            .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.5.dp)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = colors.primaryAccent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textTertiary,
            maxLines = 1
        )
    }
}
