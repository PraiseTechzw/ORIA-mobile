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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.components.EmptyState
import com.example.core.components.HideTabBarWhile
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicDeleteActionSheet
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.NeumorphicOverflowMenu
import com.example.core.components.OriaActionSheetOption
import com.example.core.components.RegisterScrollToTop
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.data.local.NoteEntity
import com.example.domain.bible.BibleSearchEngine
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.share.ScriptureShareHelper
import com.example.ui.OriaViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotesNotebookView(
    viewModel: OriaViewModel,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    bottomPadding: PaddingValues,
    showCreateExternal: Boolean = false,
    onDismissCreateExternal: () -> Unit = {}
) {
    val context = LocalContext.current
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    val notes by viewModel.notes.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("ALL") }
    var showCreate by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var pendingDeleteNote by remember { mutableStateOf<NoteEntity?>(null) }

    HideTabBarWhile(showCreate || showCreateExternal || editingNote != null)

    val filtered = remember(notes, query, typeFilter) {
        val q = query.trim().lowercase()
        notes.filter { n ->
            val matchType = typeFilter == "ALL" || n.noteType == typeFilter
            val matchQuery = q.isEmpty() ||
                n.title.lowercase().contains(q) ||
                n.body.lowercase().contains(q) ||
                n.tags.lowercase().contains(q) ||
                (n.bookName?.lowercase()?.contains(q) == true) ||
                n.attachedReferences.lowercase().contains(q)
            matchType && matchQuery
        }
    }

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)
    ) {
        item(key = "notes_search_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeumorphicInput(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Search notes, tags, or references",
                    leadingIcon = Icons.Rounded.Search,
                    onClear = { query = "" },
                    modifier = Modifier.weight(1f),
                    testTag = "notes_search_input"
                )
                NeumorphicIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "New study note",
                    tint = colors.primaryAccent,
                    onClick = { showCreate = true },
                    testTag = "notes_add_btn"
                )
                NeumorphicIconButton(
                    icon = Icons.Outlined.FileUpload,
                    contentDescription = "Export notes as Markdown",
                    onClick = {
                        if (notes.isEmpty()) viewModel.notifyMessage("No notes to export")
                        else ScriptureShareHelper.exportNotesMarkdown(context, notes)
                    }
                )
            }
        }

        item(key = "notes_type_filter") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("ALL" to "All (${notes.size})", "VERSE" to "Verse", "CHAPTER" to "Chapter", "GENERAL" to "General")) { (key, lbl) ->
                    StudyPillChip(
                        label = lbl,
                        selected = typeFilter == key,
                        onClick = { typeFilter = key }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "notes_empty") {
                EmptyState(
                    icon = Icons.Outlined.EditNote,
                    title = "Your study journal awaits",
                    message = "Capture sermon notes, headings, lists, and linked Scripture passages offline.",
                    actionLabel = "New Note",
                    onAction = { showCreate = true },
                    actionTestTag = "empty_new_note_btn"
                )
            }
        } else {
            items(filtered, key = { "nt_${it.id}" }) { note ->
                NeumorphicCard(elevation = OriaElevation.SUBTLE, onClick = { editingNote = note }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val badge = buildList {
                                add(note.noteType.lowercase().replaceFirstChar { it.uppercase() })
                                if (!note.bookName.isNullOrBlank() && note.chapterNumber != null) {
                                    add("${note.bookName} ${note.chapterNumber}${note.verseNumber?.let { ":$it" } ?: ""}")
                                }
                            }.joinToString(" · ")
                            Text(badge, style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NeumorphicIconButton(
                                icon = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete note",
                                onClick = { pendingDeleteNote = note },
                                elevation = OriaElevation.NONE
                            )
                            NeumorphicOverflowMenu(
                                contentDescription = "Note options",
                                items = listOf(
                                    OriaActionSheetOption(
                                        label = "Edit note",
                                        icon = Icons.Outlined.Edit,
                                        onClick = { editingNote = note }
                                    ),
                                    OriaActionSheetOption(
                                        label = "Share note",
                                        icon = Icons.Outlined.Share,
                                        onClick = {
                                            ScriptureShareHelper.sharePlainText(
                                                context = context,
                                                text = "${note.title}\n\n${note.body}"
                                            )
                                        }
                                    ),
                                    OriaActionSheetOption(
                                        label = "Delete note",
                                        icon = Icons.Outlined.DeleteOutline,
                                        isDestructive = true,
                                        onClick = { pendingDeleteNote = note }
                                    )
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    MarkdownPreviewBlock(
                        markdown = note.body,
                        maxLines = 4
                    )

                    val refs = remember(note.attachedReferences) {
                        note.attachedReferences.split("|").map { it.trim() }.filter { it.isNotEmpty() }
                    }
                    if (refs.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            refs.forEach { refStr ->
                                val parsed = BibleSearchEngine.parseReference(refStr)
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clip(RoundedCornerShape(tokens.radius.pill))
                                        .background(colors.primaryAccentSoft)
                                        .clickable(enabled = parsed != null, role = Role.Button) {
                                            parsed?.let { onOpenPassage(it.usfmCode, it.chapterNumber, it.startVerse ?: 1) }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = refStr,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.primaryAccent
                                    )
                                }
                            }
                        }
                    }

                    if (note.tags.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = note.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" · ") { "#$it" },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryAccent
                        )
                    }
                }
            }
        }
    }

    if (showCreate || showCreateExternal) {
        RichNoteEditorModal(
            heading = "New Study Note",
            initialTitle = "",
            initialBody = "",
            initialTags = "",
            initialType = "GENERAL",
            initialRefs = "",
            onDismiss = {
                showCreate = false
                onDismissCreateExternal()
            },
            onSave = { title, body, tags, noteType, refs ->
                viewModel.saveNote(
                    verse = null,
                    title = title,
                    body = body,
                    tags = tags,
                    noteType = noteType,
                    attachedReferences = refs
                )
                showCreate = false
                onDismissCreateExternal()
            }
        )
    }

    editingNote?.let { note ->
        RichNoteEditorModal(
            heading = "Edit Note",
            initialTitle = note.title,
            initialBody = note.body,
            initialTags = note.tags,
            initialType = note.noteType,
            initialRefs = note.attachedReferences,
            onDismiss = { editingNote = null },
            onSave = { title, body, tags, noteType, refs ->
                viewModel.updateNote(note, title, body, tags, noteType, refs)
                editingNote = null
            }
        )
    }

    pendingDeleteNote?.let { note ->
        NeumorphicDeleteActionSheet(
            title = "Delete note?",
            message = "Permanently delete \"${note.title.ifBlank { "Untitled Note" }}\" from your local notebook.",
            confirmLabel = "Delete Note",
            onConfirm = {
                viewModel.deleteNote(note.id)
                pendingDeleteNote = null
            },
            onDismiss = { pendingDeleteNote = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RichNoteEditorModal(
    heading: String,
    initialTitle: String,
    initialBody: String,
    initialTags: String,
    initialType: String,
    initialRefs: String,
    onDismiss: () -> Unit,
    onSave: (title: String, body: String, tags: String, noteType: String, attachedRefs: String) -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    var title by remember { mutableStateOf(initialTitle) }
    var body by remember { mutableStateOf(initialBody) }
    var tags by remember { mutableStateOf(initialTags) }
    var noteType by remember { mutableStateOf(initialType) }
    var previewMode by remember { mutableStateOf(false) }
    var refInput by remember { mutableStateOf("") }
    var refs by remember {
        mutableStateOf(initialRefs.split("|").map { it.trim() }.filter { it.isNotEmpty() })
    }

    fun appendSnippet(snippet: String) {
        body = if (body.isEmpty()) snippet else "$body\n$snippet"
    }

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = heading,
        subtitle = "Rich text notebook · Stored locally"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("VERSE" to "Verse", "CHAPTER" to "Chapter", "GENERAL" to "General")) { (k, lbl) ->
                    StudyPillChip(label = lbl, selected = noteType == k, onClick = { noteType = k })
                }
            }

            NeumorphicInput(value = title, onValueChange = { title = it }, placeholder = "Note title", imeAction = ImeAction.Next)

            // Formatting Toolbar
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                item {
                    FormatToolChip("H1", Icons.Rounded.Title) { appendSnippet("# Heading") }
                }
                item {
                    FormatToolChip("H2", Icons.Rounded.Title) { appendSnippet("## Subheading") }
                }
                item {
                    FormatToolChip("Bold", Icons.Rounded.FormatBold) { body = "$body **bold** " }
                }
                item {
                    FormatToolChip("Italic", Icons.Rounded.FormatItalic) { body = "$body *italic* " }
                }
                item {
                    FormatToolChip("List", Icons.AutoMirrored.Rounded.FormatListBulleted) { appendSnippet("- Item") }
                }
                item {
                    FormatToolChip("1.", Icons.Rounded.FormatListNumbered) { appendSnippet("1. Item") }
                }
                item {
                    FormatToolChip("Quote", Icons.Rounded.FormatQuote) { appendSnippet("> Quote") }
                }
                item {
                    FormatToolChip(
                        if (previewMode) "Edit" else "Preview",
                        Icons.Rounded.Visibility,
                        active = previewMode
                    ) { previewMode = !previewMode }
                }
            }

            if (previewMode) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                        .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                        .padding(12.dp)
                ) {
                    if (body.isBlank()) {
                        Text("Preview appears here...", style = MaterialTheme.typography.bodyMedium, color = colors.textTertiary)
                    } else {
                        MarkdownPreviewBlock(markdown = body, maxLines = 40)
                    }
                }
            } else {
                NeumorphicInput(
                    value = body,
                    onValueChange = { body = it },
                    placeholder = "Use toolbar for # Headings, **bold**, *italic*, - lists, > quotes...",
                    singleLine = false,
                    minHeight = 130.dp,
                    imeAction = ImeAction.Default
                )
            }

            // Attach Scripture References
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                NeumorphicInput(
                    value = refInput,
                    onValueChange = { refInput = it },
                    placeholder = "Attach reference (e.g., John 3:16)",
                    modifier = Modifier.weight(1f),
                    imeAction = ImeAction.Done
                )
                NeumorphicIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Attach Scripture reference",
                    tint = colors.primaryAccent,
                    onClick = {
                        val parsed = BibleSearchEngine.parseReference(refInput)
                        val label = if (parsed != null) {
                            val vs = when {
                                parsed.startVerse != null && parsed.endVerse != null -> ":${parsed.startVerse}-${parsed.endVerse}"
                                parsed.startVerse != null -> ":${parsed.startVerse}"
                                else -> ""
                            }
                            "${parsed.bookName} ${parsed.chapterNumber}$vs"
                        } else refInput.trim()
                        if (label.isNotBlank() && label !in refs) {
                            refs = refs + label
                        }
                        refInput = ""
                    }
                )
            }

            if (refs.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    refs.forEach { r ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(tokens.radius.pill))
                                .background(colors.primaryAccentSoft)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(r, style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove reference",
                                tint = colors.primaryAccent,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { refs = refs - r }
                            )
                        }
                    }
                }
            }

            NeumorphicInput(value = tags, onValueChange = { tags = it }, placeholder = "Tags (comma-separated)")

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeumorphicButton(text = "Cancel", onClick = onDismiss, style = NeumorphicButtonStyle.SECONDARY, modifier = Modifier.weight(1f))
                NeumorphicButton(
                    text = "Save",
                    onClick = { onSave(title, body, tags, noteType, refs.joinToString("|")) },
                    style = NeumorphicButtonStyle.PRIMARY,
                    enabled = title.isNotBlank() || body.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    testTag = "study_note_save_btn"
                )
            }
        }
    }
}

