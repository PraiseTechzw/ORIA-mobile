package com.example.ui.ai

import com.example.data.local.AiConversationEntity
import com.example.data.local.AiMessageEntity
import com.example.data.local.BibleLessonEntity
import com.example.data.local.PrayerEntryEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SermonEntity
import com.example.domain.ai.AiContextPassage
import com.example.domain.ai.AiLanguage
import com.example.domain.ai.AiStudyMode
import com.example.domain.ai.AiWorkspaceTab
import com.example.domain.ai.BibleQuizDraft
import com.example.domain.ai.ContextualVerseAnalysis
import com.example.domain.ai.LessonType
import com.example.domain.ai.QuizDifficulty
import com.example.domain.ai.QuizQuestionType
import com.example.domain.ai.QuizScope
import com.example.domain.ai.ReferenceVerificationSummary
import com.example.domain.ai.StudyLens

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val partialText: String) : AiResponseState
    data class Error(val message: String, val failedPrompt: String? = null) : AiResponseState
}

sealed interface StudyModeResultState {
    data object Idle : StudyModeResultState
    data object Loading : StudyModeResultState
    data class StreamingText(val mode: AiStudyMode, val target: String, val text: String) : StudyModeResultState
    data class TextSuccess(
        val mode: AiStudyMode,
        val target: String,
        val text: String,
        val quoteRef: String = "",
        val quoteText: String = "",
        val quoteTranslation: String = ""
    ) : StudyModeResultState
    data class VerseAnalysisSuccess(val analysis: ContextualVerseAnalysis) : StudyModeResultState
    data class Error(val message: String) : StudyModeResultState
}

sealed interface GeneratorState<out T> {
    data object Idle : GeneratorState<Nothing>
    data object Loading : GeneratorState<Nothing>
    data class Ready<T>(val data: T) : GeneratorState<T>
    data class Error(val message: String) : GeneratorState<Nothing>
}

data class ActiveQuizState(
    val quiz: BibleQuizDraft,
    val scopeType: QuizScope,
    val difficulty: QuizDifficulty,
    val questionType: QuizQuestionType,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, String> = emptyMap(),
    val revealedIndices: Set<Int> = emptySet(),
    val isFinished: Boolean = false
)

data class AiCompanionUiState(
    val activeTab: AiWorkspaceTab = AiWorkspaceTab.CHAT,
    val language: AiLanguage = AiLanguage.ENGLISH,
    val isShonaInstalled: Boolean = false,
    val isKeystoreAvailable: Boolean = false,
    val remainingRequestsMinute: Int = 12,
    val remainingRequestsHour: Int = 60,

    // Chat
    val selectedLens: StudyLens = StudyLens.BALANCED,
    val draftInput: String = "",
    val activeConversationId: Long? = null,
    val activeContextPassage: AiContextPassage? = null,
    val conversations: List<AiConversationEntity> = emptyList(),
    val messages: List<AiMessageEntity> = emptyList(),
    val verifiedMessageRefs: Map<Long, ReferenceVerificationSummary> = emptyMap(),
    val responseState: AiResponseState = AiResponseState.Idle,

    // Study Modes
    val selectedStudyMode: AiStudyMode = AiStudyMode.VERSE_STUDY,
    val studyTargetInput: String = "",
    val studyCompareTranslation: String = "",
    val studyModeState: StudyModeResultState = StudyModeResultState.Idle,
    val studyVerification: ReferenceVerificationSummary? = null,

    // Sermons
    val sermonState: GeneratorState<SermonEntity> = GeneratorState.Idle,
    val savedSermons: List<SermonEntity> = emptyList(),

    // Lessons
    val selectedLessonType: LessonType = LessonType.SMALL_GROUP,
    val lessonState: GeneratorState<BibleLessonEntity> = GeneratorState.Idle,
    val savedLessons: List<BibleLessonEntity> = emptyList(),

    // Prayer
    val prayerState: GeneratorState<PrayerEntryEntity> = GeneratorState.Idle,
    val savedPrayers: List<PrayerEntryEntity> = emptyList(),

    // Quizzes
    val quizState: GeneratorState<ActiveQuizState> = GeneratorState.Idle,
    val quizAttempts: List<QuizAttemptEntity> = emptyList()
)
