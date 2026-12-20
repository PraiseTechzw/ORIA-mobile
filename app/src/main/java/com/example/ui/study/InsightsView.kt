package com.example.ui.study

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.components.NeumorphicCard
import com.example.core.components.NeumorphicProgressRing
import com.example.core.components.NeumorphicSegmentedTabs
import com.example.core.components.RegisterScrollToTop
import com.example.core.designsystem.OriaElevation
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.domain.insights.DayActivityPoint
import com.example.ui.OriaViewModel

@Composable
fun InsightsView(
    viewModel: OriaViewModel,
    bottomPadding: PaddingValues
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val plans by viewModel.plansWithProgress.collectAsStateWithLifecycle()
    val activePlan = remember(plans) { plans.firstOrNull { it.plan.isActive } ?: plans.firstOrNull() }

    var chartMode by remember { mutableIntStateOf(0) } // 0 = Weekly (7d), 1 = Monthly (30d)

    val listState = rememberLazyListState()
    RegisterScrollToTop(listState)

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(tokens.spacing.sm)
    ) {
        // KPI Grid Row 1
        item(key = "kpi_row_1") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(tokens.spacing.sm)
            ) {
                InsightMetricCard(
                    label = "Current Streak",
                    value = "${insights.currentStreakDays}d",
                    sub = "Best: ${insights.longestStreakDays} days",
                    modifier = Modifier.weight(1f)
                )
                InsightMetricCard(
                    label = "Chapters Read",
                    value = "${insights.uniqueChaptersRead}",
                    sub = "of 1,189 canonical",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "insights_habit_note") {
            Text(
                text = "Streaks and activity counts are simple habit aids — never a measure of your faith, devotion, or spiritual maturity.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // KPI Grid Row 2
        item(key = "kpi_row_2") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(tokens.spacing.sm)
            ) {
                InsightMetricCard(
                    label = "Books Completed",
                    value = "${insights.booksCompleted}",
                    sub = "of 66 books",
                    modifier = Modifier.weight(1f)
                )
                InsightMetricCard(
                    label = "Reading Time",
                    value = "${insights.totalReadingMinutes}m",
                    sub = "${insights.totalHighlights} highlights",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Active Plan Progress Ring
        activePlan?.let { pwp ->
            item(key = "active_plan_ring") {
                NeumorphicCard(elevation = OriaElevation.SOFT, accentRim = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NeumorphicProgressRing(
                            progress = pwp.progressFraction,
                            centerLabel = "${(pwp.progressFraction * 100).toInt()}%",
                            centerSublabel = "${pwp.completedCount}/${pwp.plan.totalDays}",
                            size = 86.dp,
                            strokeWidth = 8.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ACTIVE PLAN PROGRESS", style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                            Text(pwp.plan.title, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                            Text(pwp.plan.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        }
                    }
                }
            }
        }

        // Weekly / Monthly Activity Bar Chart
        item(key = "activity_chart") {
            NeumorphicCard(elevation = OriaElevation.SOFT) {
                Text("READING ACTIVITY", style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                Spacer(modifier = Modifier.height(6.dp))
                NeumorphicSegmentedTabs(
                    tabs = listOf("Last 7 Days", "Last 30 Days"),
                    selectedIndex = chartMode,
                    onSelect = { chartMode = it },
                    testTagPrefix = "insights_chart_tab"
                )
                Spacer(modifier = Modifier.height(14.dp))
                val points = if (chartMode == 0) insights.weeklyActivity else insights.monthlyActivity
                ActivityBarChart(
                    points = points,
                    showEveryLabel = chartMode == 0
                )
            }
        }

        // Most-Read Books
        item(key = "most_read") {
            NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                Text("MOST-READ BOOKS", style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                Spacer(modifier = Modifier.height(8.dp))
                if (insights.mostReadBooks.isEmpty()) {
                    Text(
                        text = "Chapters you read will populate this breakdown automatically from your local history.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        insights.mostReadBooks.forEach { stat ->
                            val frac = if (stat.expectedChapters <= 0) 0f else (stat.chaptersRead.toFloat() / stat.expectedChapters.toFloat()).coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stat.bookName, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                                    Text("${stat.chaptersRead}/${stat.expectedChapters} ch · ${stat.visits} visits", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(colors.divider)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(frac.coerceAtLeast(0.05f))
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(colors.primaryAccent)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Most-Highlighted Books
        item(key = "most_highlighted") {
            NeumorphicCard(elevation = OriaElevation.SUBTLE) {
                Text("MOST-HIGHLIGHTED BOOKS", style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                Spacer(modifier = Modifier.height(8.dp))
                if (insights.mostHighlightedBooks.isEmpty()) {
                    Text(
                        text = "Highlight verses in the reader to track your most-marked books.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                } else {
                    val maxCount = insights.mostHighlightedBooks.maxOf { it.second }.coerceAtLeast(1)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        insights.mostHighlightedBooks.forEach { (book, count) ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(book, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                                    Text("$count highlights", style = MaterialTheme.typography.labelSmall, color = colors.secondaryAccent)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(colors.divider)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth((count.toFloat() / maxCount.toFloat()).coerceAtLeast(0.08f))
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(colors.secondaryAccent)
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

@Composable
private fun InsightMetricCard(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    NeumorphicCard(modifier = modifier, elevation = OriaElevation.SUBTLE) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold), color = colors.primaryAccent)
        Text(sub, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
    }
}

@Composable
private fun ActivityBarChart(
    points: List<DayActivityPoint>,
    showEveryLabel: Boolean
) {
    val colors = OriaTheme.colors
    val tokens = OriaTheme.tokens
    val maxVal = (points.maxOfOrNull { it.chaptersCount } ?: 0).coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .neumorphicInset(cornerRadius = tokens.radius.md, colors = colors, depth = 2.dp)
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (points.isEmpty()) return@Canvas
                val slotWidth = size.width / points.size.toFloat()
                val barWidth = (slotWidth * 0.56f).coerceAtLeast(4f)
                points.forEachIndexed { idx, p ->
                    val frac = p.chaptersCount.toFloat() / maxVal.toFloat()
                    val barH = if (p.chaptersCount == 0) 4f else (size.height * frac).coerceAtLeast(10f)
                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val y = size.height - barH
                    drawRoundRect(
                        color = if (p.chaptersCount > 0) colors.primaryAccent else colors.divider,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }
        if (showEveryLabel) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                points.forEach { p ->
                    Text(
                        text = p.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (p.chaptersCount > 0) colors.primaryAccent else colors.textTertiary
                    )
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("30 days ago", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                Text("Peak: $maxVal ch/day", style = MaterialTheme.typography.labelSmall, color = colors.primaryAccent)
                Text("Today", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
            }
        }
    }
}
