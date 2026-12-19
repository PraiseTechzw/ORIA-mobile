package com.example.ui.profile

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicModal
import com.example.core.components.NeumorphicToggle
import com.example.core.components.SectionHeader
import com.example.core.designsystem.AmoledOriaColors
import com.example.core.designsystem.DarkOriaColors
import com.example.core.designsystem.LightOriaColors
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaReaderFont
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaThemeMode
import com.example.core.designsystem.SepiaOriaColors
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.core.designsystem.toFontFamily
import com.example.core.security.OriaAppLockHelper
import com.example.domain.ai.isRecaptchaSiteKeyConfigured
import com.example.domain.plans.DailyVerseReminderPrefs
import com.example.domain.plans.ReadingReminderScheduler
import com.example.ui.OriaViewModel
import com.example.ui.bible.TranslationLibrarySheet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: OriaViewModel,
    onBack: () -> Unit,
    onClearAiHistory: (() -> Unit)? = null,
    onClearAllPersonalData: (() -> Unit)? = null,
    bottomPadding: PaddingValues = PaddingValues(bottom = 112.dp)
) {
    BackHandler(onBack = onBack)

    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val context = LocalContext.current

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val translations by viewModel.translations.collectAsStateWithLifecycle()
    val importProgress by viewModel.importProgress.collectAsStateWithLifecycle()
    val importError by viewModel.importError.collectAsStateWithLifecycle()
    val integrityReports by viewModel.integrityReports.collectAsStateWithLifecycle()

    val recaptchaConfigured = remember(context) { isRecaptchaSiteKeyConfigured(context) }

    var reminderConfig by remember(context) { mutableStateOf(DailyVerseReminderPrefs.read(context)) }
    var notificationsAllowed by remember(context) {
        mutableStateOf(ReadingReminderScheduler.areNotificationsEnabled(context))
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsAllowed = granted || ReadingReminderScheduler.areNotificationsEnabled(context)
        if (granted) {
            viewModel.notifyMessage("Notifications enabled")
        } else {
            viewModel.notifyMessage("Notification permission denied. You can enable it in Android Settings.")
        }
    }

    var showTranslationLibrary by remember { mutableStateOf(false) }
    var showPrivacySheet by remember { mutableStateOf(false) }
    var confirmClearSearch by remember { mutableStateOf(false) }
    var confirmClearHistory by remember { mutableStateOf(false) }
    var confirmClearAi by remember { mutableStateOf(false) }
    var confirmClearAllData by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) viewModel.exportBackupToUri(uri) }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) viewModel.restoreBackupFromUri(uri) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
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
            item(key = "settings_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NeumorphicIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Profile",
                        onClick = onBack,
                        testTag = "settings_back_btn"
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ORIA · SETTINGS",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent
                        )
                        Text(
                            text = "App Settings",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            // 1. Appearance
            item(key = "settings_appearance") {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                    SectionHeader(
                        title = "Appearance",
                        subtitle = "Choose your reading environment"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OriaThemeMode.entries.chunked(2).forEach { rowModes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowModes.forEach { mode ->
                                    val selected = settings.themeMode == mode
                                    val previewPalette = when (mode) {
                                        OriaThemeMode.LIGHT -> LightOriaColors
                                        OriaThemeMode.SEPIA -> SepiaOriaColors
                                        OriaThemeMode.DARK -> DarkOriaColors
                                        OriaThemeMode.AMOLED -> AmoledOriaColors
                                    }
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 68.dp)
                                            .testTag("settings_theme_${mode.storageKey}")
                                            .neumorphicRaised(
                                                cornerRadius = tokens.radius.lg,
                                                elevation = if (selected) OriaElevation.SOFT else OriaElevation.SUBTLE,
                                                colors = colors,
                                                accentRim = selected
                                            )
                                            .clip(RoundedCornerShape(tokens.radius.lg))
                                            .clickable(role = Role.RadioButton) { viewModel.setThemeMode(mode) }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(previewPalette.background)
                                                .border(
                                                    width = if (selected) 2.dp else 1.dp,
                                                    color = if (selected) colors.primaryAccent else colors.divider,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(previewPalette.primaryAccent)
                                            )
                                        }
                                        Text(
                                            text = mode.displayName,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (selected) colors.primaryAccent else colors.textPrimary,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = colors.primaryAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Reading Experience
            item(key = "settings_reading") {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                    SectionHeader(
                        title = "Reading Experience",
                        subtitle = "Typography, layout, and translation defaults"
                    )
                    NeumorphicCard(elevation = OriaElevation.SOFT) {
                        // Live Scripture Preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                                .padding(horizontal = settings.horizontalMarginDp.dp.coerceIn(10.dp, 26.dp), vertical = 14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (settings.showSectionHeadings) {
                                    Text(
                                        text = "The Good Shepherd",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.primaryAccent
                                    )
                                }
                                Text(
                                    text = if (settings.showVerseNumbers) {
                                        "1 The LORD is my shepherd; I shall not want."
                                    } else {
                                        "The LORD is my shepherd; I shall not want."
                                    },
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = settings.readerFont.toFontFamily(),
                                        fontSize = (17f * settings.fontScale).sp,
                                        lineHeight = (17f * settings.fontScale * settings.lineSpacingMultiplier).sp
                                    ),
                                    color = colors.textPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Default Translation row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .clip(RoundedCornerShape(tokens.radius.md))
                                .clickable { showTranslationLibrary = true }
                                .padding(vertical = 6.dp)
                                .testTag("settings_default_translation_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Default Translation",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Active Bible: ${settings.defaultTranslation} · Manage offline library",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open Translation Library",
                                tint = colors.textTertiary
                            )
                        }

                        SettingsDivider()

                        // Reader Typeface picker
                        Text(
                            text = "Reader Typeface",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OriaReaderFont.entries.forEach { font ->
                                val selected = settings.readerFont == font
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("settings_font_${font.storageKey}")
                                        .neumorphicRaised(
                                            cornerRadius = tokens.radius.pill,
                                            elevation = if (selected) OriaElevation.SOFT else OriaElevation.SUBTLE,
                                            colors = colors,
                                            accentRim = selected
                                        )
                                        .clip(RoundedCornerShape(tokens.radius.pill))
                                        .clickable(role = Role.RadioButton) { viewModel.setReaderFont(font) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = font.displayName,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = font.toFontFamily(),
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) colors.primaryAccent else colors.textPrimary
                                    )
                                }
                            }
                        }

                        SettingsDivider()

                        SettingsStepperRow(
                            title = "Font Size",
                            subtitle = "${(settings.fontScale * 100).toInt()}% scale",
                            onDecrease = { viewModel.setFontScale(settings.fontScale - 0.1f) },
                            onIncrease = { viewModel.setFontScale(settings.fontScale + 0.1f) },
                            decreaseDescription = "Decrease font size",
                            increaseDescription = "Increase font size"
                        )
                        SettingsDivider()
                        SettingsStepperRow(
                            title = "Line Spacing",
                            subtitle = "${String.format("%.2f", settings.lineSpacingMultiplier)}x line height",
                            onDecrease = { viewModel.setLineSpacingMultiplier(settings.lineSpacingMultiplier - 0.08f) },
                            onIncrease = { viewModel.setLineSpacingMultiplier(settings.lineSpacingMultiplier + 0.08f) },
                            decreaseDescription = "Decrease line spacing",
                            increaseDescription = "Increase line spacing"
                        )
                        SettingsDivider()
                        SettingsStepperRow(
                            title = "Paragraph Spacing",
                            subtitle = "${settings.paragraphSpacingDp.toInt()} dp between paragraphs",
                            onDecrease = { viewModel.setParagraphSpacingDp(settings.paragraphSpacingDp - 2f) },
                            onIncrease = { viewModel.setParagraphSpacingDp(settings.paragraphSpacingDp + 2f) },
                            decreaseDescription = "Decrease paragraph spacing",
                            increaseDescription = "Increase paragraph spacing"
                        )
                        SettingsDivider()
                        SettingsStepperRow(
                            title = "Page Margins",
                            subtitle = "${settings.horizontalMarginDp.toInt()} dp side padding",
                            onDecrease = { viewModel.setHorizontalMarginDp(settings.horizontalMarginDp - 2f) },
                            onIncrease = { viewModel.setHorizontalMarginDp(settings.horizontalMarginDp + 2f) },
                            decreaseDescription = "Decrease margins",
                            increaseDescription = "Increase margins"
                        )

                        SettingsDivider()

                        SettingsToggleRow(
                            title = "Show Verse Numbers",
                            subtitle = "Display superscript verse indicators",
                            checked = settings.showVerseNumbers,
                            onCheckedChange = { viewModel.setShowVerseNumbers(it) },
                            testTag = "settings_verse_numbers_toggle"
                        )
                        SettingsDivider()
                        SettingsToggleRow(
                            title = "Show Section Headings",
                            subtitle = "Display passage titles where provided",
                            checked = settings.showSectionHeadings,
                            onCheckedChange = { viewModel.setShowSectionHeadings(it) },
                            testTag = "settings_section_headings_toggle"
                        )
                        SettingsDivider()
                        SettingsToggleRow(
                            title = "Immersive Full-Screen Reading",
                            subtitle = "Hide navigation bar inside the Bible reader",
                            checked = settings.fullScreenReading,
                            onCheckedChange = { viewModel.setFullScreenReading(it) },
                            testTag = "settings_fullscreen_toggle"
                        )
                        SettingsDivider()
                        SettingsToggleRow(
                            title = "Keep Screen Awake",
                            subtitle = "Prevent display timeout during study",
                            checked = settings.keepScreenAwake,
                            onCheckedChange = { viewModel.setKeepScreenAwake(it) },
                            testTag = "settings_keep_awake_toggle"
                        )
                    }
                }
            }

            // 3. Audio Bible (TTS)
            item(key = "settings_audio") {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                    SectionHeader(
                        title = "Audio Bible (Device TTS)",
                        subtitle = "Generated speech synthesis · Works offline"
                    )
                    NeumorphicCard(elevation = OriaElevation.SOFT) {
                        SettingsStepperRow(
                            title = "Playback Speed",
                            subtitle = "${String.format("%.2fx", settings.audioSpeed)} reading pace",
                            onDecrease = { viewModel.setAudioSpeed(settings.audioSpeed - 0.1f) },
                            onIncrease = { viewModel.setAudioSpeed(settings.audioSpeed + 0.1f) },
                            decreaseDescription = "Slower playback speed",
                            increaseDescription = "Faster playback speed"
                        )
                        SettingsDivider()
                        SettingsToggleRow(
                            title = "Verse-by-Verse Playback",
                            subtitle = "Highlight each verse as it is read aloud",
                            checked = settings.audioVerseByVerse,
                            onCheckedChange = { viewModel.setAudioVerseByVerse(it) },
                            testTag = "settings_audio_verse_by_verse_toggle"
                        )
                        SettingsDivider()
                        SettingsToggleRow(
                            title = "Auto-Advance Chapters",
                            subtitle = "Continue seamlessly to the next chapter",
                            checked = settings.audioAutoAdvance,
                            onCheckedChange = { viewModel.setAudioAutoAdvance(it) },
                            testTag = "settings_audio_auto_advance_toggle"
                        )
                        if (audioState.availableVoices.isNotEmpty()) {
                            SettingsDivider()
                            Text(
                                text = "Device Voice",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                audioState.availableVoices.take(8).forEach { voice ->
                                    val selected = audioState.selectedVoiceName == voice.name
                                    Box(
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .neumorphicRaised(
                                                cornerRadius = tokens.radius.pill,
                                                elevation = if (selected) OriaElevation.SOFT else OriaElevation.SUBTLE,
                                                colors = colors,
                                                accentRim = selected
                                            )
                                            .clip(RoundedCornerShape(tokens.radius.pill))
                                            .clickable(role = Role.RadioButton) {
                                                viewModel.selectAudioVoice(voice.name)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = voice.displayName,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (selected) colors.primaryAccent else colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Daily Reminders & Notifications
            item(key = "settings_notifications") {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                    SectionHeader(
                        title = "Daily Reminders & Notifications",
                        subtitle = "Offline Daily Verse & notification channel controls"
                    )
                    NeumorphicCard(elevation = OriaElevation.SOFT) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = if (notificationsAllowed) colors.primaryAccent else colors.textTertiary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (notificationsAllowed) "Notifications Allowed" else "Notifications Disabled",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        if (notificationsAllowed) "Android 13+ notification permission granted" else "Tap Allow to receive daily reminders"
                                    } else {
                                        "Managed via Android notification channel settings"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            if (!notificationsAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                NeumorphicButton(
                                    text = "Allow",
                                    onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    style = NeumorphicButtonStyle.PRIMARY,
                                    testTag = "settings_request_notif_perm_btn"
                                )
                            }
                        }

                        SettingsDivider()

                        SettingsToggleRow(
                            title = "Daily Verse Reminder",
                            subtitle = if (reminderConfig.enabled) "Scheduled daily at ${reminderConfig.formattedTime}" else "Off · Receive one Scripture notification each day",
                            checked = reminderConfig.enabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationsAllowed) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                val updated = reminderConfig.copy(enabled = enable)
                                reminderConfig = updated
                                DailyVerseReminderPrefs.write(context, updated)
                                if (enable) {
                                    ReadingReminderScheduler.scheduleDailyVerse(context, updated.hour, updated.minute)
                                    viewModel.notifyMessage("Daily Verse reminder set for ${updated.formattedTime}")
                                } else {
                                    ReadingReminderScheduler.cancelDailyVerse(context)
                                    viewModel.notifyMessage("Daily Verse reminder turned off")
                                }
                            },
                            testTag = "settings_daily_reminder_toggle"
                        )

                        SettingsDivider()

                        SettingsStepperRow(
                            title = "Reminder Hour",
                            subtitle = "Current time: ${reminderConfig.formattedTime}",
                            onDecrease = {
                                val updated = reminderConfig.copy(hour = (reminderConfig.hour + 23) % 24)
                                reminderConfig = updated
                                DailyVerseReminderPrefs.write(context, updated)
                                if (updated.enabled) ReadingReminderScheduler.scheduleDailyVerse(context, updated.hour, updated.minute)
                            },
                            onIncrease = {
                                val updated = reminderConfig.copy(hour = (reminderConfig.hour + 1) % 24)
                                reminderConfig = updated
                                DailyVerseReminderPrefs.write(context, updated)
                                if (updated.enabled) ReadingReminderScheduler.scheduleDailyVerse(context, updated.hour, updated.minute)
                            },
                            decreaseDescription = "Earlier reminder hour",
                            increaseDescription = "Later reminder hour"
                        )

                        SettingsDivider()

                        SettingsStepperRow(
                            title = "Reminder Minute",
                            subtitle = "15-minute increments · ${reminderConfig.formattedTime}",
                            onDecrease = {
                                val updated = reminderConfig.copy(minute = (reminderConfig.minute + 45) % 60)
                                reminderConfig = updated
                                DailyVerseReminderPrefs.write(context, updated)
                                if (updated.enabled) ReadingReminderScheduler.scheduleDailyVerse(context, updated.hour, updated.minute)
                            },
                            onIncrease = {
                                val updated = reminderConfig.copy(minute = (reminderConfig.minute + 15) % 60)
                                reminderConfig = updated
                                DailyVerseReminderPrefs.write(context, updated)
                                if (updated.enabled) ReadingReminderScheduler.scheduleDailyVerse(context, updated.hour, updated.minute)
                            },
                            decreaseDescription = "Earlier reminder minute",
                            increaseDescription = "Later reminder minute"
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NeumorphicButton(
                                text = "Test Notification",
                                onClick = {
                                    val sent = ReadingReminderScheduler.sendTestNotification(context)
                                    notificationsAllowed = ReadingReminderScheduler.areNotificationsEnabled(context)
                                    if (sent) {
                                        viewModel.notifyMessage("Test Daily Verse notification sent")
                                    } else {
                                        viewModel.notifyMessage("Enable notification permission to preview alerts")
                                    }
                                },
                                style = NeumorphicButtonStyle.SECONDARY,
                                modifier = Modifier.weight(1f),
                                testTag = "settings_test_notification_btn"
                            )
                            NeumorphicButton(
                                text = "Channel Settings",
                                onClick = {
                                    runCatching {
                                        context.startActivity(ReadingReminderScheduler.createChannelSettingsIntent(context))
                                    }.onFailure {
                                        viewModel.notifyMessage("Unable to open system notification settings")
                                    }
                                },
                                style = NeumorphicButtonStyle.SECONDARY,
                                modifier = Modifier.weight(1f),
                                testTag = "settings_channel_settings_btn"
                            )
                        }
                    }
                }
            }

            // 5. Privacy, Security & Backup
            item(key = "settings_privacy") {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                    SectionHeader(
                        title = "Privacy, Security & Backup",
                        subtitle = "Keep your study & prayer journal protected"
                    )
                    NeumorphicCard(elevation = OriaElevation.SOFT) {
                        SettingsToggleRow(
                            title = "Device Privacy Lock",
                            subtitle = "Require fingerprint/PIN & block screenshots",
                            checked = settings.appLockEnabled,
                            onCheckedChange = { enable ->
                                if (enable && !OriaAppLockHelper.isDeviceSecure(context)) {
                                    viewModel.notifyMessage("Set a screen lock (PIN/fingerprint) in Android Settings first.")
                                } else {
                                    viewModel.setAppLockEnabled(enable)
                                }
                            },
                            testTag = "settings_app_lock_toggle"
                        )
                        SettingsDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = colors.primaryAccent
                                )
                                Column {
                                    Text(
                                        text = "App Check Protection",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary
                                    )
                                    val statusText = when {
                                        BuildConfig.DEBUG -> "Debug provider active for development builds"
                                        recaptchaConfigured -> "Release reCAPTCHA verification configured"
                                        else -> "Release reCAPTCHA site key not found"
                                    }
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NeumorphicButton(
                                text = "Export Backup",
                                leadingIcon = Icons.Rounded.Upload,
                                onClick = { exportLauncher.launch("oria_backup.json") },
                                style = NeumorphicButtonStyle.SECONDARY,
                                modifier = Modifier.weight(1f),
                                testTag = "settings_export_backup_btn"
                            )
                            NeumorphicButton(
                                text = "Restore",
                                leadingIcon = Icons.Rounded.Download,
                                onClick = { restoreLauncher.launch(arrayOf("application/json", "text/*")) },
                                style = NeumorphicButtonStyle.SECONDARY,
                                modifier = Modifier.weight(1f),
                                testTag = "settings_restore_backup_btn"
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        NeumorphicButton(
                            text = "Privacy, Permissions & Licenses",
                            leadingIcon = Icons.Rounded.Shield,
                            onClick = { showPrivacySheet = true },
                            style = NeumorphicButtonStyle.SECONDARY,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "settings_privacy_sheet_btn"
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    CloudSyncSettingsCard(
                        repository = viewModel.repository,
                        onMessage = { viewModel.notifyMessage(it) }
                    )
                }
            }

            // 5. Storage & Data
            item(key = "settings_storage") {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                    SectionHeader(
                        title = "Storage & Data",
                        subtitle = "Installed Bible translations are kept intact"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NeumorphicButton(
                                text = "Clear Search",
                                onClick = { confirmClearSearch = true },
                                leadingIcon = Icons.Outlined.DeleteOutline,
                                style = NeumorphicButtonStyle.SECONDARY,
                                modifier = Modifier.weight(1f)
                            )
                            NeumorphicButton(
                                text = "Reset History",
                                onClick = { confirmClearHistory = true },
                                leadingIcon = Icons.Outlined.History,
                                style = NeumorphicButtonStyle.SECONDARY,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (onClearAiHistory != null) {
                            NeumorphicButton(
                                text = "Delete AI Conversation History",
                                onClick = { confirmClearAi = true },
                                leadingIcon = Icons.Outlined.DeleteOutline,
                                style = NeumorphicButtonStyle.SECONDARY,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "settings_clear_ai_btn"
                            )
                        }
                        NeumorphicButton(
                            text = "Delete All Personal Data",
                            onClick = { confirmClearAllData = true },
                            leadingIcon = Icons.Outlined.DeleteOutline,
                            style = NeumorphicButtonStyle.SECONDARY,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "settings_delete_all_btn"
                        )
                    }
                }
            }

            // 6. About ORIA
            item(key = "settings_about") {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                    SectionHeader(title = "About ORIA")
                    NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_oria_logo),
                                contentDescription = "ORIA logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ORIA · Offline Bible Sanctuary",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.primaryAccent
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "66-book Protestant canon stored locally in SQLite with full-text search. Open Shona & Ndebele editions distributed under CC BY-SA 4.0 attribution; KJV, ASV (1901), and WEB are public domain.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }

    if (confirmClearSearch) {
        ConfirmDestructiveModal(
            title = "Clear Search History?",
            subtitle = "Removes your saved offline search terms.",
            confirmLabel = "Clear",
            onDismiss = { confirmClearSearch = false },
            onConfirm = {
                viewModel.clearSearchHistory()
                confirmClearSearch = false
            }
        )
    }

    if (confirmClearHistory) {
        ConfirmDestructiveModal(
            title = "Reset Reading History?",
            subtitle = "Your bookmarks, notes, highlights, and reading plans will remain untouched.",
            confirmLabel = "Reset",
            onDismiss = { confirmClearHistory = false },
            onConfirm = {
                viewModel.clearReadingHistory()
                confirmClearHistory = false
            }
        )
    }

    if (confirmClearAi && onClearAiHistory != null) {
        ConfirmDestructiveModal(
            title = "Delete AI History?",
            subtitle = "Removes all local AI study conversations and responses.",
            confirmLabel = "Delete",
            onDismiss = { confirmClearAi = false },
            onConfirm = {
                onClearAiHistory()
                confirmClearAi = false
            }
        )
    }

    if (confirmClearAllData) {
        ConfirmDestructiveModal(
            title = "Delete All Personal Data?",
            subtitle = "Permanently deletes bookmarks, highlights, notes, memory verses, reading history, plans progress, prayers, sermons, lessons, and AI conversations from this device.",
            confirmLabel = "Delete All",
            onDismiss = { confirmClearAllData = false },
            onConfirm = {
                viewModel.deleteAllLocalStudyData { onClearAllPersonalData?.invoke() }
                confirmClearAllData = false
            }
        )
    }

    if (showPrivacySheet) {
        PrivacySecuritySheet(onDismiss = { showPrivacySheet = false })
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
private fun SettingsDivider() {
    Spacer(modifier = Modifier.height(14.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(OriaTheme.tokens.colors.divider)
    )
    Spacer(modifier = Modifier.height(14.dp))
}

@Composable
private fun SettingsStepperRow(
    title: String,
    subtitle: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    decreaseDescription: String,
    increaseDescription: String
) {
    val colors = OriaTheme.tokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NeumorphicIconButton(
                icon = Icons.Rounded.Remove,
                contentDescription = decreaseDescription,
                onClick = onDecrease
            )
            NeumorphicIconButton(
                icon = Icons.Rounded.Add,
                contentDescription = increaseDescription,
                onClick = onIncrease
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val colors = OriaTheme.tokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
        NeumorphicToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            label = title,
            testTag = testTag
        )
    }
}

@Composable
private fun ConfirmDestructiveModal(
    title: String,
    subtitle: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    NeumorphicModal(
        onDismissRequest = onDismiss,
        title = title,
        subtitle = subtitle
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NeumorphicButton(
                text = "Cancel",
                onClick = onDismiss,
                style = NeumorphicButtonStyle.SECONDARY,
                modifier = Modifier.weight(1f)
            )
            NeumorphicButton(
                text = confirmLabel,
                onClick = onConfirm,
                style = NeumorphicButtonStyle.PRIMARY,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
