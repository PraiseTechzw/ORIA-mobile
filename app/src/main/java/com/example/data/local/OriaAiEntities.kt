package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ai_conversations",
    indices = [
        Index(value = ["updatedAt"]),
        Index(value = ["mode"])
    ]
)
data class AiConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val mode: String = "CHAT", // CHAT, VERSE_STUDY, CHAPTER_STUDY, etc.
    val languageCode: String = "en", // "en" or "sn"
    val contextReference: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "ai_messages",
    foreignKeys = [
        ForeignKey(
            entity = AiConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["conversationId"]),
        Index(value = ["createdAt"])
    ]
)
data class AiMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val conversationId: Long,
    val isUser: Boolean,
    val text: String,
    val lens: String = "BALANCED",
    val languageCode: String = "en",
    val quotedReference: String = "",
    val quotedScriptureText: String = "",
    val quotedTranslationCode: String = "",
    val structuredJson: String = "",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sermons",
    indices = [
        Index(value = ["updatedAt"])
    ]
)
data class SermonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val mainReference: String,
    val mainScriptureText: String = "",
    val mainTranslationCode: String = "",
    val audience: String = "Church Congregation",
    val introduction: String = "",
    val mainPointsText: String = "", // newline-separated editable points
    val supportingScripturesText: String = "",
    val historicalContext: String = "",
    val illustrationsText: String = "",
    val practicalApplicationsText: String = "",
    val conclusion: String = "",
    val discussionQuestionsText: String = "",
    val prayerPointsText: String = "",
    val languageCode: String = "en",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "bible_lessons",
    indices = [
        Index(value = ["updatedAt"]),
        Index(value = ["lessonType"])
    ]
)
data class BibleLessonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val lessonType: String, // YOUTH, CHILDREN, SMALL_GROUP, SUNDAY_SCHOOL, CHURCH_DISCUSSION, PERSONAL_DEVOTIONAL
    val audienceAge: String,
    val passageReference: String,
    val scriptureText: String = "",
    val translationCode: String = "",
    val objective: String = "",
    val introduction: String = "",
    val teachingPointsText: String = "",
    val activitiesText: String = "",
    val discussionQuestionsText: String = "",
    val application: String = "",
    val closingPrayer: String = "",
    val languageCode: String = "en",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "prayer_entries",
    indices = [
        Index(value = ["createdAt"]),
        Index(value = ["topic"])
    ]
)
data class PrayerEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val topic: String,
    val scriptureReference: String = "",
    val scriptureText: String = "",
    val translationCode: String = "",
    val prayerBody: String,
    val reflectionNote: String = "",
    val isAiDrafted: Boolean = false,
    val isFavorite: Boolean = false,
    val isAnswered: Boolean = false,
    val isEncrypted: Boolean = false,
    val languageCode: String = "en",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "quiz_attempts",
    indices = [
        Index(value = ["createdAt"])
    ]
)
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val scopeType: String, // CHAPTER, BOOK, CHARACTER, TOPIC
    val scopeLabel: String,
    val difficulty: String, // BEGINNER, INTERMEDIATE, SCHOLAR
    val questionType: String, // MULTIPLE_CHOICE, TRUE_FALSE, FILL_BLANK, MIXED
    val score: Int,
    val totalQuestions: Int,
    val languageCode: String = "en",
    val createdAt: Long = System.currentTimeMillis()
)
