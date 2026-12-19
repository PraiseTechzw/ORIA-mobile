package com.example.domain.ai

enum class AiLanguage(
    val code: String,
    val displayName: String,
    val shortCode: String,
    val promptName: String
) {
    ENGLISH("en", "English", "EN", "simple, clear English"),
    SHONA("sn", "ChiShona", "SN", "natural, reverent Shona (ChiShona)");

    companion object {
        fun fromCode(code: String?): AiLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

enum class AiWorkspaceTab(val label: String) {
    CHAT("Companion"),
    MODES("Study Modes"),
    SERMONS("Sermons"),
    LESSONS("Lessons"),
    PRAYER("Prayer"),
    QUIZZES("Quizzes")
}

enum class AiStudyMode(
    val label: String,
    val shortLabel: String,
    val description: String
) {
    VERSE_STUDY(
        label = "Verse Study",
        shortLabel = "Verse",
        description = "10-part contextual analysis of a single verse or passage"
    ),
    CHAPTER_STUDY(
        label = "Chapter Study",
        shortLabel = "Chapter",
        description = "Structured summary, outline, key themes, and lessons"
    ),
    BOOK_STUDY(
        label = "Book Study",
        shortLabel = "Book",
        description = "Themes, structure, authorship traditions, and historical setting"
    ),
    CHARACTER_STUDY(
        label = "Character Study",
        shortLabel = "Character",
        description = "Biblical figures, choices, relationships, and lasting lessons"
    ),
    TOPIC_STUDY(
        label = "Topic Study",
        shortLabel = "Topic",
        description = "Cross-canonical exploration of core biblical themes"
    ),
    COMPARATIVE_STUDY(
        label = "Comparative Study",
        shortLabel = "Compare",
        description = "Compare parallel passages or installed Bible translations"
    )
}

enum class LessonType(val label: String, val defaultAudience: String) {
    YOUTH("Youth Bible Study", "Ages 13–18"),
    CHILDREN("Children's Lesson", "Ages 6–12"),
    SMALL_GROUP("Small-Group Lesson", "Adults & Mixed Ages"),
    SUNDAY_SCHOOL("Sunday School Lesson", "Ages 8–11"),
    CHURCH_DISCUSSION("Church Discussion Guide", "Congregational Groups"),
    PERSONAL_DEVOTIONAL("Personal Devotional", "Individual Reflection");

    companion object {
        fun fromName(name: String?): LessonType =
            entries.firstOrNull { it.name == name } ?: SMALL_GROUP
    }
}

enum class QuizDifficulty(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    SCHOLAR("Scholar");

    companion object {
        fun fromName(name: String?): QuizDifficulty =
            entries.firstOrNull { it.name == name } ?: BEGINNER
    }
}

enum class QuizQuestionType(val label: String) {
    MULTIPLE_CHOICE("Multiple Choice"),
    TRUE_FALSE("True or False"),
    FILL_BLANK("Fill in the Blanks"),
    MIXED("Mixed")
}

enum class QuizScope(val label: String) {
    CHAPTER("Chapter"),
    BOOK("Book"),
    CHARACTER("Character"),
    TOPIC("Topic")
}

object AiCuratedLists {
    val studyTopics = listOf(
        "Faith",
        "Love",
        "Forgiveness",
        "Prayer",
        "Salvation",
        "Grace",
        "Holiness",
        "Wisdom",
        "Leadership",
        "Relationships",
        "Temptation"
    )

    val prayerTopics = listOf(
        "Gratitude & Praise",
        "Guidance & Wisdom",
        "Forgiveness & Peace",
        "Strength in Trials",
        "Family & Relationships",
        "Healing & Comfort",
        "Church & Leaders",
        "Serving Others",
        "Repentance & Renewal",
        "Hope & Courage"
    )

    val notableCharacters = listOf(
        "Abraham", "Ruth", "David", "Esther", "Daniel",
        "Mary", "Peter", "Paul", "John", "Barnabas"
    )

    val starterPromptsEn = listOf(
        "What does this verse mean?",
        "Why did Jesus say this?",
        "What was happening historically?",
        "How can I apply this Scripture?",
        "What does the Bible say about forgiveness?",
        "Explain this passage in simple English.",
        "Explain this passage in Shona."
    )

    val starterPromptsSn = listOf(
        "Vhesi iri rinorevei?",
        "Nei Jesu akataura mashoko aya?",
        "Chii chaiitika munhoroondo panguva iyi?",
        "Ndingashandisa sei rugwaro urwu muupenyu hwangu?",
        "Bhaibheri rinoti chii nezvekuregererana?",
        "Tsanangura ndima iyi muchiShona chakapfava."
    )
}

/**
 * Represents verified Scripture loaded strictly from the local SQLite database.
 * Passed to the AI model so it never invents quotations in English or Shona.
 */
data class AiContextPassage(
    val usfmCode: String,
    val bookName: String,
    val chapterNumber: Int,
    val startVerse: Int,
    val endVerse: Int? = null,
    val translationCode: String,
    val directText: String,
    val shonaDirectText: String? = null
) {
    val referenceLabel: String
        get() = if (endVerse != null && endVerse > startVerse) {
            "$bookName $chapterNumber:$startVerse-$endVerse"
        } else {
            "$bookName $chapterNumber:$startVerse"
        }
}

data class ContextualVerseAnalysis(
    val reference: String,
    val scriptureQuote: String,
    val translationCode: String,
    val simpleExplanation: String,
    val historicalBackground: String,
    val culturalBackground: String,
    val literaryContext: String,
    val biblicalContext: String,
    val importantThemes: List<String>,
    val keyLessons: List<String>,
    val practicalApplication: String,
    val relatedScriptures: List<String>,
    val reflectionQuestions: List<String>,
    val interpretiveNotes: String
)

data class SermonDraft(
    val title: String,
    val mainReference: String,
    val introduction: String,
    val mainPoints: List<String>,
    val supportingScriptures: List<String>,
    val historicalContext: String,
    val illustrations: List<String>,
    val practicalApplications: List<String>,
    val conclusion: String,
    val discussionQuestions: List<String>,
    val prayerPoints: List<String>
)

data class BibleLessonDraft(
    val title: String,
    val objective: String,
    val introduction: String,
    val teachingPoints: List<String>,
    val activities: List<String>,
    val discussionQuestions: List<String>,
    val application: String,
    val closingPrayer: String,
    val supportingReferences: List<String>
)

data class PrayerDraft(
    val title: String,
    val scriptureReference: String,
    val prayerBody: String,
    val reflectionNote: String
)

data class QuizQuestionItem(
    val type: String, // MULTIPLE_CHOICE, TRUE_FALSE, FILL_BLANK
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val scriptureReference: String
)

data class BibleQuizDraft(
    val title: String,
    val scopeLabel: String,
    val difficulty: String,
    val questions: List<QuizQuestionItem>
)

data class AiLaunchRequest(
    val tab: AiWorkspaceTab = AiWorkspaceTab.CHAT,
    val studyMode: AiStudyMode = AiStudyMode.VERSE_STUDY,
    val prompt: String? = null,
    val passage: AiContextPassage? = null,
    val requestedLanguage: AiLanguage? = null
)
