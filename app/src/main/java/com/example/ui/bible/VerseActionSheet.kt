package com.example.ui.bible

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Stop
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.NeumorphicModal
import com.example.core.designsystem.HighlightSwatch
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicRaised
import com.example.data.local.BookmarkFolderEntity
import com.example.data.local.VerseEntity
import com.example.ui.study.StudyPillChip

private val customPaletteOptions: List<Long> = listOf(
    0xFFF4C563L, // Warm Honey
    0xFFE58C7FL, // Soft Terracotta
    0xFF7FA98FL, // Sage Leaf
    0xFF7CA4C7L, // Sky Indigo
    0xFFB394C4L, // Dusty Lavender
    0xFFD9A0B4L, // Rose Quartz
    0xFF9FB892L, // Moss Tint
    0xFFE3B287L  // Apricot Ink
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VerseActionSheet(
    verse: VerseEntity,
    isBookmarked: Boolean,
    isFavourite: Boolean,
    isSpeaking: Boolean,
    activeHighlightKey: String?,
    activeCustomColorHex: Long? = null,
    savedCustomColors: List<Long> = emptyList(),
    onDismiss: () -> Unit,
    onHighlight: (String?, Long?) -> Unit,
    onAddCustomColor: (Long) -> Unit = {},
    onToggleBookmark: () -> Unit,
    onBookmarkWithFolder: () -> Unit = {},
    onToggleFavourite: () -> Unit,
    onAddNote: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onShareCard: () -> Unit = {},
    onCompare: () -> Unit,
    onReadAloud: () -> Unit,
    onAskAi: () -> Unit,
    onCrossReferences: () -> Unit,
    onSelectMultiple: () -> Unit,
    onMemorize: () -> Unit = {}
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var showCustomColorPicker by remember { mutableStateOf(false) }

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = "${verse.bookName} ${verse.chapterNumber}:${verse.verseNumber}",
        subtitle = if (verse.isOmittedInEdition || verse.text.isBlank()) {
            "[Omitted in main text of this edition]"
        } else {
            verse.text
        }
    ) {
        Text(
            text = "HIGHLIGHT INK",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textTertiary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HighlightSwatch.entries.forEach { swatch ->
                val swatchColor = colors.highlightColorFor(swatch.key) ?: colors.primaryAccentSoft
                val isSelected = activeCustomColorHex == null && activeHighlightKey == swatch.key
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) colors.primaryAccent else colors.divider,
                            shape = CircleShape
                        )
                        .clickable(role = Role.Button) {
                            onHighlight(if (isSelected) null else swatch.key, null)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Text("✓", color = colors.textPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            NeumorphicIconButton(
                icon = Icons.Outlined.Palette,
                contentDescription = "Choose custom highlight color",
                active = showCustomColorPicker,
                onClick = { showCustomColorPicker = !showCustomColorPicker }
            )
            NeumorphicIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Clear highlight",
                onClick = { onHighlight(null, null) }
            )
        }

        if (showCustomColorPicker || savedCustomColors.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            val palette = (savedCustomColors + customPaletteOptions).distinct()
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(palette) { argb ->
                    val selected = activeCustomColorHex == argb
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(argb.toInt()).copy(alpha = 0.72f))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) colors.primaryAccent else colors.divider,
                                shape = CircleShape
                            )
                            .clickable(role = Role.Button) {
                                if (selected) {
                                    onHighlight(null, null)
                                } else {
                                    onAddCustomColor(argb)
                                    onHighlight("custom_${argb.toString(16)}", argb)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) Text("✓", color = colors.textPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Full action grid
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionChip(
                label = if (isBookmarked) "Bookmarked" else "Bookmark",
                icon = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                active = isBookmarked,
                testTag = "verse_bookmark_btn",
                onClick = onToggleBookmark
            )
            ActionChip(
                label = "Save to Folder",
                icon = Icons.Outlined.BookmarkAdd,
                testTag = "verse_bookmark_folder_btn",
                onClick = onBookmarkWithFolder
            )
            ActionChip(
                label = if (isFavourite) "Favourited" else "Favourite",
                icon = if (isFavourite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                active = isFavourite,
                testTag = "verse_favourite_btn",
                onClick = onToggleFavourite
            )
            ActionChip(
                label = "Add Note",
                icon = Icons.Rounded.EditNote,
                testTag = "verse_note_btn",
                onClick = onAddNote
            )
            ActionChip(
                label = "Copy",
                icon = Icons.Outlined.ContentCopy,
                testTag = "verse_copy_btn",
                onClick = onCopy
            )
            ActionChip(
                label = "Share Text",
                icon = Icons.Outlined.Share,
                testTag = "verse_share_btn",
                onClick = onShare
            )
            ActionChip(
                label = "Share Card",
                icon = Icons.Outlined.Image,
                testTag = "verse_share_card_btn",
                onClick = onShareCard
            )
            ActionChip(
                label = "Compare",
                icon = Icons.AutoMirrored.Rounded.CompareArrows,
                testTag = "verse_compare_btn",
                onClick = onCompare
            )
            ActionChip(
                label = if (isSpeaking) "Stop Audio" else "Read Aloud",
                icon = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                active = isSpeaking,
                testTag = "verse_audio_btn",
                onClick = onReadAloud
            )
            ActionChip(
                label = "Cross-Refs",
                icon = Icons.Rounded.Link,
                testTag = "verse_xrefs_btn",
                onClick = onCrossReferences
            )
            ActionChip(
                label = "Memorize",
                icon = Icons.Rounded.School,
                testTag = "verse_memorize_btn",
                onClick = onMemorize
            )
            ActionChip(
                label = "Select Multi",
                icon = Icons.Rounded.Checklist,
                testTag = "verse_multiselect_btn",
                onClick = onSelectMultiple
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        NeumorphicButton(
            text = "Ask AI Companion",
            onClick = onAskAi,
            leadingIcon = Icons.Rounded.AutoAwesome,
            style = NeumorphicButtonStyle.PRIMARY,
            modifier = Modifier.fillMaxWidth(),
            testTag = "verse_ask_ai_btn"
        )
    }
}

@Composable
fun BookmarkFolderSaveModal(
    title: String,
    subtitle: String,
    defaultType: String,
    folders: List<BookmarkFolderEntity>,
    onDismiss: () -> Unit,
    onCreateFolder: (String) -> Unit,
    onSave: (bookmarkType: String, label: String, description: String, folderId: Long?) -> Unit
) {
    val colors = OriaTheme.colors
    var bookmarkType by remember { mutableStateOf(defaultType) }
    var label by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf<Long?>(null) }
    var newFolderName by remember { mutableStateOf("") }

    NeumorphicModal(onDismissRequest = onDismiss, title = title, subtitle = subtitle) {
        Text("BOOKMARK TYPE", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("VERSE" to "Verse", "RANGE" to "Range", "CHAPTER" to "Chapter", "PASSAGE" to "Passage")) { (k, lbl) ->
                StudyPillChip(label = lbl, selected = bookmarkType == k, onClick = { bookmarkType = k })
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        NeumorphicInput(value = label, onValueChange = { label = it }, placeholder = "Custom label (optional)")
        Spacer(modifier = Modifier.height(8.dp))
        NeumorphicInput(value = desc, onValueChange = { desc = it }, placeholder = "Description or study note", singleLine = false, minHeight = 80.dp)
        Spacer(modifier = Modifier.height(10.dp))
        Text("COLLECTION / FOLDER", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                StudyPillChip(label = "None", selected = selectedFolder == null, onClick = { selectedFolder = null })
            }
            items(folders, key = { it.id }) { f ->
                StudyPillChip(label = f.name, selected = selectedFolder == f.id, onClick = { selectedFolder = f.id })
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            NeumorphicInput(value = newFolderName, onValueChange = { newFolderName = it }, placeholder = "Quick new folder...", modifier = Modifier.weight(1f))
            NeumorphicButton(
                text = "Add",
                onClick = {
                    if (newFolderName.isNotBlank()) {
                        onCreateFolder(newFolderName.trim())
                        newFolderName = ""
                    }
                },
                style = NeumorphicButtonStyle.SECONDARY
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeumorphicButton(text = "Cancel", onClick = onDismiss, style = NeumorphicButtonStyle.SECONDARY, modifier = Modifier.weight(1f))
            NeumorphicButton(
                text = "Save",
                onClick = { onSave(bookmarkType, label, desc, selectedFolder) },
                style = NeumorphicButtonStyle.PRIMARY,
                modifier = Modifier.weight(1f),
                testTag = "save_folder_bookmark_btn"
            )
        }
    }
}

@Composable
private fun ActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    active: Boolean = false,
    testTag: String? = null
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    Row(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .neumorphicRaised(
                cornerRadius = tokens.radius.pill,
                elevation = OriaElevation.SUBTLE,
                colors = colors,
                accentRim = active
            )
            .clip(RoundedCornerShape(tokens.radius.pill))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) colors.primaryAccent else colors.textSecondary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (active) colors.primaryAccent else colors.textPrimary
        )
    }
}

@Composable
fun VerseNoteModal(
    heading: String,
    subtitle: String,
    initialTitle: String,
    onDismiss: () -> Unit,
    onSave: (title: String, body: String, tags: String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var body by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }

    NeumorphicModal(
        onDismissRequest = onDismiss,
        title = heading,
        subtitle = subtitle,
        testTag = "verse_note_modal"
    ) {
        NeumorphicInput(
            value = title,
            onValueChange = { title = it },
            placeholder = "Note title",
            imeAction = ImeAction.Next
        )
        Spacer(modifier = Modifier.height(10.dp))
        NeumorphicInput(
            value = body,
            onValueChange = { body = it },
            placeholder = "Observations, cross-references, prayers...",
            singleLine = false,
            minHeight = 120.dp,
            imeAction = ImeAction.Default
        )
        Spacer(modifier = Modifier.height(10.dp))
        NeumorphicInput(
            value = tags,
            onValueChange = { tags = it },
            placeholder = "Tags (optional, e.g., grace, peace)",
            imeAction = ImeAction.Done
        )
        Spacer(modifier = Modifier.height(16.dp))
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
                text = "Save",
                onClick = { onSave(title, body, tags) },
                style = NeumorphicButtonStyle.PRIMARY,
                enabled = body.isNotBlank() || title.isNotBlank(),
                modifier = Modifier.weight(1f),
                testTag = "save_verse_note_btn"
            )
        }
    }
}
