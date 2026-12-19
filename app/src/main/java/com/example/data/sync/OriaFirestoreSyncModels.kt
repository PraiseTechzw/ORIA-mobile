package com.example.data.sync

import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import org.json.JSONObject

enum class SyncOperationType { CREATE, UPDATE, DELETE, GET, LIST }

enum class SyncWinner { LOCAL, REMOTE, EQUAL }

data class CloudSyncSummary(
    val pushedCount: Int = 0,
    val pulledCount: Int = 0,
    val conflictsResolved: Int = 0,
    val syncedAtMs: Long = System.currentTimeMillis()
)

fun resolveLastWriteWins(localUpdatedAtMs: Long, remoteUpdatedAtMs: Long): SyncWinner = when {
    remoteUpdatedAtMs > localUpdatedAtMs -> SyncWinner.REMOTE
    localUpdatedAtMs > remoteUpdatedAtMs -> SyncWinner.LOCAL
    else -> SyncWinner.EQUAL
}

fun sanitizeFirestoreDocId(raw: String): String {
    val cleaned = raw.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120)
    return cleaned.ifBlank { "doc_${raw.hashCode().toUInt()}" }
}

fun handleFirestoreError(error: Exception, op: SyncOperationType, path: String) {
    val payload = JSONObject().apply {
        put("error", error.message ?: error.javaClass.simpleName)
        put("operationType", op.name)
        put("path", path)
    }
    Log.e("OriaCloudSync", payload.toString())
}

@Keep
@IgnoreExtraProperties
data class SyncedBookmarkDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val verseId: String = "",
    val translationCode: String = "KJV",
    val usfmCode: String = "",
    val bookName: String = "",
    val chapterNumber: Int = 1,
    val verseNumber: Int = 1,
    val verseText: String = "",
    val label: String = "",
    val description: String = "",
    val deleted: Boolean = false,
    val clientUpdatedAtMs: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "verseId" to verseId.take(128),
        "translationCode" to translationCode.take(16),
        "usfmCode" to usfmCode.take(8),
        "bookName" to bookName.take(64),
        "chapterNumber" to chapterNumber.coerceIn(1, 200),
        "verseNumber" to verseNumber.coerceIn(1, 200),
        "verseText" to verseText.take(2000),
        "label" to label.take(120),
        "description" to description.take(500),
        "deleted" to deleted,
        "clientUpdatedAtMs" to clientUpdatedAtMs.coerceAtLeast(0L),
        "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SyncedHighlightDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val verseId: String = "",
    val translationCode: String = "KJV",
    val usfmCode: String = "",
    val bookName: String = "",
    val chapterNumber: Int = 1,
    val verseNumber: Int = 1,
    val verseText: String = "",
    val colorKey: String = "GOLD",
    val deleted: Boolean = false,
    val clientUpdatedAtMs: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "verseId" to verseId.take(128),
        "translationCode" to translationCode.take(16),
        "usfmCode" to usfmCode.take(8),
        "bookName" to bookName.take(64),
        "chapterNumber" to chapterNumber.coerceIn(1, 200),
        "verseNumber" to verseNumber.coerceIn(1, 200),
        "verseText" to verseText.take(2000),
        "colorKey" to colorKey.take(32),
        "deleted" to deleted,
        "clientUpdatedAtMs" to clientUpdatedAtMs.coerceAtLeast(0L),
        "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SyncedNoteDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val noteKey: String = "",
    val noteType: String = "GENERAL",
    val title: String = "",
    val body: String = "",
    val tags: String = "",
    val usfmCode: String = "",
    val bookName: String = "",
    val chapterNumber: Int = 0,
    val verseNumber: Int = 0,
    val deleted: Boolean = false,
    val clientUpdatedAtMs: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "noteKey" to noteKey.take(128),
        "noteType" to noteType.take(32),
        "title" to title.take(200),
        "body" to body.take(20000),
        "tags" to tags.take(300),
        "usfmCode" to usfmCode.take(8),
        "bookName" to bookName.take(64),
        "chapterNumber" to chapterNumber.coerceIn(0, 200),
        "verseNumber" to verseNumber.coerceIn(0, 200),
        "deleted" to deleted,
        "clientUpdatedAtMs" to clientUpdatedAtMs.coerceAtLeast(0L),
        "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SyncedPlanProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val planId: String = "",
    val dayNumber: Int = 1,
    val completed: Boolean = true,
    val clientUpdatedAtMs: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "planId" to planId.take(100),
        "dayNumber" to dayNumber.coerceIn(1, 1000),
        "completed" to completed,
        "clientUpdatedAtMs" to clientUpdatedAtMs.coerceAtLeast(0L),
        "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
