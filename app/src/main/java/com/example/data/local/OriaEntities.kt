package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "translations")
data class TranslationEntity(
    @PrimaryKey val code: String,
    val name: String,
    val shortName: String = code,
    val language: String,
    val languageCode: String = "en",
    val description: String,
    val publisher: String = "",
    val licenseName: String = "Public Domain",
    val licenseUrl: String = "",
    val attributionText: String = "",
    val versionLabel: String = "",
    val sourceUrl: String = "",
    val sourceFormat: String = "USFM 3.0",
    val downloadSizeBytes: Long = 0L,
    val isDefault: Boolean = false,
    val isOfflineAvailable: Boolean = true,
    val isInstalled: Boolean = false,
    val bookCount: Int = 0,
    val chapterCount: Int = 0,
    val verseCount: Int = 0,
    val installedAt: Long? = null
)

@Entity(
    tableName = "books",
    foreignKeys = [
        ForeignKey(
            entity = TranslationEntity::class,
            parentColumns = ["code"],
            childColumns = ["translationCode"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["translationCode"]),
        Index(value = ["translationCode", "bookOrder"], unique = true),
        Index(value = ["translationCode", "usfmCode"], unique = true)
    ]
)
data class BookEntity(
    @PrimaryKey val id: String,
    val translationCode: String,
    val usfmCode: String,
    val bookOrder: Int,
    val name: String,
    val abbreviation: String,
    val testament: String, // "OT" or "NT"
    val category: String,
    val chapterCount: Int
)

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["bookId"]),
        Index(value = ["bookId", "chapterNumber"], unique = true)
    ]
)
data class ChapterEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val chapterNumber: Int,
    val summary: String,
    val verseCount: Int
)

@Entity(
    tableName = "verses",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["translationCode"]),
        Index(value = ["translationCode", "usfmCode", "chapterNumber", "verseNumber"]),
        Index(value = ["bookId", "chapterNumber", "verseNumber"], unique = true)
    ]
)
data class VerseEntity(
    @PrimaryKey val id: String,
    val translationCode: String,
    val bookId: String,
    val usfmCode: String,
    val bookName: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val text: String,
    val heading: String? = null,
    val isParagraphStart: Boolean = false,
    val isPoetry: Boolean = false,
    val isOmittedInEdition: Boolean = false
)

/**
 * SQLite FTS4 virtual table mirroring `verses` for fast offline full-text search
 * (single-word, prefix, exact phrase, and multi-word queries across installed translations).
 */
@Fts4(contentEntity = VerseEntity::class)
@Entity(tableName = "verses_fts")
data class VerseFtsEntity(
    val bookName: String,
    val text: String
)

@Entity(
    tableName = "bookmark_folders",
    indices = [
        Index(value = ["name"], unique = true)
    ]
)
data class BookmarkFolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "bookmarks",
    indices = [
        Index(value = ["verseId"], unique = true),
        Index(value = ["folderId"]),
        Index(value = ["createdAt"])
    ]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val verseId: String,
    val translationCode: String,
    val bookId: String,
    val usfmCode: String = "",
    val bookName: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val endVerseNumber: Int? = null,
    val bookmarkType: String = "VERSE", // VERSE, RANGE, CHAPTER, PASSAGE
    val verseText: String,
    val label: String = "",
    val description: String = "",
    val folderId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "favourites",
    indices = [
        Index(value = ["verseId"], unique = true),
        Index(value = ["createdAt"])
    ]
)
data class FavouriteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val verseId: String,
    val translationCode: String,
    val usfmCode: String,
    val bookName: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val verseText: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "highlights",
    indices = [
        Index(value = ["verseId"], unique = true),
        Index(value = ["colorKey"])
    ]
)
data class HighlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val verseId: String,
    val translationCode: String,
    val bookId: String,
    val usfmCode: String = "",
    val bookName: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val verseText: String,
    val colorKey: String,
    val customColorHex: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notes",
    indices = [
        Index(value = ["verseId"]),
        Index(value = ["noteType"]),
        Index(value = ["updatedAt"])
    ]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val verseId: String? = null,
    val translationCode: String? = null,
    val bookId: String? = null,
    val usfmCode: String? = null,
    val bookName: String? = null,
    val chapterNumber: Int? = null,
    val verseNumber: Int? = null,
    val noteType: String = "GENERAL", // VERSE, CHAPTER, GENERAL
    val title: String,
    val body: String,
    val tags: String = "",
    val attachedReferences: String = "", // pipe-separated "JHN 3:16|ROM 8:1"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reading_history",
    indices = [
        Index(value = ["bookId", "chapterNumber"]),
        Index(value = ["visitedAt"])
    ]
)
data class ReadingHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bookId: String,
    val bookName: String,
    val chapterNumber: Int,
    val verseNumber: Int = 1,
    val translationCode: String,
    val visitedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reading_sessions",
    indices = [
        Index(value = ["startedAt"]),
        Index(value = ["usfmCode"])
    ]
)
data class ReadingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bookId: String,
    val usfmCode: String,
    val bookName: String,
    val chapterNumber: Int,
    val translationCode: String,
    val startedAt: Long,
    val durationSeconds: Int
)

