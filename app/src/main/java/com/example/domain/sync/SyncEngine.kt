package com.example.domain.sync

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SyncMode {
    LOCAL_ONLY,
    READY_FOR_CLOUD
}

data class SyncStatus(
    val mode: SyncMode = SyncMode.LOCAL_ONLY,
    val isConnected: Boolean = false,
    val lastSyncedAt: Long? = null,
    val summary: String = "Offline-first local SQLite active"
)

/**
 * Synchronization boundary prepared for optional future cloud backup/restore
 * without making Scripture reading or study tools dependent on a remote server.
 */
interface SyncEngine {
    val status: StateFlow<SyncStatus>
    suspend fun requestManualSync(): SyncResult
}

sealed interface SyncResult {
    data class LocalOnlyInfo(val message: String) : SyncResult
    data object Completed : SyncResult
    data class Failed(val reason: String) : SyncResult
}

class LocalOnlySyncEngine : SyncEngine {
    private val _status = MutableStateFlow(
        SyncStatus(
            mode = SyncMode.LOCAL_ONLY,
            isConnected = false,
            lastSyncedAt = null,
            summary = "Offline-first · All Scripture and study data live locally on this device."
        )
    )
    override val status: StateFlow<SyncStatus> = _status.asStateFlow()

    override suspend fun requestManualSync(): SyncResult = SyncResult.LocalOnlyInfo(
        "Cloud sync is optional and not enabled yet. Your bookmarks, notes, highlights, and reading progress are safely stored in local SQLite."
    )
}
