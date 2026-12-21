package com.example.ui.bible

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.components.ErrorState
import com.example.core.components.HideTabBarWhile
import com.example.core.components.LoadingState
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.LocalTabRetapCoordinator
import com.example.core.components.NeumorphicTooltipIconButton
import com.example.core.components.RegisterScrollToTop
import com.example.core.components.TabRetapCoordinator
import com.example.core.components.TabRetapEffect
import com.example.core.components.VerseTile
import com.example.core.components.rememberOriaClipboardCopy
import com.example.core.designsystem.HighlightSwatch
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.data.local.VerseEntity
import com.example.domain.ai.AiContextPassage
import com.example.domain.ai.AiLaunchRequest
import com.example.domain.ai.AiStudyMode
import com.example.domain.ai.AiWorkspaceTab
import com.example.domain.audio.ScriptureAudioService
import com.example.domain.audio.VoiceNavCommand
import com.example.domain.audio.VoiceNavigationParser
import com.example.domain.reference.BookIntroductionsData
import com.example.ui.OriaViewModel
import com.example.ui.study.StudyTab
import kotlin.math.abs

@Composable
fun BibleScreen(
    viewModel: OriaViewModel,
    reTapSignal: Int = 0,
    onAskAiWithPrompt: (String) -> Unit,
    onLaunchAiStudy: ((AiLaunchRequest) -> Unit)? = null,
    onOpenStudyTab: ((Int) -> Unit)? = null,
    bottomPadding: PaddingValues = PaddingValues(bottom = 112.dp)
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val context = LocalContext.current
    val copyToClipboard = rememberOriaClipboardCopy("ORIA Scripture")

    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val translations by viewModel.translations.collectAsStateWithLifecycle()
    val installedTranslations by viewModel.installedTranslations.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val bookmarkFolders by viewModel.bookmarkFolders.collectAsStateWithLifecycle()
    val favourites by viewModel.favourites.collectAsStateWithLifecycle()
    val highlights by viewModel.highlights.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val importProgress by viewModel.importProgress.collectAsStateWithLifecycle()
    val seedingProgress by viewModel.seedingProgress.collectAsStateWithLifecycle()
    val importError by viewModel.importError.collectAsStateWithLifecycle()
    val integrityReports by viewModel.integrityReports.collectAsStateWithLifecycle()
    val comparisonState by viewModel.comparisonState.collectAsStateWithLifecycle()
    val crossRefState by viewModel.crossRefState.collectAsStateWithLifecycle()

    var showBookPicker by remember { mutableStateOf(false) }
    var showTranslationSheet by remember { mutableStateOf(false) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showCompareSheet by remember { mutableStateOf(false) }
    var showCrossRefSheet by remember { mutableStateOf(false) }
    var showAudioSheet by remember { mutableStateOf(false) }
    var showVoiceSelectorSheet by remember { mutableStateOf(false) }
    var showBookIntroSheet by remember { mutableStateOf(false) }
    var shareCardTarget by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var bookmarkModalTarget by remember { mutableStateOf<List<VerseEntity>?>(null) }
    var bookmarkModalType by remember { mutableStateOf("VERSE") }
    var selectedVerse by remember { mutableStateOf<VerseEntity?>(null) }
    var noteDialogTarget by remember { mutableStateOf<List<VerseEntity>?>(null) }
    var multiSelectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val voiceNavLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val transcript = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            .orEmpty()
        when (val cmd = VoiceNavigationParser.parse(transcript)) {
            is VoiceNavCommand.OpenPassage -> {
                viewModel.loadChapterByUsfm(
                    translationCode = settings.defaultTranslation,
                    usfmCode = cmd.usfmCode,
                    chapterNumber = cmd.chapter,
                    targetVerse = cmd.verse,
                    recordHistory = true
                )
                viewModel.notifyMessage("Opened ${cmd.usfmCode} ${cmd.chapter}:${cmd.verse}")
            }
            is VoiceNavCommand.SearchScripture -> {
                viewModel.updateSearchQuery(cmd.query)
                if (onOpenStudyTab != null) {
                    onOpenStudyTab(StudyTab.SEARCH.ordinal)
                } else {
                    viewModel.notifyMessage("Search queued: ${cmd.query}")
                }
            }
            VoiceNavCommand.ReadAloud -> viewModel.playChapterAudio()
            VoiceNavCommand.StopAudio -> viewModel.stopAudio()
            VoiceNavCommand.OpenMemory -> {
                if (onOpenStudyTab != null) onOpenStudyTab(StudyTab.MEMORY.ordinal)
                else viewModel.notifyMessage("Open Study → Memory to practice verses")
            }
            VoiceNavCommand.OpenWorldExplorer -> {
                if (onOpenStudyTab != null) onOpenStudyTab(StudyTab.WORLD.ordinal)
                else viewModel.notifyMessage("Open Study → World to explore timeline & journeys")
            }
            is VoiceNavCommand.Unrecognized -> {
                viewModel.notifyMessage(
                    if (cmd.rawText.isBlank()) "No speech detected."
                    else "Didn't recognize \"${cmd.rawText}\". Try \"Go to John 3 verse 16\" or \"Read aloud\"."
                )
            }
        }
    }

    val listState = rememberLazyListState()
    val retapCoordinator = remember { TabRetapCoordinator() }
    androidx.compose.runtime.CompositionLocalProvider(
        LocalTabRetapCoordinator provides retapCoordinator
    ) {
        RegisterScrollToTop(listState)
    }
    TabRetapEffect(
        reTapSignal = reTapSignal,
        coordinator = retapCoordinator,
        onResetToFirstScreen = {
            val hadOverlay = showBookPicker || showTranslationSheet || showAppearanceSheet ||
                showCompareSheet || showCrossRefSheet || showAudioSheet || showVoiceSelectorSheet ||
                showBookIntroSheet || shareCardTarget != null || bookmarkModalTarget != null ||
                selectedVerse != null || noteDialogTarget != null || multiSelectedIds.isNotEmpty()
            if (hadOverlay) {
                showBookPicker = false
                showTranslationSheet = false
                showAppearanceSheet = false
                showCompareSheet = false
                showCrossRefSheet = false
                showAudioSheet = false
                showVoiceSelectorSheet = false
                showBookIntroSheet = false
                shareCardTarget = null
                bookmarkModalTarget = null
                selectedVerse = null
                noteDialogTarget = null
                multiSelectedIds = emptySet()
            } else {
                showBookPicker = true
            }
        }
    )

    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.verseId }.toSet() }
    val favouriteIds = remember(favourites) { favourites.map { it.verseId }.toSet() }
    val highlightMap = remember(highlights) { highlights.associate { it.verseId to it.colorKey } }
    val customHighlightMap = remember(highlights) {
        highlights.mapNotNull { h -> h.customColorHex?.let { h.verseId to it } }.toMap()
    }
    val noteVerseIds = remember(notes) { notes.mapNotNull { it.verseId }.toSet() }

    val isMultiSelectActive = multiSelectedIds.isNotEmpty()
    HideTabBarWhile(
        isMultiSelectActive ||
            noteDialogTarget != null ||
            bookmarkModalTarget != null ||
            shareCardTarget != null ||
            showBookPicker ||
            showTranslationSheet ||
            showCompareSheet ||
            showAppearanceSheet ||
            showCrossRefSheet ||
            showAudioSheet ||
            showVoiceSelectorSheet ||
            showBookIntroSheet
    )
    BackHandler(enabled = isMultiSelectActive) {
        multiSelectedIds = emptySet()
    }
    BackHandler(enabled = settings.fullScreenReading && !isMultiSelectActive) {
        viewModel.setFullScreenReading(false)
    }
    val multiSelectedVerses = remember(readerState.verses, multiSelectedIds) {
        readerState.verses.filter { it.id in multiSelectedIds }.sortedBy { it.verseNumber }
    }

    // Track genuine reading session duration for Reading Insights
    val activeBookForTimer = readerState.currentBook
    val activeChapterForTimer = readerState.currentChapter?.chapterNumber
    DisposableEffect(activeBookForTimer?.id, activeChapterForTimer) {
        val enteredAt = System.currentTimeMillis()
        onDispose {
            val book = activeBookForTimer
            val ch = activeChapterForTimer
            if (book != null && ch != null) {
                val secs = ((System.currentTimeMillis() - enteredAt) / 1000L).toInt()
                if (secs >= 3) {
                    viewModel.recordReadingSession(book, ch, enteredAt, secs)
                }
            }
        }
    }

    // Clear multi-selection when switching chapters or translations
    LaunchedEffect(readerState.currentBook?.id, readerState.currentChapter?.chapterNumber) {
        multiSelectedIds = emptySet()
    }

    // Auto-scroll to requested verse after jump from verse picker or cross-references
    LaunchedEffect(readerState.scrollToVerseNumber, readerState.verses) {
        val target = readerState.scrollToVerseNumber ?: return@LaunchedEffect
        val idx = readerState.verses.indexOfFirst { it.verseNumber == target }
        if (idx >= 0) {
            listState.animateScrollToItem(idx + 1) // +1 for chapter editorial header
            viewModel.consumeScrollToVerse()
        }
    }

    // Ebook-style read-along: smoothly follow the currently spoken verse while reading aloud
    LaunchedEffect(audioState.activeVerseNumber, audioState.activeTitle, audioState.isSpeaking) {
        val spokenVerse = audioState.activeVerseNumber ?: return@LaunchedEffect
        if (!audioState.isSpeaking) return@LaunchedEffect
        val currentBook = readerState.currentBook ?: return@LaunchedEffect
        val currentChapter = readerState.currentChapter ?: return@LaunchedEffect
        val activeChapterTitle = "${currentBook.name} ${currentChapter.chapterNumber}"
        if (audioState.activeTitle == activeChapterTitle) {
            val idx = readerState.verses.indexOfFirst { it.verseNumber == spokenVerse }
            if (idx >= 0) {
                listState.animateScrollToItem((idx + 1).coerceAtLeast(0))
            }
        }
    }

    fun formatVerseSelection(verses: List<VerseEntity>): String {
        if (verses.isEmpty()) return ""
        val first = verses.first()
        val last = verses.last()
        val ref = if (verses.size == 1) {
            "${first.bookName} ${first.chapterNumber}:${first.verseNumber}"
        } else {
            "${first.bookName} ${first.chapterNumber}:${first.verseNumber}-${last.verseNumber}"
        }
        val body = verses.joinToString(" ") {
            if (it.isOmittedInEdition || it.text.isBlank()) "[omitted]" else it.text
        }
        return "\"$body\" — $ref (${first.translationCode})"
    }

    fun shareText(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Scripture"))
    }

    val currentChapterTitle = "${readerState.currentBook?.name.orEmpty()} ${readerState.currentChapter?.chapterNumber ?: ""}".trim()
    val isChapterPlaying = (audioState.isSpeaking || audioState.isPaused) &&
        audioState.activeTitle == currentChapterTitle &&
        !audioState.isLocalFilePlayback

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = tokens.dimensions.maxContentWidth)
                .statusBarsPadding()
        ) {
            // Top Neumorphic Reader Bar (hidden in full-screen reading mode)
            AnimatedVisibility(visible = !settings.fullScreenReading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.spacing.screenHorizontal, vertical = tokens.spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Book & Chapter Selector Pill
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("bible_book_selector_btn")
                            .neumorphicRaised(cornerRadius = tokens.radius.pill, elevation = OriaElevation.SUBTLE, colors = colors)
                            .clip(RoundedCornerShape(tokens.radius.pill))
                            .clickable(role = Role.Button) { showBookPicker = true }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (readerState.currentBook != null && readerState.currentChapter != null) {
                                "${readerState.currentBook?.name} ${readerState.currentChapter?.chapterNumber}"
                            } else {
                                "Select Passage"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = "Choose book, chapter, and verse",
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Translation Library Pill
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
                            .testTag("bible_translation_btn")
                            .neumorphicRaised(cornerRadius = tokens.radius.pill, elevation = OriaElevation.SUBTLE, colors = colors)
                            .clip(RoundedCornerShape(tokens.radius.pill))
                            .clickable(role = Role.Button) { showTranslationSheet = true }
                            .padding(horizontal = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = readerState.translationCode,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent
                        )
                    }

                    // Reading Studio (Typography & Themes)
                    NeumorphicIconButton(
                        icon = Icons.Rounded.FormatSize,
                        contentDescription = "Reading customization studio",
                        onClick = { showAppearanceSheet = true },
                        testTag = "bible_font_btn"
                    )

                    // Audio Bible Sheet Trigger
                    NeumorphicIconButton(
                        icon = if (audioState.isSpeaking) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (audioState.isSpeaking) "Audio Bible playing — open controls" else "Open Audio Bible player",
                        active = audioState.isSpeaking || audioState.isPaused,
                        onClick = { showAudioSheet = true },
                        testTag = "bible_audio_btn"
                    )
                }
            }

            // Synchronized Read-Along Progress & Quick Control Bar
            val activeChapterTitle = "${readerState.currentBook?.name.orEmpty()} ${readerState.currentChapter?.chapterNumber ?: ""}".trim()
            val isCurrentChapterAudioActive = (audioState.isSpeaking || audioState.isPaused) &&
                audioState.activeTitle == activeChapterTitle &&
                !audioState.isLocalFilePlayback
            val readAlongProgressTarget = remember(audioState.queueIndex, audioState.queueSize, audioState.isSpeaking) {
                if (audioState.queueSize > 0) {
                    ((audioState.queueIndex + 1).toFloat() / audioState.queueSize.toFloat()).coerceIn(0f, 1f)
                } else 0f
            }
            val animatedReadAlongProgress by animateFloatAsState(
                targetValue = readAlongProgressTarget,
                animationSpec = tween(durationMillis = 360),
                label = "read_along_progress"
            )
            val activePersonaName = remember(audioState.activePersonaId) {
                ScriptureAudioService.NARRATOR_PERSONAS.firstOrNull { it.id == audioState.activePersonaId }?.name
                    ?: "Custom Voice"
            }

            AnimatedVisibility(
                visible = isCurrentChapterAudioActive,
                enter = fadeIn(tween(200)) + slideInVertically { -it / 2 },
                exit = fadeOut(tween(180)) + slideOutVertically { -it / 2 }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = tokens.spacing.screenHorizontal, vertical = 6.dp)
                        .neumorphicRaised(
                            cornerRadius = tokens.radius.lg,
                            elevation = OriaElevation.SOFT,
                            colors = colors,
                            customSurface = colors.surfaceElevated,
                            accentRim = true
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.primaryAccentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = activePersonaName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val trackerSubtitle = buildString {
                                if (audioState.activeVerseNumber != null) {
                                    append("Verse ${audioState.activeVerseNumber}")
                                    if (audioState.queueSize > 0) append(" · ${audioState.queueIndex + 1}/${audioState.queueSize}")
                                } else {
                                    append(if (audioState.isPaused) "Paused" else "Reading chapter")
                                }
                                append(" · ${String.format("%.2fx", audioState.pitch)} pitch")
                            }
                            Text(
                                text = trackerSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        NeumorphicIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Stop read-along",
                            onClick = { viewModel.stopAudio() },
                            size = 48.dp,
                            elevation = OriaElevation.SUBTLE,
                            testTag = "read_along_stop_btn"
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedReadAlongProgress },
                        color = colors.primaryAccent,
                        trackColor = colors.divider,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NeumorphicIconButton(
                                icon = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous verse",
                                onClick = { viewModel.skipAudioPrev() },
                                size = 48.dp,
                                elevation = OriaElevation.SUBTLE,
                                testTag = "read_along_prev_btn"
                            )
                            NeumorphicIconButton(
                                icon = if (audioState.isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (audioState.isSpeaking) "Pause read-along" else "Resume read-along",
                                active = audioState.isSpeaking,
                                onClick = {
                                    if (audioState.isSpeaking) viewModel.pauseAudio() else viewModel.resumeAudio()
                                },
                                size = 48.dp,
                                elevation = OriaElevation.SUBTLE,
                                testTag = "read_along_play_pause_btn"
                            )
                            NeumorphicIconButton(
                                icon = Icons.Rounded.SkipNext,
                                contentDescription = "Next verse",
                                onClick = { viewModel.skipAudioNext() },
                                size = 48.dp,
                                elevation = OriaElevation.SUBTLE,
                                testTag = "read_along_next_btn"
                            )
                        }
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .neumorphicRaised(
                                    cornerRadius = tokens.radius.pill,
                                    elevation = OriaElevation.SUBTLE,
                                    colors = colors,
                                    accentRim = true
                                )
                                .clip(RoundedCornerShape(tokens.radius.pill))
                                .clickable(role = Role.Button) { showVoiceSelectorSheet = true }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("read_along_voice_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = "Choose narrator voice and pitch",
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Voices",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.primaryAccent,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Swipeable Reader Body
            val density = LocalDensity.current
            val swipeThresholdPx = remember(density) { with(density) { 72.dp.toPx() } }
            var totalDragX by remember { mutableFloatStateOf(0f) }
            val activeBookIntro = remember(readerState.currentBook?.usfmCode) {
                readerState.currentBook?.usfmCode?.let { BookIntroductionsData.byUsfm[it.uppercase()] }
            }
            AnimatedContent(
                targetState = Triple(
                    readerState.isLoading,
                    readerState.errorMessage,
                    "${readerState.currentBook?.id}_${readerState.currentChapter?.chapterNumber}"
                ),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "chapter_transition",
                modifier = Modifier
                    .weight(1f)
                    .pointerInput(readerState.currentBook?.id, readerState.currentChapter?.chapterNumber, swipeThresholdPx) {
                        detectHorizontalDragGestures(
                            onDragStart = { totalDragX = 0f },
                            onDragEnd = {
                                if (abs(totalDragX) > swipeThresholdPx) {
                                    viewModel.navigateAdjacentChapter(forward = totalDragX < 0f)
                                }
                                totalDragX = 0f
                            },
                            onDragCancel = { totalDragX = 0f },
                            onHorizontalDrag = { _, dragAmount ->
                                totalDragX += dragAmount
                            }
                        )
                    }
            ) { (loading, error, _) ->
                when {
                    loading -> {
                        val activeProg = seedingProgress ?: importProgress
                        if (activeProg != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 28.dp, vertical = 64.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Preparing ${activeProg.translationCode} Offline Bible",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = activeProg.stage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                LinearProgressIndicator(
                                    progress = { activeProg.fraction },
                                    color = colors.primaryAccent,
                                    trackColor = colors.divider,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                                Text(
                                    text = "${activeProg.booksCompleted} of ${activeProg.totalBooks} books indexed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textTertiary
                                )
                            }
                        } else {
                            LoadingState(message = "Opening Scripture offline...")
                        }
                    }
                    error != null -> Box(modifier = Modifier.padding(tokens.spacing.screenHorizontal)) {
                        ErrorState(
                            message = error,
                            onRetry = {
                                viewModel.loadChapterByUsfm(
                                    translationCode = readerState.translationCode,
                                    usfmCode = readerState.currentBook?.usfmCode ?: "PSA",
                                    chapterNumber = readerState.currentChapter?.chapterNumber ?: 23
                                )
                            }
                        )
                    }
                    else -> {
                        val effectiveBottomPadding = if (isMultiSelectActive) {
                            bottomPadding.calculateBottomPadding() + 72.dp
                        } else if (settings.fullScreenReading) {
                            88.dp
                        } else {
                            bottomPadding.calculateBottomPadding()
                        }

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = settings.horizontalMarginDp.dp,
                                end = settings.horizontalMarginDp.dp,
                                top = tokens.spacing.sm,
                                bottom = effectiveBottomPadding
                            ),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            // Chapter Editorial Header
                            item(key = "chapter_header") {
                                val chapterTitle = "${readerState.currentBook?.name.orEmpty()} ${readerState.currentChapter?.chapterNumber ?: ""}".trim()
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = tokens.spacing.md),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${readerState.currentBook?.category.orEmpty()} · ${readerState.translationCode}".uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                                        color = colors.primaryAccent,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = chapterTitle,
                                        style = if (chapterTitle.length > 16) {
                                            MaterialTheme.typography.headlineLarge
                                        } else {
                                            MaterialTheme.typography.displayMedium
                                        },
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    val firstSummary = readerState.currentChapter?.summary
                                    if (!firstSummary.isNullOrBlank() && settings.showSectionHeadings) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = firstSummary,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                            color = colors.textSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (activeBookIntro != null) {
                                            NeumorphicTooltipIconButton(
                                                icon = Icons.AutoMirrored.Outlined.MenuBook,
                                                tooltipText = "Book introduction & overview",
                                                onClick = { showBookIntroSheet = true },
                                                elevation = OriaElevation.SUBTLE,
                                                testTag = "bible_book_intro_btn"
                                            )
                                        }
                                        NeumorphicTooltipIconButton(
                                            icon = Icons.AutoMirrored.Rounded.CompareArrows,
                                            tooltipText = "Compare translations side by side",
                                            onClick = {
                                                viewModel.loadComparison()
                                                showCompareSheet = true
                                            },
                                            elevation = OriaElevation.SUBTLE,
                                            testTag = "bible_compare_btn"
                                        )
                                        NeumorphicTooltipIconButton(
                                            icon = Icons.Outlined.BookmarkAdd,
                                            tooltipText = "Bookmark this chapter",
                                            onClick = {
                                                val first = readerState.verses.firstOrNull()
                                                if (first != null) {
                                                    bookmarkModalType = "CHAPTER"
                                                    bookmarkModalTarget = readerState.verses
                                                }
                                            },
                                            elevation = OriaElevation.SUBTLE,
                                            testTag = "bible_bookmark_chapter_btn"
                                        )
                                        NeumorphicTooltipIconButton(
                                            icon = if (isChapterPlaying) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                                            tooltipText = "Listen to chapter (Ebook Audio)",
                                            active = isChapterPlaying,
                                            onClick = { showAudioSheet = true },
                                            elevation = OriaElevation.SUBTLE,
                                            testTag = "bible_header_audio_btn"
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(56.dp)
                                            .height(1.5.dp)
                                            .background(colors.primaryAccent.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                                    )
                                }
                            }

                            // Verses
                            items(readerState.verses, key = { it.id }) { verse ->
                                val isSingleSelected = selectedVerse?.id == verse.id
                                val isMultiPicked = verse.id in multiSelectedIds
                                    val isVerseBeingSpoken = (audioState.isSpeaking || audioState.isPaused) && (
                                        audioState.activeLabel == "VERSE_${verse.id}" ||
                                            (audioState.activeVerseNumber == verse.verseNumber && audioState.activeTitle == "${verse.bookName} ${verse.chapterNumber}")
                                    )
                                    val spokenWordRange = if (isVerseBeingSpoken && audioState.spokenRangeStart >= 0 && audioState.spokenRangeEnd > audioState.spokenRangeStart) {
                                        audioState.spokenRangeStart until audioState.spokenRangeEnd
                                    } else {
                                        null
                                    }
                                    VerseTile(
                                    verseNumber = verse.verseNumber,
                                    text = verse.text,
                                    fontScale = settings.fontScale,
                                    showVerseNumber = settings.showVerseNumbers,
                                    readerFont = settings.readerFont,
                                    lineSpacingMultiplier = settings.lineSpacingMultiplier,
                                    isParagraphStart = verse.isParagraphStart,
                                    paragraphSpacingDp = settings.paragraphSpacingDp,
                                    isPoetry = verse.isPoetry,
                                    isOmittedInEdition = verse.isOmittedInEdition,
                                    sectionHeading = verse.heading,
                                    showSectionHeadings = settings.showSectionHeadings,
                                    highlightColorKey = highlightMap[verse.id],
                                    customHighlightColorHex = customHighlightMap[verse.id],
                                    isBookmarked = verse.id in bookmarkedIds,
                                    isFavourite = verse.id in favouriteIds,
                                    hasNote = verse.id in noteVerseIds,
                                    isSelected = isSingleSelected || isMultiPicked,
                                    isMultiSelectActive = isMultiSelectActive,
                                    isBeingSpoken = isVerseBeingSpoken,
                                    spokenRange = spokenWordRange,
                                    dimForAudioFocus = isCurrentChapterAudioActive && audioState.isSpeaking && !isVerseBeingSpoken,
                                    onLongClick = {
                                        multiSelectedIds = if (isMultiPicked) {
                                            multiSelectedIds - verse.id
                                        } else {
                                            multiSelectedIds + verse.id
                                        }
                                    },
                                    onClick = {
                                        if (isMultiSelectActive) {
                                            multiSelectedIds = if (isMultiPicked) {
                                                multiSelectedIds - verse.id
                                            } else {
                                                multiSelectedIds + verse.id
                                            }
                                        } else {
                                            selectedVerse = verse
                                        }
                                    }
                                )
                            }

                            // Chapter Navigation Footer
                            item(key = "chapter_nav_footer") {
                                Spacer(modifier = Modifier.height(tokens.spacing.lg))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    NeumorphicButton(
                                        text = "Previous",
                                        onClick = { viewModel.navigateAdjacentChapter(forward = false) },
                                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                                        style = NeumorphicButtonStyle.SECONDARY,
                                        testTag = "bible_prev_chapter_btn"
                                    )
                                    NeumorphicButton(
                                        text = "Next",
                                        onClick = { viewModel.navigateAdjacentChapter(forward = true) },
                                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                                        style = NeumorphicButtonStyle.SECONDARY,
                                        testTag = "bible_next_chapter_btn"
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Swipe left or right between chapters · Tap a verse for actions · Long-press to select multiple.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textTertiary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Subtle Floating Exit Full Screen Pill
        AnimatedVisibility(
            visible = settings.fullScreenReading,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 18.dp),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("bible_exit_fullscreen_btn")
                    .neumorphicRaised(cornerRadius = tokens.radius.pill, elevation = OriaElevation.FLOATING, colors = colors, accentRim = true)
                    .clip(RoundedCornerShape(tokens.radius.pill))
                    .clickable(role = Role.Button) { viewModel.setFullScreenReading(false) }
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FullscreenExit,
                    contentDescription = null,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Exit Full Screen",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
            }
        }

        // Multi-Verse Selection Floating Action Bar
        AnimatedVisibility(
            visible = isMultiSelectActive,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (settings.fullScreenReading) 84.dp else 18.dp
                ),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = tokens.dimensions.maxContentWidth)
                    .neumorphicRaised(
                        cornerRadius = tokens.radius.xl,
                        elevation = OriaElevation.FLOATING,
                        colors = colors,
                        customSurface = colors.surfaceElevated,
                        accentRim = true
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${multiSelectedVerses.size} ${if (multiSelectedVerses.size == 1) "verse" else "verses"} selected",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                    NeumorphicIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Clear selection",
                        onClick = { multiSelectedIds = emptySet() },
                        elevation = OriaElevation.NONE
                    )
                }

                // Highlight swatches for range
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HighlightSwatch.entries.forEach { swatch ->
                        val swColor = colors.highlightColorFor(swatch.key) ?: colors.primaryAccentSoft
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(swColor)
                                .border(1.dp, colors.divider, CircleShape)
                                .clickable(role = Role.Button) {
                                    viewModel.setHighlights(multiSelectedVerses, swatch.key)
                                    multiSelectedIds = emptySet()
                                }
                        )
                    }
                    NeumorphicIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Clear highlight on selection",
                        onClick = {
                            viewModel.setHighlights(multiSelectedVerses, null)
                            multiSelectedIds = emptySet()
                        },
                        elevation = OriaElevation.NONE
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        NeumorphicIconButton(
                            icon = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy selected verses",
                            onClick = {
                                copyToClipboard(formatVerseSelection(multiSelectedVerses))
                                viewModel.notifyMessage("Copied ${multiSelectedVerses.size} verses")
                                multiSelectedIds = emptySet()
                            }
                        )
                    }
                    item {
                        NeumorphicIconButton(
                            icon = Icons.Outlined.Share,
                            contentDescription = "Share selected verses",
                            onClick = {
                                shareText(formatVerseSelection(multiSelectedVerses))
                                multiSelectedIds = emptySet()
                            }
                        )
                    }
                    item {
                        NeumorphicIconButton(
                            icon = Icons.Outlined.Image,
                            contentDescription = "Share image card for selection",
                            onClick = {
                                val first = multiSelectedVerses.first()
                                val last = multiSelectedVerses.last()
                                val ref = if (multiSelectedVerses.size == 1) {
                                    "${first.bookName} ${first.chapterNumber}:${first.verseNumber}"
                                } else {
                                    "${first.bookName} ${first.chapterNumber}:${first.verseNumber}-${last.verseNumber}"
                                }
                                val body = multiSelectedVerses.joinToString(" ") { it.text }
                                shareCardTarget = Triple(body, ref, first.translationCode)
                                multiSelectedIds = emptySet()
                            }
                        )
                    }
                    item {
                        NeumorphicIconButton(
                            icon = Icons.Outlined.BookmarkAdd,
                            contentDescription = "Bookmark range in folder",
                            onClick = {
                                bookmarkModalType = if (multiSelectedVerses.size > 1) "RANGE" else "VERSE"
                                bookmarkModalTarget = multiSelectedVerses
                                multiSelectedIds = emptySet()
                            }
                        )
                    }
                    item {
                        NeumorphicIconButton(
                            icon = Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark selected verses",
                            onClick = {
                                viewModel.addBookmarks(multiSelectedVerses)
                                multiSelectedIds = emptySet()
                            }
                        )
                    }
                    item {
                        NeumorphicIconButton(
                            icon = Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favourite selected verses",
                            onClick = {
                                viewModel.addFavourites(multiSelectedVerses)
                                multiSelectedIds = emptySet()
                            }
                        )
                    }
                    item {
                        NeumorphicIconButton(
                            icon = Icons.Rounded.EditNote,
                            contentDescription = "Add note for selected verses",
                            onClick = {
                                noteDialogTarget = multiSelectedVerses
                                multiSelectedIds = emptySet()
                            }
                        )
                    }
                    item {
                        NeumorphicIconButton(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Read selected verses aloud",
                            onClick = {
                                val text = multiSelectedVerses.joinToString(" ") { it.text }
                                viewModel.toggleAudio("MULTI_${multiSelectedVerses.first().id}", text)
                                multiSelectedIds = emptySet()
                            }
                        )
                    }
                    item {
                        NeumorphicIconButton(
                            icon = Icons.Rounded.AutoAwesome,
                            contentDescription = "Ask AI about selected verses",
                            tint = colors.primaryAccent,
                            onClick = {
                                val first = multiSelectedVerses.first()
                                val last = multiSelectedVerses.last()
                                val joined = multiSelectedVerses.joinToString(" ") { it.text }
                                val formatted = formatVerseSelection(multiSelectedVerses)
                                multiSelectedIds = emptySet()
                                if (onLaunchAiStudy != null) {
                                    onLaunchAiStudy(
                                        AiLaunchRequest(
                                            tab = AiWorkspaceTab.CHAT,
                                            prompt = "Explain this passage with historical context and practical insight: $formatted",
                                            passage = AiContextPassage(
                                                usfmCode = first.usfmCode,
                                                bookName = first.bookName,
                                                chapterNumber = first.chapterNumber,
                                                startVerse = first.verseNumber,
                                                endVerse = last.verseNumber.takeIf { it > first.verseNumber },
                                                translationCode = first.translationCode,
                                                directText = joined
                                            )
                                        )
                                    )
                                } else {
                                    onAskAiWithPrompt("Explain this passage with historical context and practical insight: $formatted")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Book / Chapter / Verse Picker
    if (showBookPicker) {
        BookChapterVersePickerSheet(
            translationCode = readerState.translationCode,
            books = readerState.books,
            currentBook = readerState.currentBook,
            currentChapterNumber = readerState.currentChapter?.chapterNumber ?: 1,
            loadChaptersForBook = { bookId -> viewModel.repository.getChapters(bookId) },
            onDismiss = { showBookPicker = false },
            onSelectPassage = { usfm, ch, v ->
                viewModel.loadChapterByUsfm(readerState.translationCode, usfm, ch, targetVerse = v)
            }
        )
    }

    // Book Introduction Modal
    if (showBookIntroSheet) {
        val currentBook = readerState.currentBook
        val intro = currentBook?.usfmCode?.let { BookIntroductionsData.byUsfm[it.uppercase()] }
        if (currentBook != null && intro != null) {
            BookIntroModal(
                entry = intro,
                localizedBookName = currentBook.name,
                chapterCount = currentBook.chapterCount,
                onDismiss = { showBookIntroSheet = false },
                onJumpToRef = { usfm, ch, v ->
                    viewModel.loadChapterByUsfm(readerState.translationCode, usfm, ch, targetVerse = v)
                }
            )
        }
    }

    // Translation Library & Licensing Sheet
    if (showTranslationSheet) {
        TranslationLibrarySheet(
            translations = translations,
            activeCode = readerState.translationCode,
            importProgress = importProgress,
            importError = importError,
            integrityReports = integrityReports,
            onDismiss = { showTranslationSheet = false },
            onSelectTranslation = { viewModel.switchTranslation(it) },
            onInstallOffline = { viewModel.installTranslation(it, fromNetwork = false) },
            onDownloadOnline = { viewModel.installTranslation(it, fromNetwork = true) },
            onInstallAllOffline = { viewModel.installAllTranslations() },
            onVerify = { viewModel.verifyTranslation(it) },
            onUninstall = { viewModel.uninstallTranslation(it) },
            onDismissError = { viewModel.dismissImportError() }
        )
    }

    // Parallel Translation Comparison Sheet
    if (showCompareSheet) {
        CompareTranslationsSheet(
            state = comparisonState,
            installedTranslations = installedTranslations,
            readerFont = settings.readerFont,
            fontScale = settings.fontScale,
            onDismiss = { showCompareSheet = false },
            onSelectPair = { left, right ->
                viewModel.loadComparison(left, right, comparisonState.usfmCode, comparisonState.chapterNumber)
            },
            onNavigateChapter = { forward -> viewModel.navigateComparisonChapter(forward) },
            onOpenLibrary = { showTranslationSheet = true }
        )
    }

    // Cross-References Sheet
    if (showCrossRefSheet) {
        CrossReferencesSheet(
            state = crossRefState,
            onDismiss = {
                showCrossRefSheet = false
                viewModel.clearCrossReferences()
            },
            onJumpToReference = { usfm, ch, v ->
                viewModel.loadChapterByUsfm(readerState.translationCode, usfm, ch, targetVerse = v)
            }
        )
    }

    // Reading Customization Studio
    if (showAppearanceSheet) {
        ReaderCustomizationSheet(
            settings = settings,
            onDismiss = { showAppearanceSheet = false },
            onSetTheme = { viewModel.setThemeMode(it) },
            onSetFont = { viewModel.setReaderFont(it) },
            onSetFontScale = { viewModel.setFontScale(it) },
            onSetLineSpacing = { viewModel.setLineSpacingMultiplier(it) },
            onSetParagraphSpacing = { viewModel.setParagraphSpacingDp(it) },
            onSetHorizontalMargin = { viewModel.setHorizontalMarginDp(it) },
            onSetShowVerseNumbers = { viewModel.setShowVerseNumbers(it) },
            onSetShowSectionHeadings = { viewModel.setShowSectionHeadings(it) },
            onSetFullScreen = { viewModel.setFullScreenReading(it) },
            onSetKeepScreenAwake = { viewModel.setKeepScreenAwake(it) }
        )
    }

    // Single Verse Action Sheet (full actions + custom colors + folder bookmark + share card)
    selectedVerse?.let { verse ->
        val verseAudioLabel = "VERSE_${verse.id}"
        VerseActionSheet(
            verse = verse,
            isBookmarked = verse.id in bookmarkedIds,
            isFavourite = verse.id in favouriteIds,
            isSpeaking = audioState.isSpeaking && audioState.activeLabel == verseAudioLabel,
            activeHighlightKey = highlightMap[verse.id],
            activeCustomColorHex = customHighlightMap[verse.id],
            savedCustomColors = settings.customHighlightColors,
            onDismiss = { selectedVerse = null },
            onHighlight = { color, customHex ->
                viewModel.setHighlight(verse, color, customHex)
            },
            onAddCustomColor = { hex -> viewModel.addCustomHighlightColor(hex) },
            onToggleBookmark = { viewModel.toggleBookmark(verse) },
            onBookmarkWithFolder = {
                selectedVerse = null
                bookmarkModalType = "VERSE"
                bookmarkModalTarget = listOf(verse)
            },
            onToggleFavourite = { viewModel.toggleFavourite(verse) },
            onAddNote = {
                noteDialogTarget = listOf(verse)
                selectedVerse = null
            },
            onCopy = {
                copyToClipboard(formatVerseSelection(listOf(verse)))
                viewModel.notifyMessage("Verse copied")
                selectedVerse = null
            },
            onShare = {
                shareText(formatVerseSelection(listOf(verse)))
                selectedVerse = null
            },
            onShareCard = {
                selectedVerse = null
                shareCardTarget = Triple(
                    verse.text,
                    "${verse.bookName} ${verse.chapterNumber}:${verse.verseNumber}",
                    verse.translationCode
                )
            },
            onCompare = {
                selectedVerse = null
                viewModel.loadComparison(
                    leftCode = verse.translationCode,
                    usfmCode = verse.usfmCode,
                    chapterNumber = verse.chapterNumber
                )
                showCompareSheet = true
            },
            onReadAloud = {
                val readText = "${verse.bookName} ${verse.chapterNumber}, verse ${verse.verseNumber}. ${verse.text}"
                viewModel.toggleAudio(verseAudioLabel, readText)
            },
            onAskAi = {
                val formatted = formatVerseSelection(listOf(verse))
                selectedVerse = null
                if (onLaunchAiStudy != null) {
                    onLaunchAiStudy(
                        AiLaunchRequest(
                            tab = AiWorkspaceTab.MODES,
                            studyMode = AiStudyMode.VERSE_STUDY,
                            passage = AiContextPassage(
                                usfmCode = verse.usfmCode,
                                bookName = verse.bookName,
                                chapterNumber = verse.chapterNumber,
                                startVerse = verse.verseNumber,
                                translationCode = verse.translationCode,
                                directText = verse.text
                            )
                        )
                    )
                } else {
                    onAskAiWithPrompt("Explain $formatted — include context, cross-references, and practical insight.")
                }
            },
            onCrossReferences = {
                selectedVerse = null
                viewModel.loadCrossReferences(verse)
                showCrossRefSheet = true
            },
            onSelectMultiple = {
                selectedVerse = null
                multiSelectedIds = setOf(verse.id)
            },
            onMemorize = {
                viewModel.addVerseToMemory(verse)
                selectedVerse = null
            }
        )
    }

    // Audio Bible Sheet (TTS)
    if (showAudioSheet) {
        AudioPlayerSheet(
            audioState = audioState,
            chapterTitle = "${readerState.currentBook?.name.orEmpty()} ${readerState.currentChapter?.chapterNumber ?: ""}".trim(),
            onDismiss = { showAudioSheet = false },
            onPlayChapter = { viewModel.playChapterAudio() },
            onPause = { viewModel.pauseAudio() },
            onResume = { viewModel.resumeAudio() },
            onStop = { viewModel.stopAudio() },
            onPrev = { viewModel.skipAudioPrev() },
            onNext = { viewModel.skipAudioNext() },
            onPrevChapter = { viewModel.skipAudioChapter(forward = false) },
            onNextChapter = { viewModel.skipAudioChapter(forward = true) },
            onSetSpeed = { viewModel.setAudioSpeed(it) },
            onSetPitch = { viewModel.setAudioPitch(it) },
            onSelectVoice = { viewModel.selectAudioVoice(it) },
            onPreviewVoice = { viewModel.previewAudioVoice(it) },
            onSetVerseByVerse = { viewModel.setAudioVerseByVerse(it) },
            onSetAutoAdvance = { viewModel.setAudioAutoAdvance(it) },
            onSetSleepTimer = { viewModel.setAudioSleepTimer(it) },
            onVoiceNavigate = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Say \"Go to Psalm 23\", \"Read aloud\", or \"Search grace\"")
                }
                if (intent.resolveActivity(context.packageManager) != null) {
                    showAudioSheet = false
                    voiceNavLauncher.launch(intent)
                } else {
                    viewModel.notifyMessage("No speech recognition engine installed on this device.")
                }
            },
            onImportAudioFile = { uri, title ->
                viewModel.playImportedAudioFile(uri, title)
                viewModel.notifyMessage("Playing imported audio: $title")
            },
            onOpenVoiceSelector = {
                showAudioSheet = false
                showVoiceSelectorSheet = true
            }
        )
    }

    // Dedicated Narrator Persona & Voice Selector Modal
    if (showVoiceSelectorSheet) {
        VoiceSelectorModal(
            audioState = audioState,
            onDismiss = { showVoiceSelectorSheet = false },
            onSelectPersona = { viewModel.applyNarratorPersona(it) },
            onSetPitch = { viewModel.setAudioPitch(it) },
            onSelectVoice = { viewModel.selectAudioVoice(it) },
            onPreviewVoice = { viewModel.previewAudioVoice(it) },
            onPreviewCurrent = { viewModel.previewCurrentAudioVoice() }
        )
    }

    // Scripture Image Card Sharing Sheet
    shareCardTarget?.let { (quote, ref, trCode) ->
        ShareCardSheet(
            quote = quote,
            reference = ref,
            translationCode = trCode,
            onDismiss = { shareCardTarget = null },
            onCopyReference = {
                copyToClipboard("$ref ($trCode)")
                viewModel.notifyMessage("Reference copied")
            }
        )
    }

    // Bookmark with Folder / Type Modal
    bookmarkModalTarget?.let { targetVerses ->
        val first = targetVerses.first()
        val last = targetVerses.last()
        val modalSub = when (bookmarkModalType) {
            "CHAPTER" -> "${first.bookName} ${first.chapterNumber} (Full Chapter)"
            "RANGE" -> "${first.bookName} ${first.chapterNumber}:${first.verseNumber}-${last.verseNumber}"
            else -> "${first.bookName} ${first.chapterNumber}:${first.verseNumber}"
        }
        BookmarkFolderSaveModal(
            title = "Save to Collection",
            subtitle = modalSub,
            defaultType = bookmarkModalType,
            folders = bookmarkFolders,
            onDismiss = { bookmarkModalTarget = null },
            onCreateFolder = { name -> viewModel.createBookmarkFolder(name) },
            onSave = { bType, label, desc, folderId ->
                val vId = if (bType == "CHAPTER") {
                    "${first.bookId}_${first.chapterNumber}_CH"
                } else {
                    first.id
                }
                val preview = targetVerses.take(3).joinToString(" ") { it.text }.take(280)
                viewModel.saveCustomBookmark(
                    verseId = vId,
                    translationCode = first.translationCode,
                    bookId = first.bookId,
                    usfmCode = first.usfmCode,
                    bookName = first.bookName,
                    chapterNumber = first.chapterNumber,
                    verseNumber = first.verseNumber,
                    endVerseNumber = if (bType == "RANGE" && last.verseNumber > first.verseNumber) last.verseNumber else null,
                    bookmarkType = bType,
                    verseText = preview,
                    label = label,
                    description = desc,
                    folderId = folderId
                )
                bookmarkModalTarget = null
            }
        )
    }

    // Add Note Modal (single verse or multi-verse range)
    noteDialogTarget?.let { targetVerses ->
        val first = targetVerses.first()
        val last = targetVerses.last()
        val refLabel = if (targetVerses.size == 1) {
            "${first.bookName} ${first.chapterNumber}:${first.verseNumber}"
        } else {
            "${first.bookName} ${first.chapterNumber}:${first.verseNumber}-${last.verseNumber}"
        }
        VerseNoteModal(
            heading = "Write Study Note",
            subtitle = "Linked to $refLabel (${first.translationCode})",
            initialTitle = refLabel,
            onDismiss = { noteDialogTarget = null },
            onSave = { title, body, tags ->
                viewModel.saveNote(
                    verse = first,
                    title = title,
                    body = body,
                    tags = tags,
                    noteType = if (targetVerses.size > 1) "CHAPTER" else "VERSE"
                )
                noteDialogTarget = null
            }
        )
    }
}
