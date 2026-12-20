package com.example.ui.study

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.components.EmptyState
import com.example.core.components.LoadingState
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicInput
import com.example.core.components.RegisterScrollToTop
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaTypographyTokens
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.domain.bible.BibleSearchEngine
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.bible.SearchMatchMode
import com.example.domain.bible.SearchScope
import com.example.ui.OriaViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedSearchView(
    viewModel: OriaViewModel,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    bottomPadding: PaddingValues
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val state by viewModel.advancedSearchState.collectAsStateWithLifecycle()
    val installedTranslations by viewModel.installedTranslations.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()

    var showBookFilterModal by remember { mutableStateOf(false) }

    val suggestions = remember(state.query, searchHistory) {
        BibleSearchEngine.suggestions(state.query, searchHistory.map { it.query })
    }

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)
    ) {
        item(key = "search_bar") {
            NeumorphicInput(
                value = state.query,
                onValueChange = { viewModel.updateAdvancedSearchQuery(it) },
                placeholder = "Search word, \"exact phrase\", or John 3:16",
                leadingIcon = Icons.Rounded.Search,
                imeAction = ImeAction.Search,
                onImeAction = { viewModel.runAdvancedSearch() },
                onClear = { viewModel.clearAdvancedSearch() },
                testTag = "study_search_input"
            )
        }

        // Match Mode Chips
        item(key = "match_modes") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SearchMatchMode.entries) { mode ->
                    StudyPillChip(
                        label = mode.label,
                        selected = state.matchMode == mode,
                        onClick = { viewModel.setSearchMatchMode(mode) }
                    )
                }
            }
        }

        // Scope Chips (All / OT / NT / Single Book)
        item(key = "scope_filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SearchScope.entries) { sc ->
                    val label = if (sc == SearchScope.BOOK && state.bookUsfmCode != null) {
                        CanonicalBibleCatalog.byUsfmCode[state.bookUsfmCode]?.englishName ?: sc.label
                    } else {
                        sc.label
                    }
                    StudyPillChip(
                        label = label,
                        selected = state.scope == sc,
                        onClick = {
                            if (sc == SearchScope.BOOK) {
                                showBookFilterModal = true
                            } else {
                                viewModel.setSearchScope(sc)
                            }
                        }
                    )
                }
            }
        }

        // Multi-Translation Installed Selector
        if (installedTranslations.isNotEmpty()) {
            item(key = "translation_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "INSTALLED TRANSLATIONS (${state.selectedTranslations.size} SELECTED)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(installedTranslations, key = { it.code }) { tr ->
                            StudyPillChip(
                                label = tr.code,
                                selected = tr.code in state.selectedTranslations,
                                onClick = { viewModel.toggleSearchTranslation(tr.code) }
                            )
                        }
                    }
                }
            }
        }

        // Suggestions & Recent Searches before or while typing
        if (!state.hasSearched) {
            if (searchHistory.isNotEmpty()) {
                item(key = "recent_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RECENT SEARCHES",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textTertiary
                        )
                        Text(
                            text = "Clear all",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(role = Role.Button) { viewModel.clearSearchHistory() }
                                .padding(horizontal = 10.dp, vertical = 14.dp)
                        )
                    }
                }
                items(searchHistory.take(6), key = { "sh_${it.id}" }) { item ->
                    NeumorphicCard(
                        elevation = OriaElevation.SUBTLE,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        onClick = { viewModel.runAdvancedSearch(item.query) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = colors.textTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.query,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${item.resultCount} offline matches",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textTertiary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) { viewModel.deleteSearchHistoryItem(item.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove search history item",
                                    tint = colors.textTertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            item(key = "suggestions_block") {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "TRY SEARCHING",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textTertiary
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { term ->
                        StudyPillChip(
                            label = term,
                            selected = false,
                            onClick = { viewModel.runAdvancedSearch(term) }
                        )
                    }
                }
            }
        } else if (state.isSearching) {
            item(key = "searching") {
                LoadingState(message = "Searching SQLite FTS4 index offline...")
            }
        } else {
            // Direct Reference Hit Card
            state.response.referenceHit?.let { hit ->
                item(key = "ref_hit") {
                    NeumorphicCard(
                        elevation = OriaElevation.SOFT,
                        accentRim = true,
                        onClick = {
                            onOpenPassage(hit.usfmCode, hit.chapterNumber, hit.startVerse ?: 1)
                        },
                        testTag = "search_reference_hit_card"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = colors.primaryAccent
                                )
                                Column {
                                    Text(
                                        text = "DIRECT PASSAGE MATCH",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent
                                    )
                                    val verseSuffix = when {
                                        hit.startVerse != null && hit.endVerse != null -> ":${hit.startVerse}-${hit.endVerse}"
                                        hit.startVerse != null -> ":${hit.startVerse}"
                                        else -> ""
                                    }
                                    Text(
                                        text = "${hit.bookName} ${hit.chapterNumber}$verseSuffix",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open passage",
                                tint = colors.primaryAccent
                            )
                        }
                    }
                }
            }

            item(key = "results_summary") {
                val engineLabel = if (state.response.usedFts) "FTS4" else "Offline"
                Text(
                    text = "${state.response.results.size} results · $engineLabel index · ${state.selectedTranslations.joinToString(", ")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
            }

            if (state.response.results.isEmpty()) {
                item(key = "empty_results") {
                    EmptyState(
                        icon = Icons.Rounded.Search,
                        title = "No matching verses",
                        message = "Try switching match mode to 'Any Word', expanding scope to 'All Bible', or searching a direct reference like Romans 8:28."
                    )
                }
            } else {
                items(state.response.results, key = { "sr_${it.id}" }) { verse ->
                    val highlighted = remember(verse.text, state.response.matchedTerms, colors.primaryAccentSoft, colors.primaryAccent) {
                        highlightMatches(
                            text = verse.text,
                            terms = state.response.matchedTerms,
                            highlightBg = colors.primaryAccentSoft,
                            highlightFg = colors.primaryAccent
                        )
                    }
                    NeumorphicCard(
                        elevation = OriaElevation.SUBTLE,
                        onClick = { onOpenPassage(verse.usfmCode, verse.chapterNumber, verse.verseNumber) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${verse.bookName} ${verse.chapterNumber}:${verse.verseNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent
                            )
                            Text(
                                text = verse.translationCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textTertiary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = highlighted,
                            style = OriaTypographyTokens.scriptureBody.copy(fontSize = 15.5.sp, lineHeight = 23.sp),
                            color = colors.textPrimary,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (showBookFilterModal) {
        var bookFilterQuery by remember { mutableStateOf("") }
        val matchingBooks = remember(bookFilterQuery) {
            val q = bookFilterQuery.trim().lowercase()
            if (q.isEmpty()) CanonicalBibleCatalog.books
            else CanonicalBibleCatalog.books.filter {
                it.englishName.lowercase().contains(q) || it.usfmCode.lowercase().contains(q)
            }
        }
        NeumorphicBottomSheet(
            onDismissRequest = { showBookFilterModal = false },
            title = "Filter by Book",
            subtitle = "Scope full-text search to a single canonical book"
        ) {
            NeumorphicInput(
                value = bookFilterQuery,
                onValueChange = { bookFilterQuery = it },
                placeholder = "Search 66 books...",
                leadingIcon = Icons.Rounded.Search,
                onClear = { bookFilterQuery = "" },
                testTag = "search_book_filter_input"
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (bookFilterQuery.isBlank()) {
                    item {
                        StudyPillChip(
                            label = "All 66 Books",
                            selected = state.bookUsfmCode == null,
                            onClick = {
                                viewModel.setSearchBook(null)
                                showBookFilterModal = false
                            }
                        )
                    }
                }
                items(matchingBooks, key = { it.usfmCode }) { spec ->
                    val selected = state.bookUsfmCode == spec.usfmCode && state.scope == SearchScope.BOOK
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(tokens.radius.md))
                            .background(if (selected) colors.primaryAccentSoft else colors.surface)
                            .border(1.dp, if (selected) colors.primaryAccent else colors.divider, RoundedCornerShape(tokens.radius.md))
                            .clickable(role = Role.Button) {
                                viewModel.setSearchBook(spec.usfmCode)
                                showBookFilterModal = false
                            }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = spec.englishName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (selected) colors.primaryAccent else colors.textPrimary
                        )
                        Text(
                            text = "${spec.testament} · ${spec.expectedChapters} ch",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textTertiary
                        )
                    }
                }
            }
        }
    }
}

private fun highlightMatches(
    text: String,
    terms: List<String>,
    highlightBg: androidx.compose.ui.graphics.Color,
    highlightFg: androidx.compose.ui.graphics.Color
): AnnotatedString {
    if (terms.isEmpty()) return AnnotatedString(text)
    val pattern = terms.sortedByDescending { it.length }
        .joinToString("|") { Regex.escape(it) }
    val regex = Regex(pattern, RegexOption.IGNORE_CASE)
    return buildAnnotatedString {
        append(text)
        regex.findAll(text).forEach { m ->
            addStyle(
                style = SpanStyle(
                    background = highlightBg,
                    color = highlightFg,
                    fontWeight = FontWeight.Bold
                ),
                start = m.range.first,
                end = m.range.last + 1
            )
        }
    }
}

@Composable
internal fun StudyPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    leadingDotColor: androidx.compose.ui.graphics.Color? = null,
    testTag: String? = null
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    Row(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .then(
                if (selected) {
                    Modifier.neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 2.5.dp)
                } else {
                    Modifier.neumorphicRaised(cornerRadius = tokens.radius.pill, elevation = OriaElevation.SUBTLE, colors = colors)
                }
            )
            .clip(RoundedCornerShape(tokens.radius.pill))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (leadingDotColor != null) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(leadingDotColor)
                    .border(0.8.dp, colors.divider, CircleShape)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) colors.primaryAccent else colors.textSecondary,
            maxLines = 1
        )
    }
}
