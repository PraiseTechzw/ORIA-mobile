package com.example.domain.backup

import com.example.data.local.BookmarkEntity
import com.example.data.local.HighlightEntity
import com.example.data.local.MemoryVerseEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReadingProgressEntity
import org.json.JSONArray
import org.json.JSONObject

data class OriaBackupPayload(
    val schemaVersion: Int,
    val exportedAt: Long,
    val bookmarks: List<BookmarkEntity>,
    val highlights: List<HighlightEntity>,
    val notes: List<NoteEntity>,
    val memoryVerses: List<MemoryVerseEntity>,
    val readingProgress: List<ReadingProgressEntity>
)

data class BackupRestoreSummary(
    val bookmarksImported: Int,
    val highlightsImported: Int,
    val notesMerged: Int,
    val memoryVersesMerged: Int,
    val progressImported: Int
)

sealed interface BackupParseResult {
    data class Valid(val payload: OriaBackupPayload) : BackupParseResult
    data class Invalid(val reason: String) : BackupParseResult
}

/**
 * Offline, schema-validated JSON backup serializer and merge conflict resolver.
 * Never exports unencrypted prayer journals (which remain Keystore-protected on-device).
 * Uses newest-updatedAt-wins conflict resolution when merging notes and memory verses.
 */
object OriaBackupManager {

    const val CURRENT_SCHEMA_VERSION = 1

    fun serialize(payload: OriaBackupPayload): String {
        val root = JSONObject().apply {
            put("app", "ORIA")
            put("schemaVersion", payload.schemaVersion)
            put("exportedAt", payload.exportedAt)

            put("bookmarks", JSONArray().apply {
                payload.bookmarks.forEach { b ->
                    put(JSONObject().apply {
                        put("verseId", b.verseId)
                        put("translationCode", b.translationCode)
                        put("bookId", b.bookId)
                        put("usfmCode", b.usfmCode)
                        put("bookName", b.bookName)
                        put("chapterNumber", b.chapterNumber)
                        put("verseNumber", b.verseNumber)
                        if (b.endVerseNumber != null) put("endVerseNumber", b.endVerseNumber)
                        put("bookmarkType", b.bookmarkType)
                        put("verseText", b.verseText)
                        put("label", b.label)
                        put("description", b.description)
                        put("createdAt", b.createdAt)
                    })
                }
            })

            put("highlights", JSONArray().apply {
                payload.highlights.forEach { h ->
                    put(JSONObject().apply {
                        put("verseId", h.verseId)
                        put("translationCode", h.translationCode)
                        put("bookId", h.bookId)
                        put("usfmCode", h.usfmCode)
                        put("bookName", h.bookName)
                        put("chapterNumber", h.chapterNumber)
                        put("verseNumber", h.verseNumber)
                        put("verseText", h.verseText)
                        put("colorKey", h.colorKey)
                        if (h.customColorHex != null) put("customColorHex", h.customColorHex)
                        put("createdAt", h.createdAt)
                    })
                }
            })

            put("notes", JSONArray().apply {
                payload.notes.forEach { n ->
                    put(JSONObject().apply {
                        if (n.verseId != null) put("verseId", n.verseId)
                        if (n.translationCode != null) put("translationCode", n.translationCode)
                        if (n.bookId != null) put("bookId", n.bookId)
                        if (n.usfmCode != null) put("usfmCode", n.usfmCode)
                        if (n.bookName != null) put("bookName", n.bookName)
                        if (n.chapterNumber != null) put("chapterNumber", n.chapterNumber)
                        if (n.verseNumber != null) put("verseNumber", n.verseNumber)
                        put("noteType", n.noteType)
                        put("title", n.title)
                        put("body", n.body)
                        put("tags", n.tags)
                        put("attachedReferences", n.attachedReferences)
                        put("createdAt", n.createdAt)
                        put("updatedAt", n.updatedAt)
                    })
                }
            })

            put("memoryVerses", JSONArray().apply {
                payload.memoryVerses.forEach { m ->
                    put(JSONObject().apply {
                        put("verseKey", m.verseKey)
                        put("translationCode", m.translationCode)
                        put("usfmCode", m.usfmCode)
                        put("bookName", m.bookName)
                        put("chapterNumber", m.chapterNumber)
                        put("startVerse", m.startVerse)
                        if (m.endVerse != null) put("endVerse", m.endVerse)
                        put("referenceLabel", m.referenceLabel)
                        put("verseText", m.verseText)
                        put("collectionLabel", m.collectionLabel)
                        put("easeFactor", m.easeFactor.toDouble())
                        put("intervalDays", m.intervalDays)
                        put("repetitions", m.repetitions)
                        put("nextReviewAt", m.nextReviewAt)
                        if (m.lastReviewedAt != null) put("lastReviewedAt", m.lastReviewedAt)
                        put("lastAccuracy", m.lastAccuracy.toDouble())
                        put("masteryLevel", m.masteryLevel)
                        put("totalReviews", m.totalReviews)
                        put("createdAt", m.createdAt)
                        put("updatedAt", m.updatedAt)
                    })
                }
            })

            put("readingProgress", JSONArray().apply {
                payload.readingProgress.forEach { p ->
                    put(JSONObject().apply {
                        put("planId", p.planId)
                        put("dayNumber", p.dayNumber)
                        put("completedAt", p.completedAt)
                    })
                }
            })
        }
        return root.toString(2)
    }

