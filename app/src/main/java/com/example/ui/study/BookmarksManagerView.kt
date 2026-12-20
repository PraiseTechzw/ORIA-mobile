package com.example.ui.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.core.components.NeumorphicSegmentedTabs
import com.example.core.components.OriaActionSheetOption
import com.example.core.components.RegisterScrollToTop
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaTypographyTokens
import com.example.data.local.BookmarkEntity
import com.example.data.local.BookmarkFolderEntity
import com.example.domain.bible.CanonicalBibleCatalog
import com.example.domain.share.ScriptureShareHelper
import com.example.ui.OriaViewModel

private enum class BookmarkSort(val label: String) {
    NEWEST("Newest"),
    REFERENCE("Reference"),
    LABEL("Label")
}

@Composable
fun BookmarksManagerView(
    viewModel: OriaViewModel,
    onOpenPassage: (usfmCode: String, chapter: Int, verse: Int) -> Unit,
    bottomPadding: PaddingValues
) {
    val context = LocalContext.current
    val tokens = OriaTheme.tokens
    val colors = tokens.colors

    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val folders by viewModel.bookmarkFolders.collectAsStateWithLifecycle()
    val favourites by viewModel.favourites.collectAsStateWithLifecycle()

    var subTab by remember { mutableIntStateOf(0) } // 0 = Bookmarks, 1 = Favourites
    var query by remember { mutableStateOf("") }
    var selectedFolderId by remember { mutableStateOf<Long?>(null) } // null = All
    var typeFilter by remember { mutableStateOf("ALL") }
    var sortMode by remember { mutableStateOf(BookmarkSort.NEWEST) }

    var showCreateFolder by remember { mutableStateOf(false) }
    var editingFolder by remember { mutableStateOf<BookmarkFolderEntity?>(null) }
    var editingBookmark by remember { mutableStateOf<BookmarkEntity?>(null) }
    var pendingDeleteFolder by remember { mutableStateOf<BookmarkFolderEntity?>(null) }
    var pendingDeleteBookmark by remember { mutableStateOf<BookmarkEntity?>(null) }
    var pendingRemoveFavouriteId by remember { mutableStateOf<String?>(null) }

    HideTabBarWhile(showCreateFolder || editingFolder != null || editingBookmark != null)

    val folderNameMap = remember(folders) { folders.associate { it.id to it.name } }

    val filteredBookmarks = remember(bookmarks, query, selectedFolderId, typeFilter, sortMode) {
        val base = bookmarks.filter { bm ->
            val matchFolder = selectedFolderId == null || bm.folderId == selectedFolderId
            val matchType = typeFilter == "ALL" || bm.bookmarkType == typeFilter
            val q = query.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                bm.bookName.lowercase().contains(q) ||
                bm.verseText.lowercase().contains(q) ||
                bm.label.lowercase().contains(q) ||
                bm.description.lowercase().contains(q)
            matchFolder && matchType && matchQuery
        }
        when (sortMode) {
            BookmarkSort.NEWEST -> base.sortedByDescending { it.createdAt }
            BookmarkSort.REFERENCE -> base.sortedWith(compareBy({ it.bookName }, { it.chapterNumber }, { it.verseNumber }))
            BookmarkSort.LABEL -> base.sortedBy { it.label.ifBlank { it.bookName }.lowercase() }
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
        item(key = "bm_subtabs") {
            NeumorphicSegmentedTabs(
                tabs = listOf("Bookmarks (${bookmarks.size})", "Favourites (${favourites.size})"),
                selectedIndex = subTab,
                onSelect = { subTab = it },
                testTagPrefix = "saved_subtab"
            )
        }

        if (subTab == 0) {
            item(key = "bm_search_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeumorphicInput(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = "Search bookmarks & descriptions",
                        leadingIcon = Icons.Rounded.Search,
                        onClear = { query = "" },
                        modifier = Modifier.weight(1f),
                        testTag = "bookmark_search_input"
                    )
                    NeumorphicIconButton(
                        icon = Icons.Outlined.CreateNewFolder,
                        contentDescription = "New bookmark folder",
                        onClick = { showCreateFolder = true },
                        testTag = "new_bookmark_folder_btn"
                    )
                    NeumorphicIconButton(
                        icon = Icons.Outlined.FileUpload,
                        contentDescription = "Export bookmarks as Markdown",
                        onClick = {
                            if (bookmarks.isEmpty()) viewModel.notifyMessage("No bookmarks to export")
                            else ScriptureShareHelper.exportBookmarksMarkdown(context, bookmarks, folderNameMap)
                        }
                    )
                }
            }

            // Folder Chip Bar
            item(key = "bm_folders") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        StudyPillChip(
                            label = "All Folders",
                            selected = selectedFolderId == null,
                            onClick = { selectedFolderId = null }
                        )
                    }
                    items(folders, key = { "fld_${it.id}" }) { folder ->
                        StudyPillChip(
                            label = folder.name,
                            selected = selectedFolderId == folder.id,
                            onClick = {
                                selectedFolderId = if (selectedFolderId == folder.id) null else folder.id
                            }
                        )
                    }
                }
            }

            // Selected Folder management strip
            selectedFolderId?.let { fId ->
                val folder = folders.firstOrNull { it.id == fId }
                if (folder != null) {
                    item(key = "bm_folder_meta") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(folder.name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                if (folder.description.isNotBlank()) {
                                    Text(folder.description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                                }
                            }
                            Row {
                                NeumorphicIconButton(
                                    icon = Icons.Outlined.Edit,
                                    contentDescription = "Edit folder",
                                    onClick = { editingFolder = folder },
                                    elevation = OriaElevation.NONE
                                )
                                NeumorphicIconButton(
                                    icon = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete folder",
                                    onClick = { pendingDeleteFolder = folder },
                                    elevation = OriaElevation.NONE
                                )
                            }
                        }
                    }
                }
            }

            // Sort + Type filter chips
            item(key = "bm_sort_types") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BookmarkSort.entries) { s ->
                        StudyPillChip(
                            label = "Sort: ${s.label}",
                            selected = sortMode == s,
                            onClick = { sortMode = s }
                        )
                    }
                    items(listOf("ALL" to "All Types", "VERSE" to "Verse", "RANGE" to "Range", "CHAPTER" to "Chapter", "PASSAGE" to "Passage")) { (key, lbl) ->
                        StudyPillChip(
                            label = lbl,
                            selected = typeFilter == key,
                            onClick = { typeFilter = key }
                        )
                    }
                }
            }

            if (filteredBookmarks.isEmpty()) {
                item(key = "bm_empty") {
                    EmptyState(
                        icon = Icons.Outlined.BookmarkBorder,
                        title = "No bookmarks match",
                        message = "Tap any verse or chapter in the Bible reader to bookmark it into a custom collection.",
                        actionLabel = "Open Psalms 23",
                        onAction = { onOpenPassage("PSA", 23, 1) }
                    )
                }
            } else {
                items(filteredBookmarks, key = { "bm_${it.id}" }) { bm ->
                    val resolvedUsfm = bm.usfmCode.ifBlank {
                        CanonicalBibleCatalog.byEnglishName[bm.bookName.lowercase()]?.usfmCode ?: "PSA"
                    }
                    val refLabel = when {
                        bm.bookmarkType == "CHAPTER" -> "${bm.bookName} ${bm.chapterNumber} (Chapter)"
                        bm.endVerseNumber != null && bm.endVerseNumber > bm.verseNumber ->
                            "${bm.bookName} ${bm.chapterNumber}:${bm.verseNumber}-${bm.endVerseNumber}"
                        else -> "${bm.bookName} ${bm.chapterNumber}:${bm.verseNumber}"
                    }
                    val folderLabel = bm.folderId?.let { folderNameMap[it] }

                    NeumorphicCard(
                        elevation = OriaElevation.SUBTLE,
                        onClick = { onOpenPassage(resolvedUsfm, bm.chapterNumber, bm.verseNumber) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$refLabel · ${bm.translationCode}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.primaryAccent
                                )
                                if (folderLabel != null || bm.bookmarkType != "VERSE") {
                                    Text(
                                        text = listOfNotNull(folderLabel, bm.bookmarkType.lowercase().replaceFirstChar { it.uppercase() }).joinToString(" · "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.secondaryAccent
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                NeumorphicIconButton(
                                    icon = Icons.Outlined.Edit,
                                    contentDescription = "Edit bookmark",
                                    onClick = { editingBookmark = bm },
                                    elevation = OriaElevation.NONE
                                )
                                NeumorphicIconButton(
                                    icon = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove bookmark",
                                    onClick = { pendingDeleteBookmark = bm },
                                    elevation = OriaElevation.NONE
                                )
                                NeumorphicOverflowMenu(
                                    contentDescription = "Bookmark options",
                                    items = listOf(
                                        OriaActionSheetOption(
                                            label = "Edit bookmark",
                                            icon = Icons.Outlined.Edit,
                                            onClick = { editingBookmark = bm }
                                        ),
                                        OriaActionSheetOption(
                                            label = "Share verse",
                                            icon = Icons.Outlined.Share,
                                            onClick = {
                                                ScriptureShareHelper.sharePlainText(
                                                    context = context,
                                                    text = "\"${bm.verseText}\" — $refLabel (${bm.translationCode})"
                                                )
                                            }
                                        ),
                                        OriaActionSheetOption(
                                            label = "Delete bookmark",
                                            icon = Icons.Outlined.DeleteOutline,
                                            isDestructive = true,
                                            onClick = { pendingDeleteBookmark = bm }
                                        )
                                    )
                                )
                            }
                        }
                        if (bm.label.isNotBlank()) {
                            Text(
                                text = bm.label,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary
                            )
                        }
                        Text(
                            text = bm.verseText,
                            style = OriaTypographyTokens.scriptureBody.copy(fontSize = 15.sp, lineHeight = 22.sp),
                            color = colors.textPrimary,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (bm.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = bm.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        } else {
            if (favourites.isEmpty()) {
                item(key = "fav_empty") {
                    EmptyState(
                        icon = Icons.Outlined.FavoriteBorder,
                        title = "No favourite verses yet",
                        message = "Tap any verse and select Favourite to treasure it here offline.",
                        actionLabel = "Open Psalms 23",
                        onAction = { onOpenPassage("PSA", 23, 1) }
                    )
                }
            } else {
                items(favourites, key = { "fav_${it.id}" }) { fav ->
                    NeumorphicCard(
                        elevation = OriaElevation.SUBTLE,
                        onClick = { onOpenPassage(fav.usfmCode, fav.chapterNumber, fav.verseNumber) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${fav.bookName} ${fav.chapterNumber}:${fav.verseNumber} · ${fav.translationCode}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent
                            )
                            NeumorphicIconButton(
                                icon = Icons.Outlined.DeleteOutline,
                                contentDescription = "Remove favourite",
                                onClick = { pendingRemoveFavouriteId = fav.verseId },
                                elevation = OriaElevation.NONE
                            )
                        }
                        Text(
                            text = fav.verseText,
                            style = OriaTypographyTokens.scriptureBody.copy(fontSize = 15.5.sp, lineHeight = 23.sp),
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }

    if (showCreateFolder) {
        FolderEditorModal(
            title = "New Bookmark Folder",
            initialName = "",
            initialDescription = "",
            onDismiss = { showCreateFolder = false },
            onSave = { name, desc ->
                viewModel.createBookmarkFolder(name, desc)
                showCreateFolder = false
            }
        )
    }

    editingFolder?.let { folder ->
        FolderEditorModal(
            title = "Edit Folder",
            initialName = folder.name,
            initialDescription = folder.description,
            onDismiss = { editingFolder = null },
            onSave = { name, desc ->
                viewModel.updateBookmarkFolder(folder, name, desc)
                editingFolder = null
            }
        )
    }

    editingBookmark?.let { bm ->
        BookmarkEditModal(
            bookmark = bm,
            folders = folders,
            onDismiss = { editingBookmark = null },
            onSave = { label, desc, fId ->
                viewModel.updateBookmark(bm, label, desc, fId)
                editingBookmark = null
            }
        )
    }
    pendingDeleteFolder?.let { folder ->
        NeumorphicDeleteActionSheet(
            title = "Delete \"${folder.name}\"?",
            message = "Bookmarks inside this folder will stay saved under All Folders.",
            confirmLabel = "Delete Folder",
            onConfirm = {
                viewModel.deleteBookmarkFolder(folder.id)
                if (selectedFolderId == folder.id) selectedFolderId = null
                pendingDeleteFolder = null
            },
            onDismiss = { pendingDeleteFolder = null }
        )
    }

    pendingDeleteBookmark?.let { bm ->
        val label = "${bm.bookName} ${bm.chapterNumber}:${bm.verseNumber}"
        NeumorphicDeleteActionSheet(
            title = "Delete bookmark?",
            message = "Remove $label from your saved bookmarks.",
            confirmLabel = "Delete Bookmark",
            onConfirm = {
                viewModel.removeBookmarkById(bm.id)
                pendingDeleteBookmark = null
            },
            onDismiss = { pendingDeleteBookmark = null }
        )
    }

    pendingRemoveFavouriteId?.let { favVerseId ->
        NeumorphicDeleteActionSheet(
            title = "Remove favourite?",
            message = "This verse will be removed from your Favourites list.",
            confirmLabel = "Remove",
            onConfirm = {
                viewModel.removeFavourite(favVerseId)
                pendingRemoveFavouriteId = null
            },
            onDismiss = { pendingRemoveFavouriteId = null }
        )
    }
}

@Composable
private fun FolderEditorModal(
    title: String,
    initialName: String,
    initialDescription: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var desc by remember { mutableStateOf(initialDescription) }

    NeumorphicBottomSheet(onDismissRequest = onDismiss, title = title, subtitle = "Organize saved verses and passages") {
        NeumorphicInput(value = name, onValueChange = { name = it }, placeholder = "Folder name (e.g., Sermons, Promises)", imeAction = ImeAction.Next)
        Spacer(modifier = Modifier.height(10.dp))
        NeumorphicInput(value = desc, onValueChange = { desc = it }, placeholder = "Description (optional)", singleLine = false, minHeight = 80.dp)
        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeumorphicButton(text = "Cancel", onClick = onDismiss, style = NeumorphicButtonStyle.SECONDARY, modifier = Modifier.weight(1f))
            NeumorphicButton(
                text = "Save",
                onClick = { onSave(name, desc) },
                style = NeumorphicButtonStyle.PRIMARY,
                enabled = name.isNotBlank(),
                modifier = Modifier.weight(1f),
                testTag = "folder_save_btn"
            )
        }
    }
}

@Composable
private fun BookmarkEditModal(
    bookmark: BookmarkEntity,
    folders: List<BookmarkFolderEntity>,
    onDismiss: () -> Unit,
    onSave: (label: String, description: String, folderId: Long?) -> Unit
) {
    var label by remember { mutableStateOf(bookmark.label) }
    var desc by remember { mutableStateOf(bookmark.description) }
    var selectedFolder by remember { mutableStateOf(bookmark.folderId) }

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = "Edit Bookmark",
        subtitle = "${bookmark.bookName} ${bookmark.chapterNumber}:${bookmark.verseNumber}"
    ) {
        NeumorphicInput(value = label, onValueChange = { label = it }, placeholder = "Custom label (optional)")
        Spacer(modifier = Modifier.height(10.dp))
        NeumorphicInput(value = desc, onValueChange = { desc = it }, placeholder = "Description or reflection", singleLine = false, minHeight = 96.dp)
        Spacer(modifier = Modifier.height(12.dp))
        Text("ASSIGN FOLDER", style = MaterialTheme.typography.labelSmall, color = OriaTheme.colors.textTertiary)
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                StudyPillChip(label = "None", selected = selectedFolder == null, onClick = { selectedFolder = null })
            }
            items(folders, key = { it.id }) { f ->
                StudyPillChip(label = f.name, selected = selectedFolder == f.id, onClick = { selectedFolder = f.id })
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeumorphicButton(text = "Cancel", onClick = onDismiss, style = NeumorphicButtonStyle.SECONDARY, modifier = Modifier.weight(1f))
            NeumorphicButton(
                text = "Save",
                onClick = { onSave(label, desc, selectedFolder) },
                style = NeumorphicButtonStyle.PRIMARY,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
