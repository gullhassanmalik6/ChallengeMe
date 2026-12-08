package com.challengeme.app.data.repository

import com.challengeme.app.core.common.Result
import com.challengeme.app.data.local.dao.ChallengeAssignmentDao
import com.challengeme.app.data.local.dao.ChallengeDao
import com.challengeme.app.data.local.dao.ChallengeFeedbackDao
import com.challengeme.app.data.local.dao.CategoryDao
import com.challengeme.app.data.local.dao.SavedChallengeDao
import com.challengeme.app.data.local.dao.UserAchievementDao
import com.challengeme.app.data.local.dao.UserProgressDao
import com.challengeme.app.data.local.dao.XpTransactionDao
import com.challengeme.app.data.mapper.toDomain
import com.challengeme.app.domain.model.ChallengeFeedback
import com.challengeme.app.domain.model.HistoryItem
import com.challengeme.app.domain.model.JournalEntry
import com.challengeme.app.domain.model.LocalDataExport
import com.challengeme.app.domain.model.SavedChallengeItem
import com.challengeme.app.domain.model.SyncMode
import com.challengeme.app.domain.model.SyncStatus
import com.challengeme.app.domain.repository.LibraryRepository
import com.challengeme.app.domain.rules.JournalAssembler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalLibraryRepository @Inject constructor(
    private val assignmentDao: ChallengeAssignmentDao,
    private val challengeDao: ChallengeDao,
    private val categoryDao: CategoryDao,
    private val savedChallengeDao: SavedChallengeDao,
    private val feedbackDao: ChallengeFeedbackDao,
    private val xpTransactionDao: XpTransactionDao,
    private val userProgressDao: UserProgressDao,
    private val userAchievementDao: UserAchievementDao,
) : LibraryRepository {

    override fun observeHistory(userId: String): Flow<List<HistoryItem>> =
        combine(
            assignmentDao.observeHistory(userId),
            challengeDao.observeActive(),
            categoryDao.observeAll(),
        ) { assignments, challenges, categories ->
            val challengeMap = challenges.associateBy { it.id }
            val categoryMap = categories.associateBy { it.id }
            assignments.mapNotNull { entity ->
                val challenge = challengeMap[entity.challengeId]?.toDomain() ?: return@mapNotNull null
                HistoryItem(
                    assignment = entity.toDomain(),
                    challenge = challenge,
                    category = categoryMap[challenge.categoryId]?.toDomain(),
                )
            }
        }

    override fun observeSavedChallenges(userId: String): Flow<List<SavedChallengeItem>> =
        combine(
            savedChallengeDao.observeAll(userId),
            challengeDao.observeActive(),
            categoryDao.observeAll(),
        ) { saved, challenges, categories ->
            val challengeMap = challenges.associateBy { it.id }
            val categoryMap = categories.associateBy { it.id }
            saved.mapNotNull { entity ->
                val challenge = challengeMap[entity.challengeId]?.toDomain() ?: return@mapNotNull null
                SavedChallengeItem(
                    challenge = challenge,
                    category = categoryMap[challenge.categoryId]?.toDomain(),
                    savedAtEpochMs = entity.savedAtEpochMs,
                )
            }
        }

    override fun observeJournal(userId: String): Flow<List<JournalEntry>> =
        combine(
            assignmentDao.observeCompleted(userId),
            challengeDao.observeActive(),
            feedbackDao.observeForUser(userId),
        ) { assignments, challenges, feedback ->
            JournalAssembler.assemble(
                assignments = assignments.map { it.toDomain() },
                challengesById = challenges.associate { it.id to it.toDomain() },
                feedbackByAssignmentId = feedback.associate { entity ->
                    entity.assignmentId to ChallengeFeedback(
                        assignmentId = entity.assignmentId,
                        enjoymentRating = entity.enjoymentRating,
                        difficultyRating = entity.difficultyRating,
                        reflection = entity.reflection,
                        createdAtEpochMs = entity.createdAtEpochMs,
                    )
                },
            )
        }

    override suspend fun unsaveChallenge(userId: String, challengeId: String): Result<Unit> {
        savedChallengeDao.delete(userId, challengeId)
        return Result.success(Unit)
    }

    override fun observeSyncStatus(userId: String): Flow<SyncStatus> =
        xpTransactionDao.observeProvisionalCount(userId).map { pending ->
            SyncStatus(
                mode = SyncMode.LOCAL_ONLY,
                pendingProvisionalXpCount = pending,
                detailMessage = SYNC_MESSAGE,
            )
        }

    override suspend fun requestSync(userId: String): Result<SyncStatus> {
        val pending = xpTransactionDao.observeProvisionalCount(userId).first()
        return Result.success(
            SyncStatus(
                mode = SyncMode.LOCAL_ONLY,
                pendingProvisionalXpCount = pending,
                detailMessage = SYNC_MESSAGE,
            ),
        )
    }

    override suspend fun exportLocalData(userId: String): Result<LocalDataExport> {
        val history = observeHistory(userId).first()
        val journal = observeJournal(userId).first()
        val saved = observeSavedChallenges(userId).first()
        val xpRows = xpTransactionDao.listForUser(userId)
        val content = buildString {
            appendLine("ChallengeMe local data export")
            appendLine("userId=$userId")
            appendLine()
            appendLine("## History (${history.size})")
            history.forEach { item ->
                appendLine(
                    "- ${item.assignment.localDate} | ${item.challenge.title} | " +
                        "${item.assignment.status} | xp=${item.assignment.xpAwarded ?: 0}",
                )
            }
            appendLine()
            appendLine("## Journal (${journal.size})")
            journal.forEach { entry ->
                appendLine("- ${entry.localDate} | ${entry.challengeTitle} | ${entry.source}")
                appendLine("  ${entry.body}")
            }
            appendLine()
            appendLine("## Saved (${saved.size})")
            saved.forEach { item ->
                appendLine("- ${item.challenge.title}")
            }
            appendLine()
            appendLine("## XP ledger (${xpRows.size})")
            xpRows.forEach { row ->
                appendLine(
                    "- ${row.createdAtEpochMs} | ${row.reason} | ${row.amount} | " +
                        "provisional=${row.provisional}",
                )
            }
        }
        return Result.success(
            LocalDataExport(
                fileName = "challengeme-export-$userId.txt",
                content = content,
            ),
        )
    }

    override suspend fun clearUserData(userId: String): Result<Unit> {
        feedbackDao.deleteForUser(userId)
        assignmentDao.deleteForUser(userId)
        savedChallengeDao.deleteForUser(userId)
        xpTransactionDao.deleteForUser(userId)
        userAchievementDao.deleteForUser(userId)
        userProgressDao.deleteForUser(userId)
        return Result.success(Unit)
    }

    private companion object {
        const val SYNC_MESSAGE =
            "All challenge and progress data is stored on this device. " +
                "Remote sync requires the ChallengeMe backend."
    }
}
