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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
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
import com.example.core.components.NeumorphicAccordion
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicDeleteActionSheet
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicTimePickerModal
import com.example.core.components.NeumorphicToggle
import com.example.core.components.RegisterScrollToTop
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
import com.example.domain.audio.ScriptureAudioService
import com.example.domain.plans.DailyVerseReminderPrefs
import com.example.domain.plans.ReadingReminderScheduler
import com.example.ui.OriaViewModel
import com.example.ui.bible.TranslationLibrarySheet
import com.example.ui.bible.VoiceSelectorModal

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
    var showVoiceSelector by remember { mutableStateOf(false) }
    var showPrivacySheet by remember { mutableStateOf(false) }
    var initialLegalTab by remember { mutableStateOf(LegalDocumentType.PRIVACY) }
    var showReminderTimePicker by remember { mutableStateOf(false) }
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

    val settingsListState = rememberLazyListState()
    RegisterScrollToTop(settingsListState)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = settingsListState,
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
                NeumorphicAccordion(
                    title = "Appearance",
                    subtitle = "${settings.themeMode.displayName} theme",
                    initiallyExpanded = true,
                    testTag = "settings_accordion_appearance"
                ) {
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
                NeumorphicAccordion(
                    title = "Reading Experience",
                    subtitle = "${settings.readerFont.displayName} · ${(settings.fontScale * 100).toInt()}% · ${settings.defaultTranslation}",
                    initiallyExpanded = false,
                    testTag = "settings_accordion_reading"
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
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
                NeumorphicAccordion(
                    title = "Audio Bible (Device TTS)",
                    subtitle = "${String.format("%.2fx", settings.audioSpeed)} pace · Offline voice synthesis",
                    initiallyExpanded = false,
                    testTag = "settings_accordion_audio"
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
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
                        SettingsDivider()
                        val activePersona = remember(audioState.activePersonaId) {
                            ScriptureAudioService.NARRATOR_PERSONAS.firstOrNull { it.id == audioState.activePersonaId }
                        }
                        val activeVoice = remember(audioState.availableVoices, audioState.selectedVoiceName) {
                            audioState.availableVoices.firstOrNull { it.name == audioState.selectedVoiceName }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 60.dp)
                                .neumorphicRaised(
                                    cornerRadius = tokens.radius.lg,
                                    elevation = OriaElevation.SUBTLE,
                                    colors = colors,
                                    accentRim = true
                                )
                                .clip(RoundedCornerShape(tokens.radius.lg))
                                .clickable(role = Role.Button) { showVoiceSelector = true }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("settings_open_voice_selector_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.primaryAccentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Narrator Persona & Voice",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(activePersona?.name ?: "Custom Voice")
                                        if (activeVoice != null) append(" · ${activeVoice.displayName}")
                                        append(" · ${String.format("%.2fx", audioState.pitch)} pitch")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open voice selector",
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // 4. Daily Reminders & Notifications
            item(key = "settings_notifications") {
                NeumorphicAccordion(
                    title = "Daily Reminders & Notifications",
                    subtitle = if (reminderConfig.enabled) "Daily at ${reminderConfig.formattedTime}" else "Off · Tap to configure",
                    initiallyExpanded = false,
                    testTag = "settings_accordion_notifications"
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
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

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .clip(RoundedCornerShape(tokens.radius.md))
                                .clickable(role = Role.Button) { showReminderTimePicker = true }
                                .padding(vertical = 6.dp)
                                .testTag("settings_reminder_time_picker_row"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = colors.primaryAccent
                                )
                                Column {
                                    Text(
                                        text = "Reminder Time",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Tap to choose exact hour & minute",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                            Text(
                                text = reminderConfig.formattedTime,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.primaryAccent
                            )
                        }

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
                NeumorphicAccordion(
                    title = "Privacy, Security & Backup",
                    subtitle = if (settings.appLockEnabled) "Privacy Lock on · Backup & Sync" else "App Lock, Cloud Sync & JSON backup",
                    initiallyExpanded = false,
                    testTag = "settings_accordion_privacy"
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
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
                            text = "Privacy, Terms, Security & Licenses",
                            leadingIcon = Icons.Rounded.Shield,
                            onClick = {
                                initialLegalTab = LegalDocumentType.PRIVACY
                                showPrivacySheet = true
                            },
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

            // 6. Storage & Data
            item(key = "settings_storage") {
                NeumorphicAccordion(
                    title = "Storage & Data",
                    subtitle = "Clear caches or personal study data",
                    initiallyExpanded = false,
                    testTag = "settings_accordion_storage"
                ) {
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

            // 7. About ORIA
            item(key = "settings_about") {
                NeumorphicAccordion(
                    title = "About ORIA",
                    subtitle = "v${BuildConfig.VERSION_NAME} · Offline Bible Sanctuary",
                    initiallyExpanded = false,
                    testTag = "settings_accordion_about"
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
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
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                LegalDocumentType.PRIVACY to "Privacy Policy",
                                LegalDocumentType.TERMS to "Terms of Service",
                                LegalDocumentType.LICENSES to "Licenses",
                                LegalDocumentType.SECURITY to "Data Safety",
                                LegalDocumentType.AI_NOTICE to "AI Notice",
                                LegalDocumentType.ABOUT to "About App"
                            ).forEach { (tab, label) ->
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .neumorphicRaised(
                                            cornerRadius = tokens.radius.pill,
                                            elevation = OriaElevation.SUBTLE,
                                            colors = colors
                                        )
                                        .clip(RoundedCornerShape(tokens.radius.pill))
                                        .clickable(role = Role.Button) {
                                            initialLegalTab = tab
                                            showPrivacySheet = true
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("settings_legal_${tab.name.lowercase()}_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.primaryAccent
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        DeveloperSupportCard(onNotify = { viewModel.notifyMessage(it) })
                    }
                }
            }
        }
    }

    if (showReminderTimePicker) {
        NeumorphicTimePickerModal(
            title = "Daily Verse Reminder Time",
            initialHour = reminderConfig.hour,
            initialMinute = reminderConfig.minute,
            onDismiss = { showReminderTimePicker = false },
            onConfirm = { h, m ->
                val updated = reminderConfig.copy(hour = h, minute = m)
                reminderConfig = updated
                DailyVerseReminderPrefs.write(context, updated)
                if (updated.enabled) {
                    ReadingReminderScheduler.scheduleDailyVerse(context, updated.hour, updated.minute)
                    viewModel.notifyMessage("Daily Verse reminder updated to ${updated.formattedTime}")
                } else {
                    viewModel.notifyMessage("Preferred reminder time saved (${updated.formattedTime})")
                }
                showReminderTimePicker = false
            }
        )
    }

    if (confirmClearSearch) {
        NeumorphicDeleteActionSheet(
            title = "Clear search history?",
            message = "Removes your saved offline search terms.",
            confirmLabel = "Clear History",
            onDismiss = { confirmClearSearch = false },
            onConfirm = {
                viewModel.clearSearchHistory()
                confirmClearSearch = false
            }
        )
    }

    if (confirmClearHistory) {
        NeumorphicDeleteActionSheet(
            title = "Reset reading history?",
            message = "Your bookmarks, notes, highlights, and reading plans will remain untouched.",
            confirmLabel = "Reset History",
            onDismiss = { confirmClearHistory = false },
            onConfirm = {
                viewModel.clearReadingHistory()
                confirmClearHistory = false
            }
        )
    }

    if (confirmClearAi && onClearAiHistory != null) {
        NeumorphicDeleteActionSheet(
            title = "Delete AI history?",
            message = "Removes all local AI study conversations and responses.",
            confirmLabel = "Delete AI History",
            onDismiss = { confirmClearAi = false },
            onConfirm = {
                onClearAiHistory()
                confirmClearAi = false
            }
        )
    }

    if (confirmClearAllData) {
        NeumorphicDeleteActionSheet(
            title = "Delete all personal data?",
            message = "Permanently deletes bookmarks, highlights, notes, memory verses, reading history, plans progress, prayers, sermons, lessons, and AI conversations from this device.",
            confirmLabel = "Delete All Data",
            onDismiss = { confirmClearAllData = false },
            onConfirm = {
                viewModel.deleteAllLocalStudyData { onClearAllPersonalData?.invoke() }
                confirmClearAllData = false
            }
        )
    }

    if (showPrivacySheet) {
        PrivacySecuritySheet(
            initialTab = initialLegalTab,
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

    if (showVoiceSelector) {
        VoiceSelectorModal(
            audioState = audioState,
            onDismiss = { showVoiceSelector = false },
            onSelectPersona = { viewModel.applyNarratorPersona(it) },
            onSetPitch = { viewModel.setAudioPitch(it) },
            onSelectVoice = { viewModel.selectAudioVoice(it) },
            onPreviewVoice = { viewModel.previewAudioVoice(it) },
            onPreviewCurrent = { viewModel.previewCurrentAudioVoice() }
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
