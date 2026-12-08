package com.challengeme.app.domain.repository

import com.challengeme.app.core.common.Result
import com.challengeme.app.domain.model.HistoryItem
import com.challengeme.app.domain.model.JournalEntry
import com.challengeme.app.domain.model.LocalDataExport
import com.challengeme.app.domain.model.SavedChallengeItem
import com.challengeme.app.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow

interface LibraryRepository {
    fun observeHistory(userId: String): Flow<List<HistoryItem>>

    fun observeSavedChallenges(userId: String): Flow<List<SavedChallengeItem>>

    fun observeJournal(userId: String): Flow<List<JournalEntry>>

    suspend fun unsaveChallenge(userId: String, challengeId: String): Result<Unit>

    fun observeSyncStatus(userId: String): Flow<SyncStatus>

    suspend fun requestSync(userId: String): Result<SyncStatus>

    suspend fun exportLocalData(userId: String): Result<LocalDataExport>

    suspend fun clearUserData(userId: String): Result<Unit>
}
