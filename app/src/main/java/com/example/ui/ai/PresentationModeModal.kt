package com.example.ui.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.components.NeumorphicIconButton
import com.example.core.components.NeumorphicModal
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.neumorphicInset
import com.example.data.local.BibleLessonEntity
import com.example.data.local.SermonEntity

data class PresentationSlide(
    val heading: String,
    val body: String,
    val isScriptureQuote: Boolean = false,
    val footnote: String? = null
)

fun sermonToSlides(sermon: SermonEntity): List<PresentationSlide> = buildList {
    add(
        PresentationSlide(
            heading = sermon.title.ifBlank { "Sermon Outline" },
            body = sermon.mainReference,
            footnote = "${sermon.audience} · ${sermon.languageCode.uppercase()}"
        )
    )
    if (sermon.mainScriptureText.isNotBlank()) {
        add(
            PresentationSlide(
                heading = "Main Scripture · ${sermon.mainReference}",
                body = "\"${sermon.mainScriptureText}\"",
                isScriptureQuote = true,
                footnote = "Direct biblical text (${sermon.mainTranslationCode})"
            )
        )
    }
    if (sermon.introduction.isNotBlank()) add(PresentationSlide("Introduction", sermon.introduction))
    if (sermon.historicalContext.isNotBlank()) add(PresentationSlide("Historical Context", sermon.historicalContext))
    if (sermon.mainPointsText.isNotBlank()) add(PresentationSlide("Main Points", sermon.mainPointsText))
    if (sermon.supportingScripturesText.isNotBlank()) add(PresentationSlide("Supporting Scriptures", sermon.supportingScripturesText))
    if (sermon.illustrationsText.isNotBlank()) add(PresentationSlide("Illustrations", sermon.illustrationsText))
    if (sermon.practicalApplicationsText.isNotBlank()) add(PresentationSlide("Practical Application", sermon.practicalApplicationsText))
    if (sermon.conclusion.isNotBlank()) add(PresentationSlide("Conclusion", sermon.conclusion))
    if (sermon.discussionQuestionsText.isNotBlank()) add(PresentationSlide("Discussion Questions", sermon.discussionQuestionsText))
    if (sermon.prayerPointsText.isNotBlank()) add(PresentationSlide("Prayer Points", sermon.prayerPointsText))
}

fun lessonToSlides(lesson: BibleLessonEntity): List<PresentationSlide> = buildList {
    add(
        PresentationSlide(
            heading = lesson.title.ifBlank { "Bible Lesson" },
            body = lesson.passageReference,
            footnote = "${lesson.audienceAge} · ${lesson.languageCode.uppercase()}"
        )
    )
    if (lesson.scriptureText.isNotBlank()) {
        add(
            PresentationSlide(
                heading = "Passage · ${lesson.passageReference}",
                body = "\"${lesson.scriptureText}\"",
                isScriptureQuote = true,
                footnote = "Direct biblical text (${lesson.translationCode})"
            )
        )
    }
    if (lesson.objective.isNotBlank()) add(PresentationSlide("Learning Objective", lesson.objective))
    if (lesson.introduction.isNotBlank()) add(PresentationSlide("Introduction", lesson.introduction))
    if (lesson.teachingPointsText.isNotBlank()) add(PresentationSlide("Teaching Points", lesson.teachingPointsText))
    if (lesson.activitiesText.isNotBlank()) add(PresentationSlide("Activities", lesson.activitiesText))
    if (lesson.discussionQuestionsText.isNotBlank()) add(PresentationSlide("Discussion Questions", lesson.discussionQuestionsText))
    if (lesson.application.isNotBlank()) add(PresentationSlide("Application", lesson.application))
    if (lesson.closingPrayer.isNotBlank()) add(PresentationSlide("Closing Prayer Prompt", lesson.closingPrayer))
}

@Composable
fun PresentationModeModal(
    deckTitle: String,
    slides: List<PresentationSlide>,
    onDismiss: () -> Unit
) {
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var currentIndex by remember(slides) { mutableIntStateOf(0) }
    var textSizeSp by remember { mutableFloatStateOf(20f) }

    val safeSlides = slides.ifEmpty { listOf(PresentationSlide(deckTitle, "No slides available.")) }
    val slide = safeSlides[currentIndex.coerceIn(0, safeSlides.lastIndex)]

    NeumorphicModal(
        onDismissRequest = onDismiss,
        title = "Presentation Mode",
        subtitle = "$deckTitle · Slide ${currentIndex + 1} of ${safeSlides.size}",
        testTag = "presentation_mode_modal"
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Font scale bar for pulpit / classroom readability
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TEXT SIZE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textTertiary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeumorphicIconButton(
                        icon = Icons.Rounded.Remove,
                        contentDescription = "Decrease presentation text size",
                        onClick = { textSizeSp = (textSizeSp - 2f).coerceAtLeast(14f) }
                    )
                    Text(
                        text = "${textSizeSp.toInt()}sp",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryAccent
                    )
                    NeumorphicIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Increase presentation text size",
                        onClick = { textSizeSp = (textSizeSp + 2f).coerceAtMost(34f) }
                    )
                }
            }

            // Active Slide Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 380.dp)
                    .neumorphicInset(cornerRadius = tokens.radius.lg, colors = colors, depth = 3.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = slide.heading.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent
                )
                Text(
                    text = slide.body,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = textSizeSp.sp,
                        lineHeight = (textSizeSp * 1.4f).sp,
                        fontStyle = if (slide.isScriptureQuote) FontStyle.Italic else FontStyle.Normal
                    ),
                    color = colors.textPrimary
                )
                slide.footnote?.let { note ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = note,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                }
            }

            // Navigation Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeumorphicButton(
                    text = "Previous",
                    leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                    style = NeumorphicButtonStyle.SECONDARY,
                    enabled = currentIndex > 0,
                    onClick = { currentIndex = (currentIndex - 1).coerceAtLeast(0) },
                    modifier = Modifier.weight(1f),
                    testTag = "presentation_prev_btn"
                )
                NeumorphicButton(
                    text = if (currentIndex == safeSlides.lastIndex) "Done" else "Next",
                    leadingIcon = if (currentIndex == safeSlides.lastIndex) null else Icons.AutoMirrored.Rounded.ArrowForward,
                    style = NeumorphicButtonStyle.PRIMARY,
                    onClick = {
                        if (currentIndex == safeSlides.lastIndex) onDismiss()
                        else currentIndex = (currentIndex + 1).coerceAtMost(safeSlides.lastIndex)
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "presentation_next_btn"
                )
            }
        }
    }
}
