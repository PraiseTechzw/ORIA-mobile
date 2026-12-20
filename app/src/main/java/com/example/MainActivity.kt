package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.rounded.Lock
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.OriaAnimatedSplashScreen
import com.example.core.security.OriaAppLockHelper
import com.example.domain.navigation.OriaDeepLink
import com.example.domain.navigation.OriaDeepLinkParser
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.style.TextOverflow
import com.example.core.components.NeumorphicIconButton
import com.example.ui.bible.AudioPlayerSheet
import com.example.ui.bible.VoiceSelectorModal
import com.example.ui.study.StudyTab
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.components.LocalTabBarVisibilityController
import com.example.core.components.NeumorphicBottomNavigation
import com.example.core.components.NeumorphicNavigationRail
import com.example.core.components.OriaNavTab
import com.example.core.components.TabBarVisibilityController
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaThemeMode
import com.example.core.designsystem.neumorphicRaised
import com.example.domain.ai.AiLaunchRequest
import com.example.domain.ai.configureAppCheck
import com.example.ui.OriaViewModel
import com.example.ui.ai.AiCompanionScreen
import com.example.ui.ai.AiCompanionViewModel
import com.example.ui.bible.BibleScreen
import com.example.ui.bible.TranslationLibrarySheet
import com.example.ui.home.HomeScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.study.StudyScreen

class MainActivity : ComponentActivity() {
    private val pendingDeepLinkUri = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        pendingDeepLinkUri.value = intent?.dataString

        enableEdgeToEdge()

