package com.example.ui.study

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.components.EmptyState
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicInput
import com.example.core.components.RegisterScrollToTop
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.data.repository.ResolvedCrossReference
import com.example.domain.bible.BibleSearchEngine
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.reference.BibleReferenceDataA
import com.example.domain.reference.BibleReferenceDataB
import com.example.domain.reference.BibleReferenceDataC
import com.example.domain.reference.BookIntroductionsData
import com.example.domain.reference.LexiconLanguage
import com.example.domain.reference.RefCitation
import com.example.domain.reference.ReferenceEntry
import com.example.domain.reference.ReferenceToolType
import com.example.domain.reference.StrongsLexiconData
import com.example.domain.reference.WordStudiesAndJourneysData
import com.example.ui.OriaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReferenceToolsView(
    viewModel: OriaViewModel,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    bottomPadding: PaddingValues
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val scope = rememberCoroutineScope()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val crossRefState by viewModel.crossRefState.collectAsStateWithLifecycle()

    var selectedTool by remember { mutableStateOf(ReferenceToolType.CROSS_REFS) }
    var filterQuery by remember { mutableStateOf("") }
    var xrefInput by remember { mutableStateOf("John 3:16") }
    var lexiconLanguage by remember { mutableStateOf<LexiconLanguage?>(null) }

    // Recursive offline cross-reference chain cache & expand state
    val expandedChains = remember { mutableStateMapOf<String, Boolean>() }
    val chainCache = remember { mutableStateMapOf<String, List<ResolvedCrossReference>>() }
    val chainLoading = remember { mutableStateMapOf<String, Boolean>() }

    // Load live cross-references when switching into Cross-Refs explorer
    LaunchedEffect(selectedTool) {
        if (selectedTool == ReferenceToolType.CROSS_REFS && crossRefState.references.isEmpty()) {
            val firstVerse = readerState.verses.firstOrNull()
            if (firstVerse != null) {
                xrefInput = "${firstVerse.bookName} ${firstVerse.chapterNumber}:${firstVerse.verseNumber}"
                viewModel.loadCrossReferences(firstVerse)
            }
        }
    }

    fun lookupCrossRefByText(raw: String) {
        val parsed = BibleSearchEngine.parseReference(raw) ?: return
        val tr = readerState.translationCode
        expandedChains.clear()
        val tempVerse = com.example.data.local.VerseEntity(
            id = "${tr}_${parsed.usfmCode}_${parsed.chapterNumber}_${parsed.startVerse ?: 1}",
            translationCode = tr,
            bookId = "${tr}_${parsed.usfmCode}",
            usfmCode = parsed.usfmCode,
            bookName = parsed.bookName,
            chapterNumber = parsed.chapterNumber,
            verseNumber = parsed.startVerse ?: 1,
            text = ""
        )
        viewModel.loadCrossReferences(tempVerse)
    }

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)
    ) {
        // Horizontal Tool Switcher covering all reference tools including Strong's Lexicon
        item(key = "tool_switcher") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ReferenceToolType.entries) { tool ->
                    StudyPillChip(
                        label = tool.title,
                        selected = selectedTool == tool,
                        onClick = {
                            selectedTool = tool
                            filterQuery = ""
                        },
                        testTag = "ref_tool_${tool.name.lowercase()}"
                    )
                }
            }
        }

        // Prominent Editorial Distinction Notice
        item(key = "editorial_banner") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(18.dp))
                Text(
                    text = "Editorial Reference · Study summaries & lexicon notes are clearly separate from canonical Scripture. Tap any reference pill to open the Bible text directly.",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }

        when (selectedTool) {
            ReferenceToolType.CROSS_REFS -> {
                item(key = "xref_search") {
                    NeumorphicInput(
                        value = xrefInput,
                        onValueChange = { xrefInput = it },
                        placeholder = "Enter verse (e.g., John 3:16, Rom 8:28)",
                        leadingIcon = Icons.Rounded.Search,
                        imeAction = ImeAction.Search,
                        onImeAction = { lookupCrossRefByText(xrefInput) }
                    )
                }
                item(key = "xref_quick_examples") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("John 3:16", "Psalm 23:1", "Romans 8:28", "Isaiah 53:5", "Matt 5:3").forEach { sample ->
                            StudyPillChip(label = sample, selected = false, onClick = {
                                xrefInput = sample
                                lookupCrossRefByText(sample)
                            })
                        }
                    }
                }
                if (crossRefState.isLoading) {
                    item { Text("Resolving offline cross-references...", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary) }
                } else if (crossRefState.references.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Rounded.Search,
                            title = "Explore cross-references",
                            message = "Enter any Bible verse reference above to inspect linked passages and expand multi-hop cross-reference chains offline."
                        )
                    }
                } else {
                    item {
                        val src = crossRefState.sourceVerse
                        Text(
                            text = "Links for ${src?.bookName.orEmpty()} ${src?.chapterNumber ?: ""}:${src?.verseNumber ?: ""} (${crossRefState.references.size} found)",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primaryAccent
                        )
                    }
                    items(crossRefState.references, key = { "xr_${it.usfmCode}_${it.chapterNumber}_${it.startVerse}" }) { xr ->
                        val chainKey = "${xr.usfmCode}_${xr.chapterNumber}_${xr.startVerse}"
                        val isExpanded = expandedChains[chainKey] == true
                        val nestedLinks = chainCache[chainKey].orEmpty()
                        val isLoadingNested = chainLoading[chainKey] == true

                        NeumorphicCard(
                            elevation = OriaElevation.SUBTLE,
                            onClick = { onOpenPassage(xr.usfmCode, xr.chapterNumber, xr.startVerse) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = xr.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colors.primaryAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(tokens.radius.pill))
                                        .clickable(role = Role.Button) {
                                            val next = !isExpanded
                                            expandedChains[chainKey] = next
                                            if (next && !chainCache.containsKey(chainKey)) {
                                                chainLoading[chainKey] = true
                                                scope.launch {
                                                    val fetched = viewModel.fetchCrossReferenceChain(
                                                        xr.usfmCode,
                                                        xr.chapterNumber,
                                                        xr.startVerse
                                                    ).filterNot {
                                                        it.usfmCode == crossRefState.sourceVerse?.usfmCode &&
                                                            it.chapterNumber == crossRefState.sourceVerse?.chapterNumber &&
                                                            it.startVerse == crossRefState.sourceVerse?.verseNumber
                                                    }.take(6)
                                                    chainCache[chainKey] = fetched
                                                    chainLoading[chainKey] = false
                                                }
                                            }
                                        }
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isExpanded) "Hide chain" else "Expand chain",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.secondaryAccent
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (isExpanded) "Collapse cross-reference chain" else "Expand cross-reference chain",
                                        tint = colors.secondaryAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(xr.previewText, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp, start = 10.dp)
                                        .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 1.5.dp)
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    when {
                                        isLoadingNested -> Text(
                                            text = "Loading connected passages...",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary
                                        )
                                        nestedLinks.isEmpty() -> Text(
                                            text = "No further linked passages indexed for ${xr.label}.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textTertiary
                                        )
                                        else -> {
                                            Text(
                                                text = "CHAINED FROM ${xr.label.uppercase()}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.secondaryAccent
                                            )
                                            nestedLinks.forEach { link ->
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(tokens.radius.sm))
                                                        .clickable {
                                                            onOpenPassage(link.usfmCode, link.chapterNumber, link.startVerse)
                                                        }
                                                        .padding(vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "↳ ${link.label}",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        color = colors.primaryAccent
                                                    )
                                                    Text(
                                                        text = link.previewText,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = colors.textSecondary,
                                                        maxLines = 2
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ReferenceToolType.STRONGS -> {
                item(key = "strongs_search") {
                    NeumorphicInput(
                        value = filterQuery,
                        onValueChange = { filterQuery = it },
                        placeholder = "Search Strong's ID (H2617, G26), word, or gloss...",
                        leadingIcon = Icons.Rounded.Search,
                        onClear = { filterQuery = "" },
                        testTag = "strongs_search_input"
                    )
                }
                item(key = "strongs_lang_filter") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudyPillChip(label = "All (${StrongsLexiconData.entries.size})", selected = lexiconLanguage == null, onClick = { lexiconLanguage = null })
                        StudyPillChip(
                            label = "Hebrew (OT)",
                            selected = lexiconLanguage == LexiconLanguage.HEBREW,
                            onClick = { lexiconLanguage = LexiconLanguage.HEBREW }
                        )
                        StudyPillChip(
                            label = "Greek (NT)",
                            selected = lexiconLanguage == LexiconLanguage.GREEK,
                            onClick = { lexiconLanguage = LexiconLanguage.GREEK }
                        )
                    }
                }
                val results = StrongsLexiconData.search(filterQuery, lexiconLanguage)
                if (results.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Rounded.Search,
                            title = "No lexicon entries found",
                            message = "Try searching H430, H2617, G26, G3056, grace, love, or peace."
                        )
                    }
                } else {
                    items(results, key = { it.strongsNumber }) { entry ->
                        NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(tokens.radius.pill))
                                        .background(colors.primaryAccentSoft)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${entry.strongsNumber} · ${entry.language.label}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.primaryAccent
                                    )
                                }
                                Text(
                                    text = entry.originalScript,
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                                    color = colors.textPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${entry.transliteration}  ·  ${entry.gloss}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${entry.pronunciation} · ${entry.partOfSpeech}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textTertiary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(entry.definition, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(entry.theologicalNote, style = MaterialTheme.typography.bodySmall, color = colors.secondaryAccent)
                            CitationChipRow(entry.citations, onOpenPassage)
                        }
                    }
                }
            }

            ReferenceToolType.TIMELINE -> {
                item(key = "tl_filter") {
                    NeumorphicInput(value = filterQuery, onValueChange = { filterQuery = it }, placeholder = "Filter eras or events", leadingIcon = Icons.Rounded.Search, onClear = { filterQuery = "" })
                }
                val q = filterQuery.trim().lowercase()
                val itemsList = BibleReferenceDataB.timeline.filter {
                    q.isEmpty() || it.title.lowercase().contains(q) || it.era.lowercase().contains(q) || it.summary.lowercase().contains(q)
                }
                items(itemsList, key = { it.id }) { t ->
                    NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                        Text("${t.era.uppercase()} · ${t.approxDate}", style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                        Text(t.title, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        Text(t.summary, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        CitationChipRow(t.citations, onOpenPassage)
                    }
                }
            }

            ReferenceToolType.GENEALOGY -> {
                item(key = "gen_filter") {
                    NeumorphicInput(value = filterQuery, onValueChange = { filterQuery = it }, placeholder = "Filter lineage or tribes", leadingIcon = Icons.Rounded.Search, onClear = { filterQuery = "" })
                }
                val q = filterQuery.trim().lowercase()
                val nodes = BibleReferenceDataC.genealogies.filter {
                    q.isEmpty() || it.name.lowercase().contains(q) || it.lineage.lowercase().contains(q) || it.note.lowercase().contains(q)
                }
                items(nodes, key = { it.id }) { g ->
                    NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                        Text("${g.lineage.uppercase()} · ${g.relationship}", style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                        Text(g.name, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        Text(g.note, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        CitationChipRow(g.citations, onOpenPassage)
                    }
                }
            }

            ReferenceToolType.HARMONY -> {
                item(key = "hm_filter") {
                    NeumorphicInput(value = filterQuery, onValueChange = { filterQuery = it }, placeholder = "Filter Gospel events", leadingIcon = Icons.Rounded.Search, onClear = { filterQuery = "" })
                }
                val q = filterQuery.trim().lowercase()
                val events = BibleReferenceDataC.gospelHarmony.filter {
                    q.isEmpty() || it.event.lowercase().contains(q) || it.period.lowercase().contains(q)
                }
                items(events, key = { it.id }) { h ->
                    val cites = listOfNotNull(h.matthew, h.mark, h.luke, h.john)
                    NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                        Text(h.period.uppercase(), style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                        Text(h.event, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        CitationChipRow(cites, onOpenPassage)
                    }
                }
            }

            ReferenceToolType.BOOK_INTROS -> {
                item(key = "bi_filter") {
                    NeumorphicInput(value = filterQuery, onValueChange = { filterQuery = it }, placeholder = "Search all 66 books or themes...", leadingIcon = Icons.Rounded.Search, onClear = { filterQuery = "" })
                }
                val q = filterQuery.trim().lowercase()
                val intros = BookIntroductionsData.all.filter {
                    q.isEmpty() || it.bookName.lowercase().contains(q) || it.division.lowercase().contains(q) || it.coreTheme.lowercase().contains(q)
                }
                items(intros, key = { it.usfmCode }) { b ->
                    NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                        val flag = if (b.isDateDisputed) " · DATE/AUTHOR DEBATED" else ""
                        Text("${b.testament} · ${b.division}$flag".uppercase(), style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                        Text(b.bookName, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        Text(b.coreTheme, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Authorship: ${b.authorshipTradition}", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        Text("Date: ${b.approxDate}", style = MaterialTheme.typography.bodySmall, color = colors.textTertiary)
                        Text("Reflection: ${b.reflectionQuestion}", style = MaterialTheme.typography.labelSmall, color = colors.secondaryAccent)
                        CitationChipRow(b.keyCitations, onOpenPassage)
                    }
                }
            }

            else -> {
                val dataset: List<ReferenceEntry> = when (selectedTool) {
                    ReferenceToolType.WORD_STUDIES -> WordStudiesAndJourneysData.wordStudies
                    ReferenceToolType.DICTIONARY -> BibleReferenceDataA.dictionary
                    ReferenceToolType.GLOSSARY -> BibleReferenceDataA.glossary
                    ReferenceToolType.CHARACTERS -> BibleReferenceDataA.characters
                    ReferenceToolType.PLACES -> BibleReferenceDataA.places
                    ReferenceToolType.MIRACLES -> BibleReferenceDataB.miracles
                    ReferenceToolType.PARABLES -> BibleReferenceDataB.parables
                    ReferenceToolType.PROPHECIES -> BibleReferenceDataC.prophecies
                    else -> emptyList()
                }
                item(key = "generic_filter") {
                    NeumorphicInput(
                        value = filterQuery,
                        onValueChange = { filterQuery = it },
                        placeholder = "Search ${selectedTool.title.lowercase()}...",
                        leadingIcon = Icons.Rounded.Search,
                        onClear = { filterQuery = "" }
                    )
                }
                val q = filterQuery.trim().lowercase()
                val filtered = dataset.filter {
                    q.isEmpty() || it.title.lowercase().contains(q) || it.category.lowercase().contains(q) || it.summary.lowercase().contains(q)
                }
                items(filtered, key = { it.id }) { entry ->
                    NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                        val eyebrow = listOfNotNull(entry.category.ifBlank { null }, entry.meta.ifBlank { null }).joinToString(" · ")
                        if (eyebrow.isNotBlank()) {
                            Text(eyebrow.uppercase(), style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                        }
                        Text(entry.title, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        Text(entry.summary, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        CitationChipRow(entry.citations, onOpenPassage)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CitationChipRow(
    citations: List<RefCitation>,
    onOpenPassage: (String, Int, Int) -> Unit
) {
    if (citations.isEmpty()) return
    val colors = OriaTheme.colors
    val tokens = OriaTheme.tokens
    Spacer(modifier = Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        citations.forEach { c ->
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(tokens.radius.pill))
                    .background(colors.primaryAccentSoft)
                    .clickable(role = Role.Button) {
                        val resolved = CanonicalBibleCatalog.byUsfmCode[c.usfmCode]?.usfmCode ?: c.usfmCode
                        onOpenPassage(resolved, c.chapter, c.verse)
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = c.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryAccent
                )
            }
        }
    }
}
