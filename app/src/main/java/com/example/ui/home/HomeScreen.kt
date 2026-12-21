package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.components.EmptyState
import com.example.core.components.ErrorState
import com.example.core.components.LoadingState
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.NeumorphicProgressRing
import com.example.core.components.NeumorphicTooltipIconButton
import com.example.core.components.RegisterScrollToTop
import com.example.core.components.ScriptureCard
import com.example.core.components.SectionHeader
import com.example.core.components.TabRetapCoordinator
import com.example.core.components.TabRetapEffect
import com.example.core.components.rememberOriaClipboardCopy
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaThemeMode
import com.example.core.designsystem.OriaTypographyTokens
import com.example.core.designsystem.neumorphicCircle
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.domain.bible.BibleEngine
import com.example.ui.OriaViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    viewModel: OriaViewModel,
    reTapSignal: Int = 0,
    onOpenBibleChapter: (String, Int) -> Unit,
    onOpenStudyPlans: () -> Unit,
    onOpenStudyBookmarks: () -> Unit,
    onOpenAiWithPrompt: (String?) -> Unit,
    bottomPadding: PaddingValues = PaddingValues(bottom = 112.dp)
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val copyToClipboard = rememberOriaClipboardCopy("ORIA Scripture")

    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val favourites by viewModel.favourites.collectAsStateWithLifecycle()
    val recentHistory by viewModel.recentHistory.collectAsStateWithLifecycle()
    val lastRead by viewModel.lastRead.collectAsStateWithLifecycle()
    val uniqueChaptersRead by viewModel.uniqueChaptersRead.collectAsStateWithLifecycle()
    val plansWithProgress by viewModel.plansWithProgress.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val libraryStats by viewModel.libraryStats.collectAsStateWithLifecycle()

    var devotionalExpanded by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val retapCoordinator = remember { TabRetapCoordinator() }
    androidx.compose.runtime.CompositionLocalProvider(
        com.example.core.components.LocalTabRetapCoordinator provides retapCoordinator
    ) {
        RegisterScrollToTop(listState)
    }
    TabRetapEffect(
        reTapSignal = reTapSignal,
        coordinator = retapCoordinator,
        onResetToFirstScreen = {
            devotionalExpanded = false
            if (homeState.searchQuery.isNotBlank()) {
                viewModel.updateSearchQuery("")
            }
        }
    )

    val lifecycleOwner = LocalLifecycleOwner.current
    var clockTickMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                clockTickMs = System.currentTimeMillis()
                viewModel.refreshGreetingAndDate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            clockTickMs = System.currentTimeMillis()
            viewModel.refreshGreetingAndDate()
        }
    }

    val liveGreeting = remember(clockTickMs) {
        val cal = Calendar.getInstance().apply { timeInMillis = clockTickMs }
        BibleEngine().greetingForHour(cal.get(Calendar.HOUR_OF_DAY))
    }

    val formattedDate = remember(clockTickMs) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(clockTickMs))
    }

    val activePlan = remember(plansWithProgress) {
        plansWithProgress.firstOrNull { it.plan.isActive } ?: plansWithProgress.firstOrNull()
    }

    val distinctRecent = remember(recentHistory) {
        recentHistory.distinctBy { "${it.bookName}_${it.chapterNumber}" }.take(8)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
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
            // 1. Welcome Header
            item(key = "welcome") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_oria_logo),
                                contentDescription = "ORIA logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Text(
                                text = "ORIA",
                                style = OriaTypographyTokens.brandWordmark.copy(fontSize = androidx.compose.ui.unit.TextUnit(20f, androidx.compose.ui.unit.TextUnitType.Sp)),
                                color = colors.primaryAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val greetingLine = if (settings.userDisplayName.isNotBlank()) {
                            "$liveGreeting, ${settings.userDisplayName}"
                        } else {
                            liveGreeting
                        }
                        Text(
                            text = greetingLine,
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textTertiary
                        )
                    }

                    NeumorphicTooltipIconButton(
                        icon = when (settings.themeMode) {
                            OriaThemeMode.LIGHT -> Icons.Outlined.LightMode
                            OriaThemeMode.SEPIA -> Icons.Outlined.WbTwilight
                            OriaThemeMode.DARK -> Icons.Outlined.DarkMode
                            OriaThemeMode.AMOLED -> Icons.Rounded.Contrast
                        },
                        tooltipText = "Switch theme (${settings.themeMode.displayName})",
                        onClick = { viewModel.cycleThemeMode() },
                        size = 50.dp,
                        tint = colors.primaryAccent,
                        testTag = "home_theme_cycle_btn"
                    )
                }
            }

            // Loading / Error states
            if (homeState.isLoading) {
                item(key = "loading") {
                    LoadingState(message = "Opening your offline Scripture sanctuary...")
                }
            } else if (homeState.errorMessage != null) {
                item(key = "error") {
                    ErrorState(
                        message = homeState.errorMessage.orEmpty(),
                        onRetry = { viewModel.reloadDashboard() }
                    )
                }
            } else {
                // 2. Quick Bible Search
                item(key = "quick_search") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NeumorphicInput(
                            value = homeState.searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            placeholder = "Search verses, books, or keywords offline...",
                            leadingIcon = Icons.Rounded.Search,
                            imeAction = ImeAction.Search,
                            onImeAction = { viewModel.executeSearch() },
                            onClear = { viewModel.clearSearch() },
                            testTag = "home_search_input"
                        )

                        if (searchHistory.isNotEmpty() && !homeState.hasSearched) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(searchHistory.take(6), key = { it.id }) { historyItem ->
                                    Row(
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .neumorphicRaised(
                                                cornerRadius = tokens.radius.pill,
                                                elevation = OriaElevation.SUBTLE,
                                                colors = colors
                                            )
                                            .clip(RoundedCornerShape(tokens.radius.pill))
                                            .clickable(role = Role.Button) {
                                                viewModel.executeSearch(historyItem.query)
                                            }
                                            .padding(start = 14.dp, end = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = historyItem.query,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.textSecondary
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .clickable { viewModel.deleteSearchHistoryItem(historyItem.id) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove search",
                                                tint = colors.textTertiary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = homeState.hasSearched,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            NeumorphicCard(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = OriaElevation.SOFT,
                                contentPadding = PaddingValues(tokens.spacing.md)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (homeState.isSearching) {
                                            "Searching..."
                                        } else {
                                            "${homeState.searchResults.size} offline results"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.primaryAccent
                                    )
                                    Text(
                                        text = "Close",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.textTertiary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { viewModel.clearSearch() }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                if (homeState.searchResults.isEmpty() && !homeState.isSearching) {
                                    Text(
                                        text = "No matching passages found in ${settings.defaultTranslation}. Try words like peace, light, shepherd, or love.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary
                                    )
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        homeState.searchResults.take(6).forEach { verse ->
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(tokens.radius.md))
                                                    .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.5.dp)
                                                    .clickable(role = Role.Button) {
                                                        onOpenBibleChapter(verse.bookName, verse.chapterNumber)
                                                    }
                                                    .padding(12.dp)
                                            ) {
                                                Text(
                                                    text = "${verse.bookName} ${verse.chapterNumber}:${verse.verseNumber}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = colors.primaryAccent
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = verse.text,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = colors.textPrimary,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Verse of the Day
                homeState.verseOfTheDay?.let { votd ->
                    item(key = "verse_of_the_day") {
                        val audioLabel = "VOTD_${votd.reference}"
                        ScriptureCard(
                            eyebrow = "Verse of the Day",
                            quote = votd.text,
                            reference = votd.reference,
                            translationCode = votd.translationCode,
                            isBookmarked = homeState.isVotdBookmarked,
                            isSpeaking = audioState.isSpeaking && audioState.activeLabel == audioLabel,
                            onOpenPassage = { onOpenBibleChapter(votd.bookName, votd.chapterNumber) },
                            onToggleBookmark = { viewModel.toggleVotdBookmark() },
                            onShare = {
                                copyToClipboard("\"${votd.text}\" — ${votd.reference} (${votd.translationCode})")
                                viewModel.notifyMessage("Verse copied to share")
                            },
                            onToggleAudio = {
                                viewModel.toggleAudio(audioLabel, "${votd.reference}. ${votd.text}")
                            },
                            onAskAi = {
                                onOpenAiWithPrompt("Help me reflect deeply on ${votd.reference} (${votd.translationCode}): \"${votd.text}\"")
                            }
                        )
                    }
                }

                // 4. Continue Reading
                item(key = "continue_reading") {
                    val resumeBook = lastRead?.bookName ?: "Psalms"
                    val resumeChapter = lastRead?.chapterNumber ?: 23
                    val resumeTranslation = lastRead?.translationCode ?: settings.defaultTranslation
                    val subtitle = if (lastRead != null) {
                        "Pick up where you paused · $resumeTranslation"
                    } else {
                        "Begin your first reading · $resumeTranslation"
                    }

                    NeumorphicCard(
                        onClick = { onOpenBibleChapter(resumeBook, resumeChapter) },
                        testTag = "home_continue_reading_card"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(tokens.spacing.md)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .neumorphicCircle(
                                        elevation = OriaElevation.SUBTLE,
                                        colors = colors,
                                        customSurface = colors.primaryAccentSoft
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = "Continue reading",
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (lastRead != null) "CONTINUE READING" else "BEGIN READING",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent
                                )
                                Text(
                                    text = "$resumeBook $resumeChapter",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .neumorphicCircle(elevation = OriaElevation.SUBTLE, colors = colors),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // 5. Daily Reading Plan + 6. Reading Progress
                item(key = "plan_and_progress") {
                    Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.md)) {
                        SectionHeader(
                            title = "Daily Reading Plan",
                            subtitle = activePlan?.plan?.title ?: "Guided Scripture rhythm",
                            actionLabel = "All Plans",
                            onActionClick = onOpenStudyPlans,
                            actionTestTag = "home_view_plans_btn"
                        )

                        activePlan?.let { pwp ->
                            val day = pwp.nextDay
                            val isDayDone = day != null && day.dayNumber in pwp.completedDayNumbers
                            NeumorphicCard(elevation = OriaElevation.SOFT) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(tokens.spacing.md),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    NeumorphicProgressRing(
                                        progress = pwp.progressFraction,
                                        centerLabel = "${pwp.completedCount}/${pwp.plan.totalDays}",
                                        centerSublabel = "days",
                                        size = 92.dp,
                                        strokeWidth = 8.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (day != null) "DAY ${day.dayNumber} · ${day.bookName.uppercase()} ${day.chapterNumber}" else pwp.plan.category.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primaryAccent
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = day?.title ?: pwp.plan.title,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = colors.textPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = day?.reflection ?: pwp.plan.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (day != null) {
                                    Spacer(modifier = Modifier.height(tokens.spacing.md))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(tokens.spacing.sm)
                                    ) {
                                        NeumorphicButton(
                                            text = "Read",
                                            onClick = { onOpenBibleChapter(day.bookName, day.chapterNumber) },
                                            style = NeumorphicButtonStyle.SECONDARY,
                                            leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                                            modifier = Modifier.weight(1f),
                                            testTag = "home_plan_read_btn"
                                        )
                                        NeumorphicButton(
                                            text = if (isDayDone) "Completed" else "Mark Done",
                                            onClick = {
                                                viewModel.togglePlanDayCompleted(pwp.plan.id, day.dayNumber, !isDayDone)
                                            },
                                            style = if (isDayDone) NeumorphicButtonStyle.SECONDARY else NeumorphicButtonStyle.PRIMARY,
                                            leadingIcon = if (isDayDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            modifier = Modifier.weight(1f),
                                            testTag = "home_plan_complete_btn"
                                        )
                                    }
                                }
                            }
                        }

                        // Compact Progress Summary Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.spacing.sm)
                        ) {
                            ProgressMetricCard(
                                label = "Chapters",
                                value = "$uniqueChaptersRead",
                                sub = "of 1,189 · ${libraryStats.translationsInstalled}/${libraryStats.translationsTotal} Bibles",
                                modifier = Modifier.weight(1f)
                            )
                            ProgressMetricCard(
                                label = "Favourites",
                                value = "${favourites.size}",
                                sub = "${bookmarks.size} bookmarked",
                                modifier = Modifier.weight(1f),
                                onClick = onOpenStudyBookmarks
                            )
                        }
                    }
                }

                // 7. Daily Devotional
                homeState.devotional?.let { dev ->
                    item(key = "daily_devotional") {
                        Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                            SectionHeader(
                                title = "Daily Devotional",
                                subtitle = "${dev.theme} · ${dev.readMinutes} min read"
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .neumorphicRaised(
                                        cornerRadius = tokens.radius.xxl,
                                        elevation = OriaElevation.SOFT,
                                        colors = colors
                                    )
                                    .clip(RoundedCornerShape(tokens.radius.xxl))
                                    .clickable(role = Role.Button) {
                                        devotionalExpanded = !devotionalExpanded
                                    }
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(144.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_devotional_dawn),
                                            contentDescription = "Morning olive hills dawn",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .alpha(if (colors.mode == OriaThemeMode.AMOLED) 0.55f else 0.92f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            colors.surface.copy(alpha = 0.08f),
                                                            colors.surface.copy(alpha = 0.88f)
                                                        )
                                                    )
                                                )
                                        )
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(tokens.spacing.lg)
                                        ) {
                                            Text(
                                                text = dev.verseReference.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.primaryAccent
                                            )
                                            Text(
                                                text = dev.title,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = colors.textPrimary
                                            )
                                        }
                                    }

                                    Column(modifier = Modifier.padding(tokens.spacing.lg)) {
                                        Text(
                                            text = "“${dev.openingQuote}”",
                                            style = OriaTypographyTokens.scriptureBody.copy(
                                                fontStyle = FontStyle.Italic,
                                                fontSize = androidx.compose.ui.unit.TextUnit(15.5f, androidx.compose.ui.unit.TextUnitType.Sp),
                                                lineHeight = androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp)
                                            ),
                                            color = colors.textSecondary
                                        )

                                        AnimatedVisibility(visible = devotionalExpanded) {
                                            Column {
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Text(
                                                    text = dev.reflection,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = colors.textPrimary
                                                )
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.5.dp)
                                                        .padding(14.dp)
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = "PRAYER",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = colors.primaryAccent
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = dev.prayerPrompt,
                                                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                                            color = colors.textSecondary
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(tokens.spacing.md))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (devotionalExpanded) "Show less" else "Read reflection",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.primaryAccent
                                            )
                                            NeumorphicButton(
                                                text = "Open Chapter",
                                                onClick = { onOpenBibleChapter(dev.bookName, dev.chapterNumber) },
                                                style = NeumorphicButtonStyle.SECONDARY,
                                                testTag = "home_devotional_open_btn"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 8. Recently Read
                item(key = "recently_read") {
                    Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                        SectionHeader(title = "Recently Read", subtitle = "Your offline reading trail")
                        if (distinctRecent.isEmpty()) {
                            NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                                EmptyState(
                                    icon = Icons.Outlined.History,
                                    title = "No history yet",
                                    message = "Chapters you open in the Bible reader will appear here automatically.",
                                    actionLabel = "Open Bible",
                                    onAction = { onOpenBibleChapter("Psalms", 23) }
                                )
                            }
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                                items(distinctRecent, key = { it.id }) { item ->
                                    NeumorphicCard(
                                        elevation = OriaElevation.SUBTLE,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                        onClick = { onOpenBibleChapter(item.bookName, item.chapterNumber) }
                                    ) {
                                        Text(
                                            text = item.translationCode,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primaryAccent
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${item.bookName} ${item.chapterNumber}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 9. Favourite Verses
                item(key = "favourite_verses") {
                    Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                        SectionHeader(
                            title = "Favourite Verses",
                            subtitle = "Saved favourites & bookmarks stored locally",
                            actionLabel = if (favourites.isNotEmpty() || bookmarks.isNotEmpty()) "See All" else null,
                            onActionClick = onOpenStudyBookmarks
                        )
                        if (favourites.isEmpty() && bookmarks.isEmpty()) {
                            NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                                EmptyState(
                                    icon = Icons.Outlined.BookmarkBorder,
                                    title = "Keep passages close",
                                    message = "Tap any verse in the Bible reader to favourite or bookmark it offline."
                                )
                            }
                        } else if (favourites.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                                favourites.take(3).forEach { fav ->
                                    NeumorphicCard(
                                        elevation = OriaElevation.SUBTLE,
                                        onClick = { onOpenBibleChapter(fav.bookName, fav.chapterNumber) }
                                    ) {
                                        Text(
                                            text = "${fav.bookName} ${fav.chapterNumber}:${fav.verseNumber} · ${fav.translationCode}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.primaryAccent
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = fav.verseText,
                                            style = OriaTypographyTokens.scriptureBody.copy(
                                                fontSize = androidx.compose.ui.unit.TextUnit(15f, androidx.compose.ui.unit.TextUnitType.Sp),
                                                lineHeight = androidx.compose.ui.unit.TextUnit(23f, androidx.compose.ui.unit.TextUnitType.Sp)
                                            ),
                                            color = colors.textPrimary,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
                                bookmarks.take(3).forEach { bm ->
                                    NeumorphicCard(
                                        elevation = OriaElevation.SUBTLE,
                                        onClick = { onOpenBibleChapter(bm.bookName, bm.chapterNumber) }
                                    ) {
                                        Text(
                                            text = "${bm.bookName} ${bm.chapterNumber}:${bm.verseNumber} · ${bm.translationCode}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.primaryAccent
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = bm.verseText,
                                            style = OriaTypographyTokens.scriptureBody.copy(
                                                fontSize = androidx.compose.ui.unit.TextUnit(15f, androidx.compose.ui.unit.TextUnitType.Sp),
                                                lineHeight = androidx.compose.ui.unit.TextUnit(23f, androidx.compose.ui.unit.TextUnitType.Sp)
                                            ),
                                            color = colors.textPrimary,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 10. AI Study Companion Entry Point
                item(key = "ai_entry") {
                    NeumorphicCard(
                        elevation = OriaElevation.RAISED,
                        accentRim = true,
                        onClick = { onOpenAiWithPrompt(null) },
                        testTag = "home_ai_companion_card"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(tokens.spacing.md)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ai_emblem),
                                contentDescription = "AI Study Companion emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI STUDY COMPANION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent
                                )
                                Text(
                                    text = "Ask Scripture Questions",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Historical context, word studies, and devotional reflections powered by AI.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressMetricCard(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val colors = OriaTheme.colors
    NeumorphicCard(
        modifier = modifier,
        elevation = OriaElevation.SUBTLE,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = colors.textTertiary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.primaryAccent
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
