package com.example.ui.study

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.components.LocalTabRetapCoordinator
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.TabRetapCoordinator
import com.example.core.components.TabRetapEffect
import com.example.core.designsystem.OriaTheme
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.ui.OriaViewModel

enum class StudyTab(val label: String) {
    SEARCH("Search"),
    BOOKMARKS("Bookmarks"),
    HIGHLIGHTS("Highlights"),
    NOTES("Notes"),
    PLANS("Plans"),
    TOOLS("Tools"),
    WORLD("World"),
    MEMORY("Memory"),
    INSIGHTS("Insights")
}

@Composable
fun StudyScreen(
    viewModel: OriaViewModel,
    initialTab: Int = 0,
    reTapSignal: Int = 0,
    onOpenBibleChapter: (String, Int) -> Unit,
    onOpenBiblePassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit = { usfm, ch, _ ->
        val name = CanonicalBibleCatalog.byUsfmCode[usfm]?.englishName ?: usfm
        onOpenBibleChapter(name, ch)
    },
    bottomPadding: PaddingValues = PaddingValues(bottom = 112.dp)
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    var selectedTab by remember(initialTab) {
        mutableIntStateOf(initialTab.coerceIn(0, StudyTab.entries.lastIndex))
    }
    var triggerCreateNote by remember { mutableStateOf(false) }
    val tabRowState = rememberLazyListState()
    val retapCoordinator = remember { TabRetapCoordinator() }

    TabRetapEffect(
        reTapSignal = reTapSignal,
        coordinator = retapCoordinator,
        onResetToFirstScreen = {
            if (selectedTab != 0) selectedTab = 0
        }
    )

    // Ensure pressing system Back inside secondary Study tabs returns to Search first
    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    LaunchedEffect(selectedTab) {
        tabRowState.animateScrollToItem(selectedTab)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = tokens.dimensions.maxContentWidth)
                .statusBarsPadding()
                .padding(horizontal = tokens.spacing.screenHorizontal)
        ) {
            Spacer(modifier = Modifier.height(tokens.spacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "STUDY SPACE",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryAccent
                    )
                    Text(
                        text = StudyTab.entries[selectedTab].label,
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.textPrimary
                    )
                }

                NeumorphicIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Create new study note",
                    onClick = {
                        selectedTab = StudyTab.NOTES.ordinal
                        triggerCreateNote = true
                    },
                    tint = colors.primaryAccent,
                    testTag = "study_new_note_btn"
                )
            }

            Spacer(modifier = Modifier.height(tokens.spacing.md))

            LazyRow(
                state = tabRowState,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(StudyTab.entries) { idx, tab ->
                    StudyPillChip(
                        label = tab.label,
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        testTag = "study_tab_$idx"
                    )
                }
            }

            Spacer(modifier = Modifier.height(tokens.spacing.md))

            CompositionLocalProvider(LocalTabRetapCoordinator provides retapCoordinator) {
                AnimatedContent(
                    targetState = StudyTab.entries[selectedTab],
                    transitionSpec = {
                        val forward = targetState.ordinal >= initialState.ordinal
                        val offset = { width: Int -> if (forward) width / 10 else -width / 10 }
                        val exitOffset = { width: Int -> if (forward) -width / 12 else width / 12 }
                        (slideInHorizontally(tween(220), initialOffsetX = offset) + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(180), targetOffsetX = exitOffset) + fadeOut(tween(150)))
                    },
                    label = "study_tab_content",
                    modifier = Modifier.weight(1f)
                ) { tab ->
                when (tab) {
                    StudyTab.SEARCH -> AdvancedSearchView(
                        viewModel = viewModel,
                        onOpenPassage = onOpenBiblePassage,
                        bottomPadding = bottomPadding
                    )
                    StudyTab.BOOKMARKS -> BookmarksManagerView(
                        viewModel = viewModel,
                        onOpenPassage = onOpenBiblePassage,
                        bottomPadding = bottomPadding
                    )
                    StudyTab.HIGHLIGHTS -> HighlightsManagerView(
                        viewModel = viewModel,
                        onOpenPassage = onOpenBiblePassage,
                        bottomPadding = bottomPadding
                    )
                    StudyTab.NOTES -> NotesNotebookView(
                        viewModel = viewModel,
                        onOpenPassage = onOpenBiblePassage,
                        bottomPadding = bottomPadding,
                        showCreateExternal = triggerCreateNote,
                        onDismissCreateExternal = { triggerCreateNote = false }
                    )
                    StudyTab.PLANS -> ReadingPlansView(
                        viewModel = viewModel,
                        onOpenPassage = onOpenBiblePassage,
                        bottomPadding = bottomPadding
                    )
                    StudyTab.TOOLS -> ReferenceToolsView(
                        viewModel = viewModel,
                        onOpenPassage = onOpenBiblePassage,
                        bottomPadding = bottomPadding
                    )
                    StudyTab.WORLD -> WorldExplorerView(
                        onOpenPassage = onOpenBiblePassage,
                        bottomPadding = bottomPadding
                    )
                    StudyTab.MEMORY -> MemoryVersesView(
                        viewModel = viewModel,
                        onOpenPassage = onOpenBiblePassage,
                        bottomPadding = bottomPadding
                    )
                    StudyTab.INSIGHTS -> InsightsView(
                        viewModel = viewModel,
                        bottomPadding = bottomPadding
                    )
                }
            }
            }
        }
    }
}
