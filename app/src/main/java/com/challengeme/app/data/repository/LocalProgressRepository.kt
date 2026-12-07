package com.challengeme.app.data.repository

import com.challengeme.app.core.common.Result
import com.challengeme.app.data.local.dao.AchievementDao
import com.challengeme.app.data.local.dao.ChallengeAssignmentDao
import com.challengeme.app.data.local.dao.UserAchievementDao
import com.challengeme.app.data.local.dao.UserProgressDao
import com.challengeme.app.data.local.dao.XpTransactionDao
import com.challengeme.app.data.local.database.ProgressSeed
import com.challengeme.app.data.local.entity.AchievementEntity
import com.challengeme.app.data.local.entity.UserAchievementEntity
import com.challengeme.app.data.local.entity.UserProgressEntity
import com.challengeme.app.data.local.entity.XpTransactionEntity
import com.challengeme.app.domain.model.AchievementDefinition
import com.challengeme.app.domain.model.AchievementKind
import com.challengeme.app.domain.model.AchievementStatus
import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.ChallengeAssignment
import com.challengeme.app.domain.model.RewardSummary
import com.challengeme.app.domain.model.StreakState
import com.challengeme.app.domain.model.UserProgress
import com.challengeme.app.domain.model.UserStats
import com.challengeme.app.domain.model.XpReason
import com.challengeme.app.domain.repository.ProgressRepository
import com.challengeme.app.domain.rules.AchievementCatalog
import com.challengeme.app.domain.rules.AchievementEvaluationContext
import com.challengeme.app.domain.rules.AchievementEvaluator
import com.challengeme.app.domain.rules.LevelTable
import com.challengeme.app.domain.rules.StreakRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalProgressRepository @Inject constructor(
    private val xpTransactionDao: XpTransactionDao,
    private val userProgressDao: UserProgressDao,
    private val achievementDao: AchievementDao,
    private val userAchievementDao: UserAchievementDao,
    private val assignmentDao: ChallengeAssignmentDao,
) : ProgressRepository {

    private val seeded = AtomicBoolean(false)

    override suspend fun ensureReady() = ensureSeeded()

    private suspend fun ensureSeeded() {
        if (seeded.get()) return
        if (achievementDao.count() == 0) {
            achievementDao.upsertAll(ProgressSeed.achievements)
        }
        seeded.set(true)
    }

    override fun observeProgress(userId: String): Flow<UserProgress> =
        userProgressDao.observe(userId).map { entity -> toUserProgress(userId, entity) }

    override fun observeAchievements(userId: String): Flow<List<AchievementStatus>> =
        combine(
            achievementDao.observeAll(),
            userAchievementDao.observeForUser(userId),
        ) { definitions, unlocked ->
            val unlockedMap = unlocked.associateBy { it.achievementId }
            definitions
                .map { entity ->
                    val unlock = unlockedMap[entity.id]
                    AchievementStatus(
                        definition = entity.toDefinition(),
                        unlocked = unlock != null,
                        unlockedAtEpochMs = unlock?.unlockedAtEpochMs,
                    )
                }
                .filter { status -> status.unlocked || !status.definition.isHidden }
                .sortedWith(
                    compareByDescending<AchievementStatus> { it.unlocked }
                        .thenBy { it.definition.title },
                )
        }

    override fun observeStats(userId: String): Flow<UserStats> =
        combine(
            userProgressDao.observe(userId),
            assignmentDao.observeCompletedCount(userId),
            assignmentDao.observeCategoriesExploredCount(userId),
            userAchievementDao.observeCount(userId),
        ) { progressEntity, completedCount, categoriesExplored, unlockedCount ->
            val progress = toUserProgress(userId, progressEntity)
            UserStats(
                totalXp = progress.totalXp,
                level = progress.level,
                completedChallenges = completedCount,
                categoriesExplored = categoriesExplored,
                currentStreak = progress.streak.current,
                longestStreak = progress.streak.longest,
                unlockedAchievements = unlockedCount,
                totalAchievements = AchievementCatalog.definitions.size,
            )
        }

    override suspend fun recordChallengeCompletion(
        assignment: ChallengeAssignment,
        challenge: Challenge,
    ): Result<RewardSummary> {
        ensureSeeded()
        val userId = assignment.userId
        val completionKey = "completion:${assignment.id}"
        if (xpTransactionDao.exists(completionKey)) {
            val progress = toUserProgress(userId, userProgressDao.get(userId))
            return Result.success(
                RewardSummary(
                    baseXp = 0,
                    bonusXp = 0,
                    totalXp = 0,
                    newLevel = progress.level,
                    streak = progress.streak,
                    newlyUnlockedAchievements = emptyList(),
                ),
            )
        }

        val now = Instant.now().toEpochMilli()
        val existing = userProgressDao.get(userId)
        val streakBefore = StreakState(
            current = existing?.currentStreak ?: 0,
            longest = existing?.longestStreak ?: 0,
            lastCompletedLocalDate = existing?.lastCompletedLocalDate,
            protectionTokens = existing?.protectionTokens ?: 0,
        )
        val streakAfter = StreakRules.applyCompletion(streakBefore, assignment.localDate)

        val baseXp = challenge.xpReward
        var bonusXp = 0
        val pendingTransactions = mutableListOf<XpTransactionEntity>()

        pendingTransactions += xp(
            userId = userId,
            amount = baseXp,
            reason = XpReason.CHALLENGE_COMPLETION,
            key = completionKey,
            assignmentId = assignment.id,
            now = now,
        )

        // Assignment is already marked COMPLETED before this is called.
        if (assignmentDao.completedCount(userId) == 1) {
            bonusXp += FIRST_CHALLENGE_BONUS
            pendingTransactions += xp(
                userId = userId,
                amount = FIRST_CHALLENGE_BONUS,
                reason = XpReason.FIRST_CHALLENGE_BONUS,
                key = "first_challenge:$userId",
                assignmentId = assignment.id,
                now = now,
            )
        }

        if (assignmentDao.completedCountInCategory(userId, challenge.categoryId) == 1) {
            bonusXp += FIRST_CATEGORY_BONUS
            pendingTransactions += xp(
                userId = userId,
                amount = FIRST_CATEGORY_BONUS,
                reason = XpReason.FIRST_CATEGORY_BONUS,
                key = "first_category:$userId:${challenge.categoryId}",
                assignmentId = assignment.id,
                now = now,
            )
        }

        if (streakBefore.current < 7 && streakAfter.current >= 7) {
            bonusXp += STREAK_7_BONUS
            pendingTransactions += xp(
                userId = userId,
                amount = STREAK_7_BONUS,
                reason = XpReason.STREAK_7_BONUS,
                key = "streak_bonus:$userId:7",
                assignmentId = assignment.id,
                now = now,
            )
        }
        if (streakBefore.current < 30 && streakAfter.current >= 30) {
            bonusXp += STREAK_30_BONUS
            pendingTransactions += xp(
                userId = userId,
                amount = STREAK_30_BONUS,
                reason = XpReason.STREAK_30_BONUS,
                key = "streak_bonus:$userId:30",
                assignmentId = assignment.id,
                now = now,
            )
        }

        var awarded = 0
        pendingTransactions.forEach { tx ->
            val inserted = xpTransactionDao.insertIgnore(tx)
            if (inserted != -1L) {
                awarded += tx.amount
            }
        }

        val totalXp = xpTransactionDao.totalXp(userId)
        val level = LevelTable.resolve(totalXp)
        userProgressDao.upsert(
            UserProgressEntity(
                userId = userId,
                totalXp = totalXp,
                currentStreak = streakAfter.current,
                longestStreak = streakAfter.longest,
                lastCompletedLocalDate = streakAfter.lastCompletedLocalDate,
                protectionTokens = streakAfter.protectionTokens,
            ),
        )

        val categoryRows = assignmentDao.completedCategoryIdRows(userId)
        val byCategory = categoryRows.groupingBy { it }.eachCount()
        val unlockedIds = userAchievementDao.unlockedIds(userId).toSet()
        val newlyUnlocked = AchievementEvaluator.newlyUnlocked(
            context = AchievementEvaluationContext(
                completedCount = assignmentDao.completedCount(userId),
                currentStreak = streakAfter.current,
                longestStreak = streakAfter.longest,
                categoriesExplored = byCategory.keys.size,
                completedByCategory = byCategory,
                level = level.level,
                alreadyUnlockedIds = unlockedIds,
            ),
        )
        newlyUnlocked.forEach { definition ->
            userAchievementDao.insertIgnore(
                UserAchievementEntity(
                    userId = userId,
                    achievementId = definition.id,
                    unlockedAtEpochMs = now,
                ),
            )
        }

        return Result.success(
            RewardSummary(
                baseXp = baseXp,
                bonusXp = bonusXp,
                totalXp = awarded,
                newLevel = level,
                streak = streakAfter,
                newlyUnlockedAchievements = newlyUnlocked,
            ),
        )
    }

    private fun toUserProgress(userId: String, entity: UserProgressEntity?): UserProgress {
        val totalXp = entity?.totalXp ?: 0
        return UserProgress(
            userId = userId,
            totalXp = totalXp,
            level = LevelTable.resolve(totalXp),
            streak = StreakState(
                current = entity?.currentStreak ?: 0,
                longest = entity?.longestStreak ?: 0,
                lastCompletedLocalDate = entity?.lastCompletedLocalDate,
                protectionTokens = entity?.protectionTokens ?: 0,
            ),
        )
    }

    private fun xp(
        userId: String,
        amount: Int,
        reason: XpReason,
        key: String,
        assignmentId: String?,
        now: Long,
    ) = XpTransactionEntity(
        id = UUID.randomUUID().toString(),
        userId = userId,
        amount = amount,
        reason = reason.name,
        idempotencyKey = key,
        assignmentId = assignmentId,
        createdAtEpochMs = now,
        provisional = true,
    )

    private fun AchievementEntity.toDefinition() = AchievementDefinition(
        id = id,
        title = title,
        description = description,
        kind = AchievementKind.valueOf(kind),
        threshold = threshold,
        categoryId = categoryId,
        isHidden = isHidden,
    )

    private companion object {
        const val FIRST_CHALLENGE_BONUS = 25
        const val FIRST_CATEGORY_BONUS = 10
        const val STREAK_7_BONUS = 50
        const val STREAK_30_BONUS = 200
    }
}
