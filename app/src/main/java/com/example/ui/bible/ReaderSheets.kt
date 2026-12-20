package com.example.ui.bible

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.components.EmptyState
import com.example.core.components.LoadingState
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicBreadcrumbs
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.NeumorphicSegmentedTabs
import com.example.core.components.NeumorphicToggle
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
import com.example.data.local.BookEntity
import com.example.data.local.ChapterEntity
import com.example.data.repository.UserSettings
import com.example.ui.CrossReferenceUiState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@Composable
fun BookChapterVersePickerSheet(
    translationCode: String,
    books: List<BookEntity>,
    currentBook: BookEntity?,
    currentChapterNumber: Int,
    loadChaptersForBook: suspend (String) -> List<ChapterEntity>,
    onDismiss: () -> Unit,
    onSelectPassage: (usfmCode: String, chapterNumber: Int, verseNumber: Int?) -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val scope = rememberCoroutineScope()

    var selectedTestament by remember { mutableIntStateOf(if (currentBook?.testament == "NT") 1 else 0) }
    var bookSearchQuery by remember { mutableStateOf("") }
    var pickedBook by remember { mutableStateOf<BookEntity?>(null) }
    var pickedChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    var pickedBookChapters by remember { mutableStateOf<List<ChapterEntity>>(emptyList()) }

    val title = when {
        pickedBook != null && pickedChapter != null -> "${pickedBook?.name} ${pickedChapter?.chapterNumber}"
        pickedBook != null -> pickedBook?.name.orEmpty()
        else -> "Select Scripture"
    }
    val subtitle = when {
        pickedBook != null && pickedChapter != null -> "Jump to a verse or open from verse 1"
        pickedBook != null -> "${pickedBook?.chapterCount} canonical chapters in $translationCode"
        else -> "Complete 66-book canon (39 OT · 27 NT) in $translationCode"
    }

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = title,
        subtitle = subtitle
    ) {
        if (pickedBook != null) {
            val bk = pickedBook!!
            val crumbs = buildList<Pair<String, (() -> Unit)?>> {
                add(bk.testament to {
                    pickedChapter = null
                    pickedBook = null
                })
                add(bk.name to if (pickedChapter != null) {
                    { pickedChapter = null }
                } else null)
                pickedChapter?.let { ch ->
                    add("Ch. ${ch.chapterNumber}" to null)
                }
            }
            NeumorphicBreadcrumbs(
                segments = crumbs,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        when {
            // Step 3: Verse picker
            pickedBook != null && pickedChapter != null -> {
                val book = pickedBook!!
                val chapter = pickedChapter!!
                val verseNums = (1..chapter.verseCount.coerceAtLeast(1)).toList()

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 54.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(verseNums) { vNum ->
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                                .clip(RoundedCornerShape(tokens.radius.md))
                                .clickable(role = Role.Button) {
                                    onSelectPassage(book.usfmCode, chapter.chapterNumber, vNum)
                                    onDismiss()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$vNum",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.primaryAccent
                            )
                        }
                    }
                }
            }

            // Step 2: Chapter picker
            pickedBook != null -> {
                val book = pickedBook!!
                val chNums = if (pickedBookChapters.isNotEmpty()) {
                    pickedBookChapters
                } else {
                    (1..book.chapterCount).map {
                        ChapterEntity(id = "${book.id}_$it", bookId = book.id, chapterNumber = it, summary = "", verseCount = 0)
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 58.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(chNums, key = { it.chapterNumber }) { ch ->
                        val isCurrent = book.usfmCode == currentBook?.usfmCode && ch.chapterNumber == currentChapterNumber
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 50.dp)
                                .then(
                                    if (isCurrent) {
                                        Modifier.neumorphicRaised(
                                            cornerRadius = tokens.radius.md,
                                            elevation = OriaElevation.SUBTLE,
                                            colors = colors,
                                            accentRim = true
                                        )
                                    } else {
                                        Modifier.neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                                    }
                                )
                                .clip(RoundedCornerShape(tokens.radius.md))
                                .clickable(role = Role.Button) {
                                    if (ch.verseCount > 0) {
                                        pickedChapter = ch
                                    } else {
                                        onSelectPassage(book.usfmCode, ch.chapterNumber, null)
                                        onDismiss()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${ch.chapterNumber}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.primaryAccent
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tip: Pick any chapter to choose a specific verse.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textTertiary
                )
            }

            // Step 1: Canonical 66-book picker (OT 39 / NT 27)
            else -> {
                NeumorphicInput(
                    value = bookSearchQuery,
                    onValueChange = { bookSearchQuery = it },
                    placeholder = "Search all 66 books (e.g. Psalms, John)...",
                    leadingIcon = Icons.Rounded.Search,
                    onClear = { bookSearchQuery = "" },
                    singleLine = true,
                    testTag = "book_picker_search_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                val otCount = remember(books) { books.count { it.testament == "OT" } }
                val ntCount = remember(books) { books.count { it.testament == "NT" } }
                if (bookSearchQuery.isBlank()) {
                    NeumorphicSegmentedTabs(
                        tabs = listOf("Old Testament ($otCount)", "New Testament ($ntCount)"),
                        selectedIndex = selectedTestament,
                        onSelect = { selectedTestament = it },
                        testTagPrefix = "testament_tab"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                val filteredBooks = remember(books, selectedTestament, bookSearchQuery) {
                    val q = bookSearchQuery.trim().lowercase()
                    if (q.isNotEmpty()) {
                        books.filter {
                            it.name.lowercase().contains(q) || it.usfmCode.lowercase().contains(q)
                        }
                    } else {
                        books.filter { if (selectedTestament == 0) it.testament == "OT" else it.testament == "NT" }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(filteredBooks, key = { it.id }) { book ->
                        val isCurrent = book.usfmCode == currentBook?.usfmCode
                        NeumorphicCard(
                            elevation = OriaElevation.SUBTLE,
                            accentRim = isCurrent,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            onClick = {
                                pickedBook = book
                                pickedBookChapters = emptyList()
                                scope.launch {
                                    pickedBookChapters = loadChaptersForBook(book.id)
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${book.bookOrder}. ${book.name}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isCurrent) colors.primaryAccent else colors.textPrimary
                                    )
                                    Text(
                                        text = "${book.category} · ${book.chapterCount} ${if (book.chapterCount == 1) "chapter" else "chapters"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textTertiary
                                    )
                                }
                                Text(
                                    text = book.usfmCode,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.secondaryAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CrossReferencesSheet(
    state: CrossReferenceUiState,
    onDismiss: () -> Unit,
    onJumpToReference: (usfmCode: String, chapterNumber: Int, verseNumber: Int) -> Unit
) {
    val colors = OriaTheme.colors
    val src = state.sourceVerse

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = if (src != null) "Cross-References · ${src.bookName} ${src.chapterNumber}:${src.verseNumber}" else "Cross-References",
        subtitle = "Treasury of Scripture Knowledge / OpenBible.info (CC-BY · Offline)"
    ) {
        when {
            state.isLoading -> LoadingState(message = "Resolving linked passages offline...")
            state.errorMessage != null -> Text(
                text = state.errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.error
            )
            state.references.isEmpty() -> EmptyState(
                icon = Icons.Rounded.Link,
                title = "No cross-references indexed",
                message = "Try another verse in this chapter to explore connected Scripture passages."
            )
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(state.references, key = { "${it.usfmCode}_${it.chapterNumber}_${it.startVerse}" }) { ref ->
                        NeumorphicCard(
                            elevation = OriaElevation.SUBTLE,
                            contentPadding = PaddingValues(14.dp),
                            onClick = {
                                onJumpToReference(ref.usfmCode, ref.chapterNumber, ref.startVerse)
                                onDismiss()
                            }
                        ) {
                            Text(
                                text = ref.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.primaryAccent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ref.previewText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReaderCustomizationSheet(
    settings: UserSettings,
    onDismiss: () -> Unit,
    onSetTheme: (OriaThemeMode) -> Unit,
    onSetFont: (OriaReaderFont) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetLineSpacing: (Float) -> Unit,
    onSetParagraphSpacing: (Float) -> Unit,
    onSetHorizontalMargin: (Float) -> Unit,
    onSetShowVerseNumbers: (Boolean) -> Unit,
    onSetShowSectionHeadings: (Boolean) -> Unit,
    onSetFullScreen: (Boolean) -> Unit,
    onSetKeepScreenAwake: (Boolean) -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = "Reading Studio",
        subtitle = "Saved automatically on this device"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 4 Reading Themes
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "READING ENVIRONMENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textTertiary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OriaThemeMode.entries.forEach { mode ->
                        val selected = settings.themeMode == mode
                        val preview = when (mode) {
                            OriaThemeMode.LIGHT -> LightOriaColors
                            OriaThemeMode.SEPIA -> SepiaOriaColors
                            OriaThemeMode.DARK -> DarkOriaColors
                            OriaThemeMode.AMOLED -> AmoledOriaColors
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 68.dp)
                                .testTag("reader_theme_${mode.storageKey}")
                                .clip(RoundedCornerShape(tokens.radius.md))
                                .background(preview.background)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) colors.primaryAccent else colors.divider,
                                    shape = RoundedCornerShape(tokens.radius.md)
                                )
                                .clickable(role = Role.RadioButton) { onSetTheme(mode) }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(preview.primaryAccent)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mode.displayName,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = preview.textPrimary
                            )
                        }
                    }
                }
            }

            // Font Family Selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "TYPEFACE",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textTertiary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OriaReaderFont.entries.forEach { font ->
                        val selected = settings.readerFont == font
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("reader_font_${font.storageKey}")
                                .then(
                                    if (selected) {
                                        Modifier.neumorphicInset(cornerRadius = tokens.radius.pill, colors = colors, depth = 2.5.dp)
                                    } else {
                                        Modifier.background(colors.surface, RoundedCornerShape(tokens.radius.pill))
                                            .border(1.dp, colors.divider, RoundedCornerShape(tokens.radius.pill))
                                    }
                                )
                                .clip(RoundedCornerShape(tokens.radius.pill))
                                .clickable(role = Role.RadioButton) { onSetFont(font) }
                                .padding(horizontal = 16.dp),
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
            }

            // Numeric Steppers
            StepperRow(
                label = "Font Size",
                valueLabel = "${(settings.fontScale * 100).toInt()}%",
                onDecrease = { onSetFontScale(settings.fontScale - 0.1f) },
                onIncrease = { onSetFontScale(settings.fontScale + 0.1f) }
            )
            StepperRow(
                label = "Line Spacing",
                valueLabel = String.format("%.2fx", settings.lineSpacingMultiplier),
                onDecrease = { onSetLineSpacing(settings.lineSpacingMultiplier - 0.1f) },
                onIncrease = { onSetLineSpacing(settings.lineSpacingMultiplier + 0.1f) }
            )
            StepperRow(
                label = "Paragraph Spacing",
                valueLabel = "${settings.paragraphSpacingDp.toInt()} dp",
                onDecrease = { onSetParagraphSpacing(settings.paragraphSpacingDp - 2f) },
                onIncrease = { onSetParagraphSpacing(settings.paragraphSpacingDp + 2f) }
            )
            StepperRow(
                label = "Reading Margins",
                valueLabel = "${settings.horizontalMarginDp.toInt()} dp",
                onDecrease = { onSetHorizontalMargin(settings.horizontalMarginDp - 4f) },
                onIncrease = { onSetHorizontalMargin(settings.horizontalMarginDp + 4f) }
            )

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.divider))

            // Toggles
            ToggleRow(
                title = "Verse Numbers",
                subtitle = "Superscript canonical numbers",
                checked = settings.showVerseNumbers,
                onCheckedChange = onSetShowVerseNumbers
            )
            ToggleRow(
                title = "Section Headings",
                subtitle = "USFM editorial headings when present",
                checked = settings.showSectionHeadings,
                onCheckedChange = onSetShowSectionHeadings
            )
            ToggleRow(
                title = "Full-Screen Reading",
                subtitle = "Hide navigation bars for distraction-free focus",
                checked = settings.fullScreenReading,
                onCheckedChange = onSetFullScreen
            )
            ToggleRow(
                title = "Keep Screen Awake",
                subtitle = "Prevent sleep while reading Scripture",
                checked = settings.keepScreenAwake,
                onCheckedChange = onSetKeepScreenAwake
            )
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    valueLabel: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    val colors = OriaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NeumorphicIconButton(
                icon = Icons.Rounded.Remove,
                contentDescription = "Decrease $label",
                onClick = onDecrease
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.primaryAccent
            )
            NeumorphicIconButton(
                icon = Icons.Rounded.Add,
                contentDescription = "Increase $label",
                onClick = onIncrease
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = OriaTheme.colors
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
            label = title
        )
    }
}

@Composable
fun BookIntroModal(
    entry: com.example.domain.reference.BookIntroEntry,
    localizedBookName: String,
    chapterCount: Int,
    onDismiss: () -> Unit,
    onJumpToRef: (usfmCode: String, chapterNumber: Int, verseNumber: Int) -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = localizedBookName.ifBlank { entry.bookName },
        subtitle = "${entry.division} · ${if (entry.testament == "OT") "Old Testament" else "New Testament"} · $chapterCount ${if (chapterCount == 1) "chapter" else "chapters"}"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 2.5.dp)
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "CORE THEME",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryAccent
                    )
                    Text(
                        text = entry.coreTheme,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = colors.textPrimary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeumorphicCard(
                    modifier = Modifier.weight(1f),
                    elevation = OriaElevation.SUBTLE,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Text(
                        text = "LITERARY STYLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = entry.literaryStyle,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary
                    )
                }
                NeumorphicCard(
                    modifier = Modifier.weight(1f),
                    elevation = OriaElevation.SUBTLE,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Text(
                        text = if (entry.isDateDisputed) "DATE (DEBATED)" else "APPROX. DATE",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = entry.approxDate,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary
                    )
                }
            }

            NeumorphicCard(
                elevation = OriaElevation.SUBTLE,
                contentPadding = PaddingValues(12.dp)
            ) {
                Text(
                    text = "AUTHORSHIP TRADITION",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textTertiary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = entry.authorshipTradition,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
            }

            NeumorphicCard(
                elevation = OriaElevation.SUBTLE,
                contentPadding = PaddingValues(12.dp)
            ) {
                Text(
                    text = "REFLECTION QUESTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryAccent
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = entry.reflectionQuestion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
            }

            if (entry.keyCitations.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "KEY PASSAGES",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(entry.keyCitations, key = { it.label }) { cite ->
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .neumorphicRaised(
                                        cornerRadius = tokens.radius.pill,
                                        elevation = OriaElevation.SUBTLE,
                                        colors = colors,
                                        accentRim = true
                                    )
                                    .clip(RoundedCornerShape(tokens.radius.pill))
                                    .clickable(role = Role.Button) {
                                        onJumpToRef(cite.usfmCode, cite.chapter, cite.verse)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cite.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.primaryAccent
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Editorial background summary — separate from canonical Scripture text.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary
            )
        }
    }
}

