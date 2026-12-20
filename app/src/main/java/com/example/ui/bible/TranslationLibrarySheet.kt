package com.example.ui.bible

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.LibraryAddCheck
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.components.EmptyState
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicInput
import com.example.core.components.NeumorphicModal
import com.example.core.components.NeumorphicSegmentedTabs
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.core.designsystem.neumorphicRaised
import com.example.data.local.TranslationEntity
import com.example.domain.bible.ImportProgress
import com.example.domain.bible.IntegrityReport
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslationLibrarySheet(
    translations: List<TranslationEntity>,
    activeCode: String,
    importProgress: ImportProgress?,
    importError: String?,
    integrityReports: Map<String, IntegrityReport>,
    onDismiss: () -> Unit,
    onSelectTranslation: (String) -> Unit,
    onInstallOffline: (String) -> Unit,
    onDownloadOnline: (String) -> Unit,
    onInstallAllOffline: () -> Unit,
    onVerify: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onDismissError: () -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var licenseTarget by remember { mutableStateOf<TranslationEntity?>(null) }
    var confirmUninstallTarget by remember { mutableStateOf<TranslationEntity?>(null) }
    var showKeepOneNotice by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableIntStateOf(0) }

    val installedCount = remember(translations) { translations.count { it.isInstalled } }
    val availableCount = remember(translations) { translations.count { !it.isInstalled } }
    val totalVersesInstalled = remember(translations) {
        translations.filter { it.isInstalled }.sumOf { it.verseCount }
    }
    val installedMb = remember(translations) {
        translations.filter { it.isInstalled }.sumOf { it.downloadSizeBytes } / (1024f * 1024f)
    }
    val hasPending = availableCount > 0
    val numberFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }

    var searchQuery by remember { mutableStateOf("") }
    val filteredTranslations = remember(translations, selectedFilter, activeCode, searchQuery) {
        val byTab = when (selectedFilter) {
            1 -> translations.filter { it.isInstalled }
            2 -> translations.filter { !it.isInstalled }
            else -> translations
        }
        val q = searchQuery.trim().lowercase()
        val base = if (q.isEmpty()) byTab else byTab.filter {
            it.code.lowercase().contains(q) ||
                it.shortName.lowercase().contains(q) ||
                it.name.lowercase().contains(q) ||
                it.language.lowercase().contains(q)
        }
        base.sortedWith(
            compareByDescending<TranslationEntity> { it.code == activeCode && it.isInstalled }
                .thenByDescending { it.isInstalled }
                .thenByDescending { it.isDefault }
                .thenBy { it.code }
        )
    }

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = "Translation Library",
        subtitle = "Verified 66-book Protestant Bibles · 100% offline-ready"
    ) {
        // Compact Library Metrics Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 2.5.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LibraryStatItem(
                value = "$installedCount / ${translations.size}",
                label = "Installed"
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(colors.divider)
            )
            LibraryStatItem(
                value = if (totalVersesInstalled > 0) numberFmt.format(totalVersesInstalled) else "—",
                label = "Verses Ready"
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(colors.divider)
            )
            LibraryStatItem(
                value = String.format(Locale.US, "%.1f MB", installedMb),
                label = "Archives"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Filter Tabs
        NeumorphicSegmentedTabs(
            tabs = listOf("All (${translations.size})", "Installed ($installedCount)", "Available ($availableCount)"),
            selectedIndex = selectedFilter,
            onSelect = { selectedFilter = it },
            testTagPrefix = "translation_filter_tab"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Live Import Progress Banner
        AnimatedVisibility(visible = importProgress != null) {
            importProgress?.let { prog ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.5.dp)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${prog.translationCode} · ${prog.stage}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.primaryAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${prog.booksCompleted}/${prog.totalBooks}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.textSecondary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { prog.fraction },
                        color = colors.primaryAccent,
                        trackColor = colors.divider,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }

        // Import Error Banner
        AnimatedVisibility(visible = importError != null) {
            importError?.let { err ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(tokens.radius.md))
                        .background(colors.errorSoft)
                        .border(1.dp, colors.error.copy(alpha = 0.4f), RoundedCornerShape(tokens.radius.md))
                        .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = colors.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(tokens.radius.sm))
                            .clickable(role = Role.Button, onClick = onDismissError)
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Dismiss",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.error
                        )
                    }
                }
            }
        }

        NeumorphicInput(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "Search translations by name, code, or language...",
            leadingIcon = Icons.Rounded.Search,
            onClear = { searchQuery = "" },
            singleLine = true,
            testTag = "translation_library_search_input"
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Bulk Install Button
        if (hasPending && importProgress == null && selectedFilter != 1) {
            NeumorphicButton(
                text = "Install All Remaining Offline ($availableCount)",
                onClick = onInstallAllOffline,
                leadingIcon = Icons.Rounded.DownloadDone,
                style = NeumorphicButtonStyle.PRIMARY,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                testTag = "install_all_translations_btn"
            )
        }

        if (filteredTranslations.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.LibraryAddCheck,
                title = if (selectedFilter == 2) "All Bibles installed" else "No translations found",
                message = if (selectedFilter == 2) {
                    "Every verified translation in the catalog is already available offline on this device."
                } else {
                    "Switch tabs to view all available offline Scripture editions."
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(filteredTranslations, key = { it.code }) { tr ->
                    val isActive = tr.code == activeCode && tr.isInstalled
                    val report = integrityReports[tr.code]
                    val busy = importProgress != null
                    val isCcBySa = tr.licenseName.contains("CC BY-SA", ignoreCase = true)
                    val sizeMb = String.format(Locale.US, "%.2f MB", tr.downloadSizeBytes / (1024f * 1024f))

                    NeumorphicCard(
                        elevation = if (isActive) OriaElevation.SOFT else OriaElevation.SUBTLE,
                        accentRim = isActive,
                        contentPadding = PaddingValues(14.dp),
                        onClick = if (tr.isInstalled) {
                            {
                                onSelectTranslation(tr.code)
                                onDismiss()
                            }
                        } else null,
                        testTag = "translation_card_${tr.code}"
                    ) {
                        // Top Row: Code Badge + Title + License Action
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 52.dp, height = 52.dp)
                                    .then(
                                        if (isActive) {
                                            Modifier.background(
                                                colors.primaryAccent,
                                                RoundedCornerShape(tokens.radius.md)
                                            )
                                        } else {
                                            Modifier.neumorphicRaised(
                                                cornerRadius = tokens.radius.md,
                                                elevation = OriaElevation.SUBTLE,
                                                colors = colors,
                                                customSurface = colors.surfaceElevated
                                            )
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tr.code,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = if (isActive) colors.onPrimaryAccent else colors.primaryAccent
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    MetaPill(
                                        text = tr.language,
                                        bg = colors.primaryAccentSoft,
                                        fg = colors.primaryAccent
                                    )
                                    MetaPill(
                                        text = tr.licenseName,
                                        bg = if (isCcBySa) colors.warning.copy(alpha = 0.16f) else colors.surfaceInset,
                                        fg = if (isCcBySa) colors.secondaryAccent else colors.textSecondary
                                    )
                                    MetaPill(
                                        text = sizeMb,
                                        bg = colors.surfaceInset,
                                        fg = colors.textTertiary
                                    )
                                }
                            }

                            NeumorphicIconButton(
                                icon = Icons.Outlined.Gavel,
                                contentDescription = "View ${tr.code} license and attribution",
                                onClick = { licenseTarget = tr },
                                elevation = OriaElevation.NONE,
                                tint = colors.secondaryAccent,
                                testTag = "translation_license_${tr.code}"
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tr.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${tr.publisher} · ${tr.versionLabel} · ${tr.sourceFormat}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textTertiary
                        )

                        val reportedBooks = report?.bookCount ?: tr.bookCount
                        val isCorrupted = tr.isInstalled && (reportedBooks < 66 || tr.bookCount < 66)

                        // Status Row
                        if (tr.isInstalled) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        isCorrupted -> Icons.Rounded.WarningAmber
                                        isActive -> Icons.Rounded.Verified
                                        else -> Icons.Rounded.OfflinePin
                                    },
                                    contentDescription = when {
                                        isCorrupted -> "Incomplete offline install"
                                        isActive -> "Active translation"
                                        else -> "Installed offline"
                                    },
                                    tint = when {
                                        isCorrupted -> colors.warning
                                        isActive -> colors.primaryAccent
                                        else -> colors.success
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when {
                                        isCorrupted -> "Needs repair · $reportedBooks/66 books stored locally"
                                        isActive -> "Reading now · ${tr.bookCount} books · ${numberFmt.format(tr.verseCount)} verses"
                                        else -> "Offline ready · ${tr.bookCount} books · ${numberFmt.format(tr.verseCount)} verses"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = when {
                                        isCorrupted -> colors.warning
                                        isActive -> colors.primaryAccent
                                        else -> colors.success
                                    }
                                )
                            }
                        }

                        // Verification Report Strip
                        if (report != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(tokens.radius.sm))
                                    .background(
                                        if (report.isValidCompleteCanon) colors.success.copy(alpha = 0.14f)
                                        else colors.warning.copy(alpha = 0.18f)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = report.summaryLine(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Action Controls
                        if (tr.isInstalled && !isCorrupted) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NeumorphicButton(
                                    text = if (isActive) "Currently Reading" else "Switch to ${tr.shortName}",
                                    onClick = {
                                        onSelectTranslation(tr.code)
                                        onDismiss()
                                    },
                                    style = if (isActive) NeumorphicButtonStyle.PRIMARY else NeumorphicButtonStyle.SECONDARY,
                                    enabled = !busy,
                                    modifier = Modifier.weight(1f),
                                    testTag = "translation_use_${tr.code}"
                                )
                                NeumorphicIconButton(
                                    icon = Icons.Outlined.VerifiedUser,
                                    contentDescription = "Verify integrity of ${tr.code}",
                                    onClick = { onVerify(tr.code) },
                                    tint = colors.success,
                                    testTag = "translation_verify_${tr.code}"
                                )
                                NeumorphicIconButton(
                                    icon = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove ${tr.code}",
                                    onClick = {
                                        if (installedCount <= 1) {
                                            showKeepOneNotice = true
                                        } else {
                                            confirmUninstallTarget = tr
                                        }
                                    },
                                    tint = if (installedCount > 1) colors.error else colors.textTertiary,
                                    testTag = "translation_uninstall_${tr.code}"
                                )
                            }
                        } else if (isCorrupted) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NeumorphicButton(
                                    text = "Repair Offline (66 Books)",
                                    onClick = { onInstallOffline(tr.code) },
                                    leadingIcon = Icons.Rounded.Build,
                                    style = NeumorphicButtonStyle.PRIMARY,
                                    enabled = !busy,
                                    modifier = Modifier.weight(1f),
                                    testTag = "translation_repair_${tr.code}"
                                )
                                NeumorphicIconButton(
                                    icon = Icons.Outlined.VerifiedUser,
                                    contentDescription = "Re-check ${tr.code} integrity",
                                    onClick = { onVerify(tr.code) },
                                    tint = colors.warning,
                                    testTag = "translation_verify_${tr.code}"
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NeumorphicButton(
                                    text = "Install Offline",
                                    onClick = { onInstallOffline(tr.code) },
                                    leadingIcon = Icons.Rounded.OfflinePin,
                                    style = NeumorphicButtonStyle.PRIMARY,
                                    enabled = !busy,
                                    modifier = Modifier.weight(1f),
                                    testTag = "translation_install_offline_${tr.code}"
                                )
                                NeumorphicIconButton(
                                    icon = Icons.Outlined.CloudDownload,
                                    contentDescription = "Download ${tr.code} update from eBible.org",
                                    onClick = { if (!busy) onDownloadOnline(tr.code) },
                                    tint = colors.secondaryAccent,
                                    testTag = "translation_download_${tr.code}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // License & Attribution Modal (scrollable for full CC BY-SA 4.0 notices)
    licenseTarget?.let { tr ->
        NeumorphicModal(
            onDismissRequest = { licenseTarget = null },
            title = "${tr.shortName} · License & Attribution",
            subtitle = "${tr.licenseName} · ${tr.publisher}",
            testTag = "translation_license_modal"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr.attributionText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "SOURCE ARCHIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent
                        )
                        Text(
                            text = tr.sourceUrl,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "LICENSE REFERENCE",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent
                        )
                        Text(
                            text = tr.licenseUrl,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
                if (tr.licenseName.contains("CC BY-SA", ignoreCase = true)) {
                    Text(
                        text = "ShareAlike Notice: Any adaptations, remixes, or derivative editions of this Scripture text must carry attribution to ${tr.publisher} and be redistributed under CC BY-SA 4.0.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = colors.secondaryAccent
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            NeumorphicButton(
                text = "Close",
                onClick = { licenseTarget = null },
                style = NeumorphicButtonStyle.PRIMARY,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // Honest guard when user attempts to uninstall the sole remaining Bible
    if (showKeepOneNotice) {
        NeumorphicModal(
            onDismissRequest = { showKeepOneNotice = false },
            title = "Keep one offline Bible",
            subtitle = "ORIA always keeps at least one installed translation on this device so Scripture reading, search, and bookmarks work without internet."
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                    .padding(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Install another translation first if you want to remove this one.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            NeumorphicButton(
                text = "Got it",
                onClick = { showKeepOneNotice = false },
                style = NeumorphicButtonStyle.PRIMARY,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    confirmUninstallTarget?.let { tr ->
        NeumorphicModal(
            onDismissRequest = { confirmUninstallTarget = null },
            title = "Remove ${tr.shortName}?",
            subtitle = "Frees local SQLite storage and rebuilds the search index. Your bookmarks, notes, highlights, and favourites stay safe; you can reinstall ${tr.code} anytime."
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeumorphicButton(
                    text = "Cancel",
                    onClick = { confirmUninstallTarget = null },
                    style = NeumorphicButtonStyle.SECONDARY,
                    modifier = Modifier.weight(1f)
                )
                NeumorphicButton(
                    text = "Remove",
                    onClick = {
                        onUninstall(tr.code)
                        confirmUninstallTarget = null
                    },
                    style = NeumorphicButtonStyle.PRIMARY,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LibraryStatItem(
    value: String,
    label: String
) {
    val colors = OriaTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textTertiary
        )
    }
}

@Composable
private fun MetaPill(
    text: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
