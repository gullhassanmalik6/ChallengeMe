package com.challengeme.app.data.repository

import com.challengeme.app.core.common.Result
import com.challengeme.app.domain.model.HistoryItem
import com.challengeme.app.domain.model.JournalEntry
import com.challengeme.app.domain.model.LocalDataExport
import com.challengeme.app.domain.model.SavedChallengeItem
import com.challengeme.app.domain.model.SyncStatus
import com.challengeme.app.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal class InMemoryLibraryRepository : LibraryRepository {
    var clearedUserIds: MutableList<String> = mutableListOf()

    override fun observeHistory(userId: String): Flow<List<HistoryItem>> = flowOf(emptyList())

    override fun observeSavedChallenges(userId: String): Flow<List<SavedChallengeItem>> =
        flowOf(emptyList())

    override fun observeJournal(userId: String): Flow<List<JournalEntry>> = flowOf(emptyList())

    override suspend fun unsaveChallenge(userId: String, challengeId: String): Result<Unit> =
        Result.success(Unit)

    override fun observeSyncStatus(userId: String): Flow<SyncStatus> = flowOf(SyncStatus())

    override suspend fun requestSync(userId: String): Result<SyncStatus> =
        Result.success(SyncStatus())

    override suspend fun exportLocalData(userId: String): Result<LocalDataExport> =
        Result.success(LocalDataExport("test.txt", "test"))

    override suspend fun clearUserData(userId: String): Result<Unit> {
        clearedUserIds += userId
        return Result.success(Unit)
    }
}