        setContent {
            val oriaViewModel: OriaViewModel = viewModel(
                factory = OriaViewModel.provideFactory(applicationContext)
            )
            val aiViewModel: AiCompanionViewModel = viewModel(
                factory = AiCompanionViewModel.provideFactory(applicationContext)
            )
            val settings by oriaViewModel.settings.collectAsStateWithLifecycle()
            val seedingProgress by oriaViewModel.seedingProgress.collectAsStateWithLifecycle()
            var isUnlocked by remember { mutableStateOf(false) }
            var showSplash by remember { mutableStateOf(true) }

            val isLightMode = settings.themeMode.isLightSurface
            SideEffect {
                if (settings.keepScreenAwake) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                if (settings.appLockEnabled) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
                enableEdgeToEdge(
                    statusBarStyle = if (isLightMode) {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    } else {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isLightMode) {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    } else {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    }
                )
            }

            OriaTheme(themeMode = settings.themeMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (settings.appLockEnabled && !isUnlocked && OriaAppLockHelper.isDeviceSecure(this@MainActivity)) {
                        OriaPrivacyLockScreen(onUnlocked = { isUnlocked = true })
                    } else {
                        OriaApp(
                            oriaViewModel = oriaViewModel,
                            aiViewModel = aiViewModel,
                            deepLinkUri = pendingDeepLinkUri.value,
                            onConsumeDeepLink = { pendingDeepLinkUri.value = null }
                        )
                    }
                    OriaAnimatedSplashScreen(
                        visible = showSplash,
                        seedingProgress = seedingProgress,
                        onFinished = { showSplash = false }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingDeepLinkUri.value = intent.dataString
    }
}

@Composable
private fun OriaPrivacyLockScreen(onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val unlockLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) onUnlocked()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_oria_logo),
                contentDescription = "ORIA logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(22.dp))
            )
            Text(
                text = "ORIA is Locked",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Text(
                text = "Confirm your device fingerprint, face, or PIN to open your private Scripture study & prayer journal.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            NeumorphicButton(
                text = "Unlock ORIA",
                leadingIcon = Icons.Rounded.Lock,
                style = NeumorphicButtonStyle.PRIMARY,
                onClick = {
                    val intent = OriaAppLockHelper.createUnlockIntent(
                        context,
                        title = "Unlock ORIA",
                        subtitle = "Verify your identity to access private notes & prayers"
                    )
                    if (intent != null) unlockLauncher.launch(intent) else onUnlocked()
                },
                testTag = "privacy_lock_unlock_btn"
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OriaApp(
    oriaViewModel: OriaViewModel,
    aiViewModel: AiCompanionViewModel,
    deepLinkUri: String? = null,
    onConsumeDeepLink: () -> Unit = {}
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: OriaNavTab.HOME.route

    val snackbarHostState = remember { SnackbarHostState() }
    val tabBarController = remember { TabBarVisibilityController() }
    var studyInitialTab by remember { mutableIntStateOf(0) }
    var reTapSignals by remember { mutableStateOf(OriaNavTab.entries.associateWith { 0 }) }
    var showGlobalAudioSheet by remember { mutableStateOf(false) }
    var showGlobalVoiceSelector by remember { mutableStateOf(false) }
    var showGlobalTranslationSheet by remember { mutableStateOf(false) }
    val pendingAiLaunch by oriaViewModel.pendingAiLaunch.collectAsStateWithLifecycle()
    val installedTranslations by oriaViewModel.installedTranslations.collectAsStateWithLifecycle()
    val allTranslations by oriaViewModel.translations.collectAsStateWithLifecycle()
    val importProgress by oriaViewModel.importProgress.collectAsStateWithLifecycle()
    val importError by oriaViewModel.importError.collectAsStateWithLifecycle()
    val integrityReports by oriaViewModel.integrityReports.collectAsStateWithLifecycle()
    val settings by oriaViewModel.settings.collectAsStateWithLifecycle()
    val audioState by oriaViewModel.audioState.collectAsStateWithLifecycle()
    val readerState by oriaViewModel.readerState.collectAsStateWithLifecycle()
    val isImeVisible = WindowInsets.isImeVisible
    val isFocusMode = (settings.fullScreenReading && currentRoute == OriaNavTab.BIBLE.route) ||
        !tabBarController.isTabBarVisible ||
        showGlobalAudioSheet ||
        showGlobalVoiceSelector ||
        showGlobalTranslationSheet
    val hideBottomBar = isFocusMode || isImeVisible
    val hideNavRail = isFocusMode

    LaunchedEffect(oriaViewModel) {
        oriaViewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateToTab(tab: OriaNavTab) {
        if (currentRoute == tab.route) {
            val next = (reTapSignals[tab] ?: 0) + 1
            reTapSignals = reTapSignals + (tab to next)
            return
        }
        navController.navigate(tab.route) {
            popUpTo(OriaNavTab.HOME.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openBibleChapter(bookName: String, chapterNumber: Int) {
        oriaViewModel.loadChapter(
            translationCode = oriaViewModel.settings.value.defaultTranslation,
            bookName = bookName,
            chapterNumber = chapterNumber,
            recordHistory = true
        )
        navigateToTab(OriaNavTab.BIBLE)
    }

    fun openBiblePassage(usfmCode: String, chapterNumber: Int, verseNumber: Int) {
        oriaViewModel.loadChapterByUsfm(
            translationCode = oriaViewModel.settings.value.defaultTranslation,
            usfmCode = usfmCode,
            chapterNumber = chapterNumber,
            targetVerse = verseNumber,
            recordHistory = true
        )
        navigateToTab(OriaNavTab.BIBLE)
    }

    fun openAiWithPrompt(prompt: String?) {
        if (!prompt.isNullOrBlank()) {
            oriaViewModel.queueAiPrompt(prompt)
        }
        navigateToTab(OriaNavTab.AI)
    }

    fun openAiWithLaunch(request: AiLaunchRequest) {
        oriaViewModel.queueAiLaunch(request)
        navigateToTab(OriaNavTab.AI)
    }

    LaunchedEffect(deepLinkUri) {
        if (!deepLinkUri.isNullOrBlank()) {
            when (val link = OriaDeepLinkParser.parse(deepLinkUri)) {
                is OriaDeepLink.BiblePassage -> openBiblePassage(link.usfmCode, link.chapter, link.verse)
                is OriaDeepLink.OpenStudy -> {
                    studyInitialTab = link.tab.ordinal
                    navigateToTab(OriaNavTab.STUDY)
                }
                OriaDeepLink.OpenHome -> navigateToTab(OriaNavTab.HOME)
                null -> Unit
            }
            onConsumeDeepLink()
        }
    }

    CompositionLocalProvider(LocalTabBarVisibilityController provides tabBarController) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {
            val isExpanded = maxWidth >= 840.dp
            val animatedBottomPad by animateDpAsState(
                targetValue = when {
                    isExpanded -> 32.dp
                    hideBottomBar -> 24.dp
                    else -> 112.dp
                },
                animationSpec = tween(durationMillis = tokens.animation.normalMs),
                label = "content_bottom_pad"
            )
            val animatedAiBottomPad by animateDpAsState(
                targetValue = when {
                    isExpanded -> 20.dp
                    hideBottomBar -> 16.dp
                    else -> 104.dp
                },
                animationSpec = tween(durationMillis = tokens.animation.normalMs),
                label = "ai_bottom_pad"
            )
            val contentBottomPadding = PaddingValues(bottom = animatedBottomPad)

            Row(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(
                    visible = isExpanded && !hideNavRail,
                    enter = slideInHorizontally(animationSpec = tween(220)) { -it } + fadeIn(animationSpec = tween(200)),
                    exit = slideOutHorizontally(animationSpec = tween(180)) { -it } + fadeOut(animationSpec = tween(150))
                ) {
                    NeumorphicNavigationRail(
                        currentRoute = currentRoute,
                        onNavigate = { navigateToTab(it) }
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    val backdropLayer = rememberGraphicsLayer()
                    var backdropOriginInRoot by remember { mutableStateOf(Offset.Zero) }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .onGloballyPositioned { backdropOriginInRoot = it.positionInRoot() }
                            .drawWithContent {
                                backdropLayer.record {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(backdropLayer)
                            }
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = OriaNavTab.HOME.route,
                            enterTransition = {
                                fadeIn(animationSpec = tween(tokens.animation.normalMs))
                            },
                    exitTransition = {
                        fadeOut(animationSpec = tween(tokens.animation.fastMs))
                    },
                    popEnterTransition = {
                        fadeIn(animationSpec = tween(tokens.animation.normalMs))
                    },
                    popExitTransition = {
                        fadeOut(animationSpec = tween(tokens.animation.fastMs))
                    }
                ) {
                    composable(OriaNavTab.HOME.route) {
                        HomeScreen(
                            viewModel = oriaViewModel,
                            reTapSignal = reTapSignals[OriaNavTab.HOME] ?: 0,
                            onOpenBibleChapter = ::openBibleChapter,
                            onOpenStudyPlans = {
                                studyInitialTab = StudyTab.PLANS.ordinal
                                navigateToTab(OriaNavTab.STUDY)
                            },
                            onOpenStudyBookmarks = {
                                studyInitialTab = StudyTab.BOOKMARKS.ordinal
                                navigateToTab(OriaNavTab.STUDY)
                            },
                            onOpenAiWithPrompt = ::openAiWithPrompt,
                            bottomPadding = contentBottomPadding
                        )
                    }

                    composable(OriaNavTab.BIBLE.route) {
                        BibleScreen(
                            viewModel = oriaViewModel,
                            reTapSignal = reTapSignals[OriaNavTab.BIBLE] ?: 0,
                            onAskAiWithPrompt = ::openAiWithPrompt,
                            onLaunchAiStudy = ::openAiWithLaunch,
                            onOpenStudyTab = { tabIndex ->
                                studyInitialTab = tabIndex
                                navigateToTab(OriaNavTab.STUDY)
                            },
                            bottomPadding = contentBottomPadding
                        )
                    }

                    composable(OriaNavTab.STUDY.route) {
                        StudyScreen(
                            viewModel = oriaViewModel,
                            initialTab = studyInitialTab,
                            reTapSignal = reTapSignals[OriaNavTab.STUDY] ?: 0,
                            onOpenBibleChapter = ::openBibleChapter,
                            onOpenBiblePassage = ::openBiblePassage,
                            bottomPadding = contentBottomPadding
                        )
                    }

                    composable(OriaNavTab.AI.route) {
                        AiCompanionScreen(
                            aiViewModel = aiViewModel,
                            reTapSignal = reTapSignals[OriaNavTab.AI] ?: 0,
                            installedTranslations = installedTranslations,
                            pendingLaunch = pendingAiLaunch,
                            onConsumePendingLaunch = { oriaViewModel.consumePendingAiLaunch() },
                            onOpenBiblePassage = ::openBiblePassage,
                            onOpenTranslationLibrary = { showGlobalTranslationSheet = true },
                            onNotify = { oriaViewModel.notifyMessage(it) },
                            bottomPadding = PaddingValues(bottom = animatedAiBottomPad)
                        )
                    }

                    composable(OriaNavTab.PROFILE.route) {
                        ProfileScreen(
                            viewModel = oriaViewModel,
                            reTapSignal = reTapSignals[OriaNavTab.PROFILE] ?: 0,
                            onClearAiHistory = {
                                aiViewModel.deleteAllConversations()
                                oriaViewModel.notifyMessage("AI conversation history deleted")
                            },
                            onClearAllPersonalData = {
                                aiViewModel.deleteAllStudioAndPrayerData()
                            },
                            bottomPadding = contentBottomPadding
                        )
                    }
                        }
                    }

                // Persistent Floating Audio Bible Mini-Player across tabs
                val miniAudioBottomPad by animateDpAsState(
                    targetValue = if (isExpanded) 18.dp else if (hideBottomBar) 18.dp else 96.dp,
                    animationSpec = tween(durationMillis = tokens.animation.normalMs),
                    label = "mini_audio_bottom_pad"
                )
                androidx.compose.animation.AnimatedVisibility(
                    visible = (audioState.isSpeaking || audioState.isPaused) && !isFocusMode && !isImeVisible,
                    enter = slideInVertically(animationSpec = tween(220)) { it } + fadeIn(animationSpec = tween(200)),
                    exit = slideOutVertically(animationSpec = tween(180)) { it } + fadeOut(animationSpec = tween(150)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = miniAudioBottomPad
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .neumorphicRaised(
                                cornerRadius = tokens.radius.pill,
                                elevation = OriaElevation.FLOATING,
                                colors = colors,
                                customSurface = colors.surfaceElevated,
                                accentRim = true
                            )
                            .clip(RoundedCornerShape(tokens.radius.pill))
                            .clickable { showGlobalAudioSheet = true }
                            .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (audioState.isSpeaking) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = colors.primaryAccent
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = audioState.activeTitle.ifBlank { "Audio Bible" },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = when {
                                audioState.isPaused -> "Paused · Tap for voices & pace"
                                audioState.activeVerseNumber != null -> "Verse ${audioState.activeVerseNumber} · ${String.format("%.2fx", audioState.speechRate)}"
                                else -> "Reading · ${String.format("%.2fx", audioState.speechRate)}"
                            }
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        NeumorphicIconButton(
                            icon = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous chapter audio",
                            onClick = { oriaViewModel.skipAudioChapter(forward = false) },
                            elevation = OriaElevation.NONE,
                            testTag = "mini_audio_prev_btn"
                        )
                        NeumorphicIconButton(
                            icon = if (audioState.isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (audioState.isSpeaking) "Pause audio" else "Resume audio",
                            onClick = { if (audioState.isSpeaking) oriaViewModel.pauseAudio() else oriaViewModel.resumeAudio() },
                            elevation = OriaElevation.NONE,
                            testTag = "mini_audio_play_pause_btn"
                        )
                        NeumorphicIconButton(
                            icon = Icons.Rounded.SkipNext,
                            contentDescription = "Next chapter audio",
                            onClick = { oriaViewModel.skipAudioChapter(forward = true) },
                            elevation = OriaElevation.NONE,
                            testTag = "mini_audio_next_btn"
                        )
                        NeumorphicIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Stop audio",
                            onClick = { oriaViewModel.stopAudio() },
                            elevation = OriaElevation.NONE,
                            testTag = "mini_audio_stop_btn"
                        )
                    }
                }

                // Soft bottom atmospheric fade behind the floating pill so content melts beneath it
                androidx.compose.animation.AnimatedVisibility(
                    visible = !isExpanded && !hideBottomBar,
                    enter = fadeIn(animationSpec = tween(220)),
                    exit = fadeOut(animationSpec = tween(180)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        colors.background.copy(alpha = 0.28f),
                                        colors.background.copy(alpha = 0.62f)
                                    )
                                )
                            )
                    )
                }

                // Floating Frosted-Glass Pill Navigation for Compact & Medium screens
                androidx.compose.animation.AnimatedVisibility(
                    visible = !isExpanded && !hideBottomBar,
                    enter = slideInVertically(animationSpec = tween(220)) { it } + fadeIn(animationSpec = tween(200)),
                    exit = slideOutVertically(animationSpec = tween(180)) { it } + fadeOut(animationSpec = tween(150)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    NeumorphicBottomNavigation(
                        currentRoute = currentRoute,
                        onNavigate = { navigateToTab(it) },
                        backdropLayer = backdropLayer,
                        backdropOriginInRoot = backdropOriginInRoot
                    )
                }

                // Tactile Neumorphic Snackbar Host
                val snackbarBottomPad by animateDpAsState(
                    targetValue = if (isExpanded) 20.dp else if (hideBottomBar) 20.dp else 98.dp,
                    animationSpec = tween(durationMillis = tokens.animation.normalMs),
                    label = "snackbar_bottom_pad"
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(
                            start = 20.dp,
                            end = 20.dp,
                            bottom = snackbarBottomPad
                        )
                ) { data ->
                    Box(
                        modifier = Modifier
                            .neumorphicRaised(
                                cornerRadius = tokens.radius.pill,
                                elevation = OriaElevation.FLOATING,
                                colors = colors,
                                customSurface = colors.surfaceElevated,
                                accentRim = true
                            )
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
    }

    if (showGlobalAudioSheet) {
        AudioPlayerSheet(
            audioState = audioState,
            chapterTitle = "${readerState.currentBook?.name.orEmpty()} ${readerState.currentChapter?.chapterNumber ?: ""}".trim(),
            onDismiss = { showGlobalAudioSheet = false },
            onPlayChapter = { oriaViewModel.playChapterAudio() },
            onPause = { oriaViewModel.pauseAudio() },
            onResume = { oriaViewModel.resumeAudio() },
            onStop = { oriaViewModel.stopAudio() },
            onPrev = { oriaViewModel.skipAudioPrev() },
            onNext = { oriaViewModel.skipAudioNext() },
            onPrevChapter = { oriaViewModel.skipAudioChapter(forward = false) },
            onNextChapter = { oriaViewModel.skipAudioChapter(forward = true) },
            onSetSpeed = { oriaViewModel.setAudioSpeed(it) },
            onSetPitch = { oriaViewModel.setAudioPitch(it) },
            onSelectVoice = { oriaViewModel.selectAudioVoice(it) },
            onPreviewVoice = { oriaViewModel.previewAudioVoice(it) },
            onSetVerseByVerse = { oriaViewModel.setAudioVerseByVerse(it) },
            onSetAutoAdvance = { oriaViewModel.setAudioAutoAdvance(it) },
            onSetSleepTimer = { oriaViewModel.setAudioSleepTimer(it) },
            onImportAudioFile = { uri, title ->
                oriaViewModel.playImportedAudioFile(uri, title)
                oriaViewModel.notifyMessage("Playing imported audio: $title")
            },
            onOpenVoiceSelector = {
                showGlobalAudioSheet = false
                showGlobalVoiceSelector = true
            }
        )
    }

    if (showGlobalVoiceSelector) {
        VoiceSelectorModal(
            audioState = audioState,
            onDismiss = { showGlobalVoiceSelector = false },
            onSelectPersona = { oriaViewModel.applyNarratorPersona(it) },
            onSetPitch = { oriaViewModel.setAudioPitch(it) },
            onSelectVoice = { oriaViewModel.selectAudioVoice(it) },
            onPreviewVoice = { oriaViewModel.previewAudioVoice(it) },
            onPreviewCurrent = { oriaViewModel.previewCurrentAudioVoice() }
        )
    }

    if (showGlobalTranslationSheet) {
        TranslationLibrarySheet(
            translations = allTranslations,
            activeCode = readerState.translationCode,
            importProgress = importProgress,
            importError = importError,
            integrityReports = integrityReports,
            onDismiss = { showGlobalTranslationSheet = false },
            onSelectTranslation = { oriaViewModel.switchTranslation(it) },
            onInstallOffline = { oriaViewModel.installTranslation(it, fromNetwork = false) },
            onDownloadOnline = { oriaViewModel.installTranslation(it, fromNetwork = true) },
            onInstallAllOffline = { oriaViewModel.installAllTranslations() },
            onVerify = { oriaViewModel.verifyTranslation(it) },
            onUninstall = { oriaViewModel.uninstallTranslation(it) },
            onDismissError = { oriaViewModel.dismissImportError() }
        )
    }
}
