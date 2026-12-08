package com.challengeme.app.domain.repository

import com.challengeme.app.core.common.Result
import com.challengeme.app.domain.model.Category
import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.ChallengeAssignment
import com.challengeme.app.domain.model.ChallengeFeedback
import com.challengeme.app.domain.model.DailyChallenge
import com.challengeme.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

data class ChallengeFilters(
    val categoryId: String? = null,
    val maxMinutes: Int? = null,
    val difficultyName: String? = null,
    val query: String? = null,
)

interface ChallengeRepository {
    fun observeDailyChallenge(userId: String): Flow<DailyChallenge?>

    suspend fun ensureDailyChallenge(
        userId: String,
        preferences: UserPreferences,
    ): Result<DailyChallenge>

    suspend fun getAssignment(assignmentId: String): Result<Pair<ChallengeAssignment, Challenge>>

    suspend fun accept(assignmentId: String): Result<ChallengeAssignment>

    suspend fun start(assignmentId: String): Result<ChallengeAssignment>

    suspend fun skipOrReplace(
        assignmentId: String,
        preferences: UserPreferences,
    ): Result<DailyChallenge>

    suspend fun abandon(assignmentId: String): Result<ChallengeAssignment>

    suspend fun complete(
        assignmentId: String,
        completionNote: String? = null,
    ): Result<ChallengeAssignment>

    suspend fun submitFeedback(feedback: ChallengeFeedback): Result<Unit>

    fun observeCategories(): Flow<List<Category>>

    fun observeDiscoverableChallenges(filters: ChallengeFilters): Flow<List<Challenge>>

    suspend fun assignFromDiscovery(
        userId: String,
        challengeId: String,
    ): Result<ChallengeAssignment>

    suspend fun revealMystery(
        userId: String,
        availableMinutes: Int,
        preferences: UserPreferences,
    ): Result<Pair<ChallengeAssignment, Challenge>>

    suspend fun saveChallenge(userId: String, challengeId: String): Result<Unit>

    suspend fun unsaveChallenge(userId: String, challengeId: String): Result<Unit>

    fun observeSavedChallengeIds(userId: String): Flow<Set<String>>
}