@Composable
private fun FormatToolChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val colors = OriaTheme.colors
    Row(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) colors.primaryAccentSoft else colors.surface)
            .border(1.dp, if (active) colors.primaryAccent else colors.divider, RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = if (active) colors.primaryAccent else colors.textSecondary, modifier = Modifier.size(15.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) colors.primaryAccent else colors.textSecondary)
    }
}

@Composable
fun MarkdownPreviewBlock(markdown: String, maxLines: Int = 6) {
    val colors = OriaTheme.colors
    val lines = remember(markdown, maxLines) { markdown.lines().take(maxLines) }
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            when {
                trimmed.startsWith("## ") -> Text(
                    text = trimmed.removePrefix("## "),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent
                )
                trimmed.startsWith("# ") -> Text(
                    text = trimmed.removePrefix("# "),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                trimmed.startsWith("> ") -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.primaryAccentSoft.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = formatInlineMarkdown(trimmed.removePrefix("> ")),
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = colors.textPrimary
                    )
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> Text(
                    text = buildAnnotatedString {
                        append("• ")
                        append(formatInlineMarkdown(trimmed.drop(2)))
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                else -> Text(
                    text = formatInlineMarkdown(rawLine),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun formatInlineMarkdown(input: String) = buildAnnotatedString {
    var i = 0
    while (i < input.length) {
        when {
            input.startsWith("**", i) -> {
                val end = input.indexOf("**", i + 2)
                if (end > i + 2) {
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(input.substring(i + 2, end))
                    pop()
                    i = end + 2
                } else {
                    append(input[i]); i++
                }
            }
            input[i] == '*' -> {
                val end = input.indexOf('*', i + 1)
                if (end > i + 1) {
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    append(input.substring(i + 1, end))
                    pop()
                    i = end + 1
                } else {
                    append(input[i]); i++
                }
            }
            else -> {
                append(input[i]); i++
            }
        }
    }
}