@Entity(tableName = "reading_plans")
data class ReadingPlanEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val totalDays: Int,
    val description: String,
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val isCustom: Boolean = false,
    val startDateEpochDay: Long? = null,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 7,
    val reminderMinute: Int = 30
)

@Entity(
    tableName = "reading_plan_days",
    foreignKeys = [
        ForeignKey(
            entity = ReadingPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["planId", "dayNumber"], unique = true)
    ]
)
data class ReadingPlanDayEntity(
    @PrimaryKey val id: String,
    val planId: String,
    val dayNumber: Int,
    val title: String,
    val bookName: String,
    val usfmCode: String = "",
    val chapterNumber: Int,
    val endChapterNumber: Int? = null,
    val passageLabel: String = "",
    val reflection: String
)

@Entity(
    tableName = "reading_progress",
    indices = [
        Index(value = ["planId"]),
        Index(value = ["completedAt"])
    ]
)
data class ReadingProgressEntity(
    @PrimaryKey val id: String,
    val planId: String,
    val dayNumber: Int,
    val isCompleted: Boolean = true,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_preferences")
data class UserPreferenceEntity(
    @PrimaryKey val key: String,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "search_history",
    indices = [
        Index(value = ["query"], unique = true),
        Index(value = ["searchedAt"])
    ]
)
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val query: String,
    val resultCount: Int,
    val searchedAt: Long = System.currentTimeMillis()
)

object PreferenceKeys {
    const val THEME_MODE = "theme_mode"
    const val FONT_SCALE = "font_scale"
    const val READER_FONT = "reader_font"
    const val LINE_SPACING = "line_spacing"
    const val PARAGRAPH_SPACING = "paragraph_spacing"
    const val HORIZONTAL_MARGIN = "horizontal_margin"
    const val FULL_SCREEN_READING = "full_screen_reading"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val DEFAULT_TRANSLATION = "default_translation"
    const val COMPARE_TRANSLATION = "compare_translation"
    const val USER_DISPLAY_NAME = "user_display_name"
    const val SHOW_VERSE_NUMBERS = "show_verse_numbers"
    const val SHOW_SECTION_HEADINGS = "show_section_headings"
    const val AUDIO_SPEED = "audio_speed"
    const val AUDIO_PITCH = "audio_pitch"
    const val AUDIO_VOICE_NAME = "audio_voice_name"
    const val AUDIO_AUTO_ADVANCE = "audio_auto_advance"
    const val AUDIO_VERSE_BY_VERSE = "audio_verse_by_verse"
    const val CUSTOM_HIGHLIGHT_COLORS = "custom_highlight_colors"
    const val AI_LANGUAGE = "ai_language"
    const val AI_REQUEST_TIMESTAMPS = "ai_request_timestamps"
    const val APP_LOCK_ENABLED = "app_lock_enabled"
}
