package com.challengeme.app.domain.repository

import com.challengeme.app.core.common.Result
import com.challengeme.app.domain.model.AchievementStatus
import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.ChallengeAssignment
import com.challengeme.app.domain.model.RewardSummary
import com.challengeme.app.domain.model.UserProgress
import com.challengeme.app.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    suspend fun ensureReady()

    fun observeProgress(userId: String): Flow<UserProgress>

    fun observeAchievements(userId: String): Flow<List<AchievementStatus>>

    fun observeStats(userId: String): Flow<UserStats>

    /**
     * Idempotent reward application for a completed assignment.
     * Safe to call more than once for the same assignment.
     */
    suspend fun recordChallengeCompletion(
        assignment: ChallengeAssignment,
        challenge: Challenge,
    ): Result<RewardSummary>
}