    fun parse(rawJson: String): BackupParseResult {
        if (rawJson.isBlank()) return BackupParseResult.Invalid("Backup file is empty.")
        if (rawJson.length > 10_000_000) return BackupParseResult.Invalid("Backup file exceeds safe 10 MB limit.")
        return try {
            val root = JSONObject(rawJson)
            if (root.optString("app") != "ORIA") {
                return BackupParseResult.Invalid("Unrecognized backup format (missing ORIA header).")
            }
            val version = root.optInt("schemaVersion", -1)
            if (version != CURRENT_SCHEMA_VERSION) {
                return BackupParseResult.Invalid("Unsupported backup schema version: $version.")
            }

            val bookmarks = buildList {
                val arr = root.optJSONArray("bookmarks") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val vId = o.optString("verseId")
                    if (vId.isBlank()) continue
                    add(
                        BookmarkEntity(
                            verseId = vId,
                            translationCode = o.optString("translationCode", "KJV"),
                            bookId = o.optString("bookId"),
                            usfmCode = o.optString("usfmCode"),
                            bookName = o.optString("bookName"),
                            chapterNumber = o.optInt("chapterNumber", 1).coerceAtLeast(1),
                            verseNumber = o.optInt("verseNumber", 1).coerceAtLeast(1),
                            endVerseNumber = if (o.has("endVerseNumber")) o.optInt("endVerseNumber") else null,
                            bookmarkType = o.optString("bookmarkType", "VERSE"),
                            verseText = o.optString("verseText"),
                            label = o.optString("label"),
                            description = o.optString("description"),
                            folderId = null,
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val highlights = buildList {
                val arr = root.optJSONArray("highlights") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val vId = o.optString("verseId")
                    if (vId.isBlank()) continue
                    add(
                        HighlightEntity(
                            verseId = vId,
                            translationCode = o.optString("translationCode", "KJV"),
                            bookId = o.optString("bookId"),
                            usfmCode = o.optString("usfmCode"),
                            bookName = o.optString("bookName"),
                            chapterNumber = o.optInt("chapterNumber", 1).coerceAtLeast(1),
                            verseNumber = o.optInt("verseNumber", 1).coerceAtLeast(1),
                            verseText = o.optString("verseText"),
                            colorKey = o.optString("colorKey", "GOLD"),
                            customColorHex = if (o.has("customColorHex")) o.optLong("customColorHex") else null,
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val notes = buildList {
                val arr = root.optJSONArray("notes") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val title = o.optString("title")
                    val body = o.optString("body")
                    if (title.isBlank() && body.isBlank()) continue
                    add(
                        NoteEntity(
                            verseId = o.optString("verseId").takeIf { it.isNotBlank() },
                            translationCode = o.optString("translationCode").takeIf { it.isNotBlank() },
                            bookId = o.optString("bookId").takeIf { it.isNotBlank() },
                            usfmCode = o.optString("usfmCode").takeIf { it.isNotBlank() },
                            bookName = o.optString("bookName").takeIf { it.isNotBlank() },
                            chapterNumber = if (o.has("chapterNumber")) o.optInt("chapterNumber") else null,
                            verseNumber = if (o.has("verseNumber")) o.optInt("verseNumber") else null,
                            noteType = o.optString("noteType", "GENERAL"),
                            title = title.ifBlank { "Restored Note" },
                            body = body,
                            tags = o.optString("tags"),
                            attachedReferences = o.optString("attachedReferences"),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val memoryVerses = buildList {
                val arr = root.optJSONArray("memoryVerses") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val key = o.optString("verseKey")
                    val text = o.optString("verseText")
                    if (key.isBlank() || text.isBlank()) continue
                    add(
                        MemoryVerseEntity(
                            verseKey = key,
                            translationCode = o.optString("translationCode", "KJV"),
                            usfmCode = o.optString("usfmCode"),
                            bookName = o.optString("bookName"),
                            chapterNumber = o.optInt("chapterNumber", 1).coerceAtLeast(1),
                            startVerse = o.optInt("startVerse", 1).coerceAtLeast(1),
                            endVerse = if (o.has("endVerse")) o.optInt("endVerse") else null,
                            verseText = text,
                            collectionLabel = o.optString("collectionLabel", "Personal"),
                            easeFactor = o.optDouble("easeFactor", 2.5).toFloat().coerceAtLeast(1.3f),
                            intervalDays = o.optInt("intervalDays", 1).coerceAtLeast(1),
                            repetitions = o.optInt("repetitions", 0).coerceAtLeast(0),
                            nextReviewAt = o.optLong("nextReviewAt", System.currentTimeMillis()),
                            lastReviewedAt = if (o.has("lastReviewedAt")) o.optLong("lastReviewedAt") else null,
                            lastAccuracy = o.optDouble("lastAccuracy", 0.0).toFloat().coerceIn(0f, 1f),
                            masteryLevel = o.optString("masteryLevel", "NEW"),
                            totalReviews = o.optInt("totalReviews", 0).coerceAtLeast(0),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val progress = buildList {
                val arr = root.optJSONArray("readingProgress") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val planId = o.optString("planId")
                    if (planId.isBlank()) continue
                    val dayNum = o.optInt("dayNumber", 1).coerceAtLeast(1)
                    add(
                        ReadingProgressEntity(
                            id = "${planId}_$dayNum",
                            planId = planId,
                            dayNumber = dayNum,
                            isCompleted = true,
                            completedAt = o.optLong("completedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            BackupParseResult.Valid(
                OriaBackupPayload(
                    schemaVersion = version,
                    exportedAt = root.optLong("exportedAt", 0L),
                    bookmarks = bookmarks,
                    highlights = highlights,
                    notes = notes,
                    memoryVerses = memoryVerses,
                    readingProgress = progress
                )
            )
        } catch (e: Exception) {
            BackupParseResult.Invalid("Corrupt or unreadable backup JSON: ${e.message ?: "parse error"}")
        }
    }

    /**
     * Resolves conflicts when restoring notes: matches on (title, createdAt) and keeps whichever
     * version has the newer [NoteEntity.updatedAt]. Returns only notes to insert or update.
     */
    fun mergeNotes(existing: List<NoteEntity>, incoming: List<NoteEntity>): Pair<List<NoteEntity>, List<NoteEntity>> {
        val bySignature = existing.associateBy { "${it.title.lowercase()}|${it.createdAt}" }
        val toInsert = mutableListOf<NoteEntity>()
        val toUpdate = mutableListOf<NoteEntity>()
        for (inc in incoming) {
            val match = bySignature["${inc.title.lowercase()}|${inc.createdAt}"]
            if (match == null) {
                toInsert.add(inc.copy(id = 0L))
            } else if (inc.updatedAt > match.updatedAt) {
                toUpdate.add(inc.copy(id = match.id))
            }
        }
        return toInsert to toUpdate
    }

    /**
     * Resolves conflicts when restoring memory verses by unique [MemoryVerseEntity.verseKey],
     * keeping the record with the newer [MemoryVerseEntity.updatedAt].
     */
    fun mergeMemoryVerses(existing: List<MemoryVerseEntity>, incoming: List<MemoryVerseEntity>): List<MemoryVerseEntity> {
        val byKey = existing.associateBy { it.verseKey }
        return incoming.filter { inc ->
            val prior = byKey[inc.verseKey]
            prior == null || inc.updatedAt > prior.updatedAt
        }
    }
}
