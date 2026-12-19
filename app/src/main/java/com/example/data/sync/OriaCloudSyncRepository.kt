package com.example.data.sync

import android.content.Context
import com.example.R
import com.example.data.local.BookmarkEntity
import com.example.data.local.HighlightEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.repository.OriaRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Optional bidirectional Firestore cloud sync repository with deterministic
 * Last-Write-Wins conflict resolution (`clientUpdatedAtMs`).
 *
 * Strictly gated behind Google Sign-In; offline Bible reading and local Room data
 * always remain fully functional even when signed out or offline.
 * Private Keystore-protected prayer journals stay on-device and are never uploaded.
 */
class OriaCloudSyncRepository(
    private val context: Context,
    private val localRepository: OriaRepository
) {
    private val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("Sign in with Google to use optional Cloud Sync.")

    suspend fun syncNow(): Result<CloudSyncSummary> = withContext(Dispatchers.IO) {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return@withContext Result.failure(e)
        }

        var pushed = 0
        var pulled = 0
        var conflicts = 0

        try {
            val userRef = firestore.collection("users").document(uid)

            // 1. Bookmarks
            val bmCol = userRef.collection("bookmarks")
            val remoteBmSnap = bmCol.get().await()
            val remoteBms = remoteBmSnap.documents.mapNotNull { it.toObject(SyncedBookmarkDoc::class.java) }
                .associateBy { it.verseId }
            val localBms = localRepository.getAllBookmarksNow().associateBy { it.verseId }
            for ((verseId, local) in localBms) {
                val remote = remoteBms[verseId]
                val docId = sanitizeFirestoreDocId(verseId)
                when {
                    remote == null || resolveLastWriteWins(local.createdAt, remote.clientUpdatedAtMs) == SyncWinner.LOCAL -> {
                        val doc = SyncedBookmarkDoc(
                            userId = uid, verseId = local.verseId, translationCode = local.translationCode,
                            usfmCode = local.usfmCode, bookName = local.bookName,
                            chapterNumber = local.chapterNumber, verseNumber = local.verseNumber,
                            verseText = local.verseText, label = local.label, description = local.description,
                            deleted = false, clientUpdatedAtMs = local.createdAt, createdAt = remote?.createdAt
                        )
                        bmCol.document(docId).set(doc.toCreateMap(), SetOptions.merge()).await()
                        pushed++
                        if (remote != null) conflicts++
                    }
                    resolveLastWriteWins(local.createdAt, remote.clientUpdatedAtMs) == SyncWinner.REMOTE && !remote.deleted -> {
                        localRepository.upsertSyncedBookmark(
                            BookmarkEntity(
                                verseId = remote.verseId, translationCode = remote.translationCode,
                                bookId = "${remote.translationCode}_${remote.usfmCode}",
                                usfmCode = remote.usfmCode, bookName = remote.bookName,
                                chapterNumber = remote.chapterNumber, verseNumber = remote.verseNumber,
                                verseText = remote.verseText, label = remote.label,
                                description = remote.description, createdAt = remote.clientUpdatedAtMs
                            )
                        )
                        pulled++
                        conflicts++
                    }
                }
            }
            for ((verseId, remote) in remoteBms) {
                if (verseId !in localBms && !remote.deleted) {
                    localRepository.upsertSyncedBookmark(
                        BookmarkEntity(
                            verseId = remote.verseId, translationCode = remote.translationCode,
                            bookId = "${remote.translationCode}_${remote.usfmCode}",
                            usfmCode = remote.usfmCode, bookName = remote.bookName,
                            chapterNumber = remote.chapterNumber, verseNumber = remote.verseNumber,
                            verseText = remote.verseText, label = remote.label,
                            description = remote.description, createdAt = remote.clientUpdatedAtMs
                        )
                    )
                    pulled++
                }
            }

            // 2. Highlights
            val hlCol = userRef.collection("highlights")
            val remoteHlSnap = hlCol.get().await()
            val remoteHls = remoteHlSnap.documents.mapNotNull { it.toObject(SyncedHighlightDoc::class.java) }
                .associateBy { it.verseId }
            val localHls = localRepository.getAllHighlightsNow().associateBy { it.verseId }
            for ((verseId, local) in localHls) {
                val remote = remoteHls[verseId]
                val docId = sanitizeFirestoreDocId(verseId)
                when {
                    remote == null || resolveLastWriteWins(local.createdAt, remote.clientUpdatedAtMs) == SyncWinner.LOCAL -> {
                        val doc = SyncedHighlightDoc(
                            userId = uid, verseId = local.verseId, translationCode = local.translationCode,
                            usfmCode = local.usfmCode, bookName = local.bookName,
                            chapterNumber = local.chapterNumber, verseNumber = local.verseNumber,
                            verseText = local.verseText, colorKey = local.colorKey,
                            deleted = false, clientUpdatedAtMs = local.createdAt, createdAt = remote?.createdAt
                        )
                        hlCol.document(docId).set(doc.toCreateMap(), SetOptions.merge()).await()
                        pushed++
                        if (remote != null) conflicts++
                    }
                    resolveLastWriteWins(local.createdAt, remote.clientUpdatedAtMs) == SyncWinner.REMOTE && !remote.deleted -> {
                        localRepository.upsertSyncedHighlight(
                            HighlightEntity(
                                verseId = remote.verseId, translationCode = remote.translationCode,
                                bookId = "${remote.translationCode}_${remote.usfmCode}",
                                usfmCode = remote.usfmCode, bookName = remote.bookName,
                                chapterNumber = remote.chapterNumber, verseNumber = remote.verseNumber,
                                verseText = remote.verseText, colorKey = remote.colorKey,
                                createdAt = remote.clientUpdatedAtMs
                            )
                        )
                        pulled++
                        conflicts++
                    }
                }
            }
            for ((verseId, remote) in remoteHls) {
                if (verseId !in localHls && !remote.deleted) {
                    localRepository.upsertSyncedHighlight(
                        HighlightEntity(
                            verseId = remote.verseId, translationCode = remote.translationCode,
                            bookId = "${remote.translationCode}_${remote.usfmCode}",
                            usfmCode = remote.usfmCode, bookName = remote.bookName,
                            chapterNumber = remote.chapterNumber, verseNumber = remote.verseNumber,
                            verseText = remote.verseText, colorKey = remote.colorKey,
                            createdAt = remote.clientUpdatedAtMs
                        )
                    )
                    pulled++
                }
            }

            // 3. Study Notes (Last-Write-Wins on updatedAt)
            val noteCol = userRef.collection("notes")
            val remoteNoteSnap = noteCol.get().await()
            val remoteNotes = remoteNoteSnap.documents.mapNotNull { it.toObject(SyncedNoteDoc::class.java) }
                .associateBy { it.noteKey }
            val localNotes = localRepository.getAllNotesNow()
                .associateBy { sanitizeFirestoreDocId("${it.title.lowercase()}_${it.createdAt}") }
            for ((noteKey, local) in localNotes) {
                val remote = remoteNotes[noteKey]
                when {
                    remote == null || resolveLastWriteWins(local.updatedAt, remote.clientUpdatedAtMs) == SyncWinner.LOCAL -> {
                        val doc = SyncedNoteDoc(
                            userId = uid, noteKey = noteKey, noteType = local.noteType,
                            title = local.title, body = local.body, tags = local.tags,
                            usfmCode = local.usfmCode.orEmpty(), bookName = local.bookName.orEmpty(),
                            chapterNumber = local.chapterNumber ?: 0, verseNumber = local.verseNumber ?: 0,
                            deleted = false, clientUpdatedAtMs = local.updatedAt, createdAt = remote?.createdAt
                        )
                        noteCol.document(noteKey).set(doc.toCreateMap(), SetOptions.merge()).await()
                        pushed++
                        if (remote != null) conflicts++
                    }
                    resolveLastWriteWins(local.updatedAt, remote.clientUpdatedAtMs) == SyncWinner.REMOTE && !remote.deleted -> {
                        localRepository.upsertSyncedNote(
                            local.copy(
                                title = remote.title, body = remote.body, tags = remote.tags,
                                noteType = remote.noteType, updatedAt = remote.clientUpdatedAtMs
                            )
                        )
                        pulled++
                        conflicts++
                    }
                }
            }
            for ((noteKey, remote) in remoteNotes) {
                if (noteKey !in localNotes && !remote.deleted) {
                    localRepository.upsertSyncedNote(
                        NoteEntity(
                            noteType = remote.noteType, title = remote.title, body = remote.body,
                            tags = remote.tags,
                            usfmCode = remote.usfmCode.takeIf { it.isNotBlank() },
                            bookName = remote.bookName.takeIf { it.isNotBlank() },
                            chapterNumber = remote.chapterNumber.takeIf { it > 0 },
                            verseNumber = remote.verseNumber.takeIf { it > 0 },
                            createdAt = remote.clientUpdatedAtMs, updatedAt = remote.clientUpdatedAtMs
                        )
                    )
                    pulled++
                }
            }

            // 4. Reading Plan Progress
            val progCol = userRef.collection("plan_progress")
            val remoteProgSnap = progCol.get().await()
            val remoteProg = remoteProgSnap.documents.mapNotNull { it.toObject(SyncedPlanProgressDoc::class.java) }
                .associateBy { "${it.planId}_${it.dayNumber}" }
            val localProg = localRepository.getAllReadingProgressNow().associateBy { "${it.planId}_${it.dayNumber}" }
            for ((key, local) in localProg) {
                val remote = remoteProg[key]
                val docId = sanitizeFirestoreDocId(key)
                if (remote == null || resolveLastWriteWins(local.completedAt, remote.clientUpdatedAtMs) == SyncWinner.LOCAL) {
                    val doc = SyncedPlanProgressDoc(
                        userId = uid, planId = local.planId, dayNumber = local.dayNumber,
                        completed = local.isCompleted, clientUpdatedAtMs = local.completedAt,
                        createdAt = remote?.createdAt
                    )
                    progCol.document(docId).set(doc.toCreateMap(), SetOptions.merge()).await()
                    pushed++
                }
            }
            for ((key, remote) in remoteProg) {
                if (key !in localProg && remote.completed) {
                    localRepository.upsertSyncedProgress(
                        ReadingProgressEntity(
                            id = "${remote.planId}_${remote.dayNumber}",
                            planId = remote.planId, dayNumber = remote.dayNumber,
                            isCompleted = true, completedAt = remote.clientUpdatedAtMs
                        )
                    )
                    pulled++
                }
            }

            Result.success(CloudSyncSummary(pushed, pulled, conflicts, System.currentTimeMillis()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, SyncOperationType.LIST, "users/$uid")
            Result.failure(e)
        }
    }
}
