package com.challengeme.app.data.repository

import com.challengeme.app.core.common.AppError
import com.challengeme.app.core.common.Result
import com.challengeme.app.data.local.dao.CategoryDao
import com.challengeme.app.data.local.dao.ChallengeAssignmentDao
import com.challengeme.app.data.local.dao.ChallengeDao
import com.challengeme.app.data.local.dao.ChallengeFeedbackDao
import com.challengeme.app.data.local.dao.SavedChallengeDao
import com.challengeme.app.data.local.database.ChallengeCatalogSeed
import com.challengeme.app.data.local.entity.SavedChallengeEntity
import com.challengeme.app.data.mapper.toDomain
import com.challengeme.app.data.mapper.toEntity
import com.challengeme.app.domain.model.AssignmentSource
import com.challengeme.app.domain.model.Category
import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.ChallengeAssignment
import com.challengeme.app.domain.model.ChallengeFeedback
import com.challengeme.app.domain.model.ChallengeStatus
import com.challengeme.app.domain.model.DailyChallenge
import com.challengeme.app.domain.model.UserPreferences
import com.challengeme.app.domain.repository.ChallengeFilters
import com.challengeme.app.domain.repository.ChallengeRepository
import com.challengeme.app.domain.repository.ProgressRepository
import com.challengeme.app.domain.rules.ChallengeStateMachine
import com.challengeme.app.domain.rules.DailyChallengeSelector
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalChallengeRepository @Inject constructor(
    private val categoryDao: CategoryDao,
    private val challengeDao: ChallengeDao,
    private val assignmentDao: ChallengeAssignmentDao,
    private val feedbackDao: ChallengeFeedbackDao,
    private val savedChallengeDao: SavedChallengeDao,
    private val progressRepository: ProgressRepository,
) : ChallengeRepository {

    private val seeded = AtomicBoolean(false)

    private suspend fun ensureSeeded() {
        if (seeded.get()) return
        // Upsert unconditionally (once per process) so catalog additions and
        // corrections shipped in app updates reach existing installs.
        categoryDao.upsertAll(ChallengeCatalogSeed.categories)
        challengeDao.upsertAll(ChallengeCatalogSeed.challenges)
        seeded.set(true)
    }

    override fun observeDailyChallenge(userId: String): Flow<DailyChallenge?> {
        val today = today()
        return combine(
            assignmentDao.observePrimaryDaily(userId, today),
            challengeDao.observeActive(),
            categoryDao.observeAll(),
        ) { assignmentEntity, challenges, categories ->
            val assignment = assignmentEntity?.toDomain() ?: return@combine null
            val challenge = challenges.firstOrNull { it.id == assignment.challengeId }?.toDomain()
                ?: return@combine null
            val category = categories.firstOrNull { it.id == challenge.categoryId }?.toDomain()
            DailyChallenge(
                assignment = assignment,
                challenge = challenge,
                category = category,
                replacementsRemaining = (MAX_REPLACEMENTS - assignment.replacementsUsed).coerceAtLeast(0),
            )
        }
    }

    override suspend fun ensureDailyChallenge(
        userId: String,
        preferences: UserPreferences,
    ): Result<DailyChallenge> {
        ensureSeeded()
        val today = today()
        assignmentDao.getPrimaryDaily(userId, today)?.let { existing ->
            return loadDaily(existing.id)
        }

        val selected = selectChallenge(
            userId,
            preferences,
            seed = LocalDate.now(ZoneId.systemDefault()).toEpochDay(),
        ) ?: return Result.error(AppError.Validation(MESSAGE_NO_ELIGIBLE_CHALLENGE))

        val now = Instant.now().toEpochMilli()
        val assignment = ChallengeAssignment(
            id = UUID.randomUUID().toString(),
            userId = userId,
            challengeId = selected.id,
            localDate = today,
            status = ChallengeStatus.ASSIGNED,
            isPrimaryDaily = true,
            source = AssignmentSource.DAILY,
            replacementsUsed = 0,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        assignmentDao.insert(assignment.toEntity())
        return loadDaily(assignment.id)
    }

    override suspend fun getAssignment(
        assignmentId: String,
    ): Result<Pair<ChallengeAssignment, Challenge>> {
        ensureSeeded()
        val assignment = assignmentDao.getById(assignmentId)?.toDomain()
            ?: return Result.error(AppError.NotFound)
        val challenge = challengeDao.getById(assignment.challengeId)?.toDomain()
            ?: return Result.error(AppError.NotFound)
        return Result.success(assignment to challenge)
    }

    override suspend fun accept(assignmentId: String): Result<ChallengeAssignment> =
        transition(assignmentId, ChallengeStatus.ACCEPTED)

    override suspend fun start(assignmentId: String): Result<ChallengeAssignment> =
        transition(assignmentId, ChallengeStatus.IN_PROGRESS)

    override suspend fun skipOrReplace(
        assignmentId: String,
        preferences: UserPreferences,
    ): Result<DailyChallenge> {
        ensureSeeded()
        val current = assignmentDao.getById(assignmentId)?.toDomain()
            ?: return Result.error(AppError.NotFound)
        if (!current.isPrimaryDaily) {
            return Result.error(AppError.Validation(MESSAGE_NOT_DAILY))
        }
        if (current.replacementsUsed >= MAX_REPLACEMENTS) {
            return Result.error(AppError.Validation(MESSAGE_NO_REPLACEMENTS))
        }
        if (!ChallengeStateMachine.canTransition(current.status, ChallengeStatus.SKIPPED)) {
            return Result.error(AppError.Validation(MESSAGE_INVALID_STATE))
        }

        val now = Instant.now().toEpochMilli()
        val replacement = selectChallenge(
            userId = current.userId,
            preferences = preferences,
            excludeIds = setOf(current.challengeId),
            seed = System.nanoTime(),
        ) ?: return Result.error(AppError.Validation(MESSAGE_NO_ELIGIBLE_CHALLENGE))

        assignmentDao.update(
            current.copy(
                status = ChallengeStatus.SKIPPED,
                isPrimaryDaily = false,
                updatedAtEpochMs = now,
            ).toEntity(),
        )

        val newAssignment = ChallengeAssignment(
            id = UUID.randomUUID().toString(),
            userId = current.userId,
            challengeId = replacement.id,
            localDate = current.localDate,
            status = ChallengeStatus.ASSIGNED,
            isPrimaryDaily = true,
            source = AssignmentSource.REPLACEMENT,
            replacementsUsed = current.replacementsUsed + 1,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        assignmentDao.insert(newAssignment.toEntity())
        return loadDaily(newAssignment.id)
    }

    override suspend fun abandon(assignmentId: String): Result<ChallengeAssignment> =
        transition(assignmentId, ChallengeStatus.ABANDONED)

    override suspend fun complete(
        assignmentId: String,
        completionNote: String?,
    ): Result<ChallengeAssignment> {
        ensureSeeded()
        val current = assignmentDao.getById(assignmentId)?.toDomain()
            ?: return Result.error(AppError.NotFound)
        if (current.status == ChallengeStatus.COMPLETED) {
            return Result.success(current)
        }

        var working = current
        if (ChallengeStateMachine.canTransition(working.status, ChallengeStatus.ACCEPTED)) {
            working = working.copy(
                status = ChallengeStatus.ACCEPTED,
                updatedAtEpochMs = Instant.now().toEpochMilli(),
            )
            assignmentDao.update(working.toEntity())
        }
        if (ChallengeStateMachine.canTransition(working.status, ChallengeStatus.IN_PROGRESS)) {
            working = working.copy(
                status = ChallengeStatus.IN_PROGRESS,
                updatedAtEpochMs = Instant.now().toEpochMilli(),
            )
            assignmentDao.update(working.toEntity())
        }
        if (!ChallengeStateMachine.canTransition(working.status, ChallengeStatus.COMPLETED)) {
            return Result.error(AppError.Validation(MESSAGE_INVALID_STATE))
        }

        val challenge = challengeDao.getById(working.challengeId)?.toDomain()
            ?: return Result.error(AppError.NotFound)
        val now = Instant.now().toEpochMilli()
        val completed = working.copy(
            status = ChallengeStatus.COMPLETED,
            updatedAtEpochMs = now,
            completedAtEpochMs = now,
            xpAwarded = challenge.xpReward,
            completionNote = completionNote,
        )
        assignmentDao.update(completed.toEntity())
        val reward = progressRepository.recordChallengeCompletion(completed, challenge)
        val awarded = when (reward) {
            is Result.Success -> reward.data.totalXp.takeIf { it > 0 } ?: challenge.xpReward
            is Result.Error -> challenge.xpReward
        }
        val withXp = completed.copy(xpAwarded = awarded)
        if (withXp.xpAwarded != completed.xpAwarded) {
            assignmentDao.update(withXp.toEntity())
        }
        return Result.success(withXp)
    }

    override suspend fun submitFeedback(feedback: ChallengeFeedback): Result<Unit> {
        return try {
            feedbackDao.insert(feedback.toEntity())
            Result.success(Unit)
        } catch (_: Exception) {
            Result.error(AppError.Validation(MESSAGE_FEEDBACK_EXISTS))
        }
    }

    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeDiscoverableChallenges(filters: ChallengeFilters): Flow<List<Challenge>> =
        challengeDao.observeFiltered(
            categoryId = filters.categoryId,
            maxMinutes = filters.maxMinutes,
            difficulty = filters.difficultyName,
            query = filters.query?.trim().orEmpty().ifBlank { null },
        ).map { list -> list.map { it.toDomain() } }

    override suspend fun assignFromDiscovery(
        userId: String,
        challengeId: String,
    ): Result<ChallengeAssignment> {
        ensureSeeded()
        challengeDao.getById(challengeId) ?: return Result.error(AppError.NotFound)
        val now = Instant.now().toEpochMilli()
        val assignment = ChallengeAssignment(
            id = UUID.randomUUID().toString(),
            userId = userId,
            challengeId = challengeId,
            localDate = today(),
            status = ChallengeStatus.ASSIGNED,
            isPrimaryDaily = false,
            source = AssignmentSource.DISCOVERY,
            replacementsUsed = 0,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        assignmentDao.insert(assignment.toEntity())
        return Result.success(assignment)
    }

    override suspend fun revealMystery(
        userId: String,
        availableMinutes: Int,
        preferences: UserPreferences,
    ): Result<Pair<ChallengeAssignment, Challenge>> {
        ensureSeeded()
        val selected = selectChallenge(
            userId = userId,
            preferences = preferences,
            availableMinutesOverride = availableMinutes,
            seed = System.nanoTime(),
        ) ?: return Result.error(AppError.Validation(MESSAGE_NO_ELIGIBLE_CHALLENGE))

        val now = Instant.now().toEpochMilli()
        val assignment = ChallengeAssignment(
            id = UUID.randomUUID().toString(),
            userId = userId,
            challengeId = selected.id,
            localDate = today(),
            status = ChallengeStatus.ASSIGNED,
            isPrimaryDaily = false,
            source = AssignmentSource.MYSTERY,
            replacementsUsed = 0,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        assignmentDao.insert(assignment.toEntity())
        return Result.success(assignment to selected)
    }

    override suspend fun saveChallenge(userId: String, challengeId: String): Result<Unit> {
        savedChallengeDao.upsert(
            SavedChallengeEntity(
                userId = userId,
                challengeId = challengeId,
                savedAtEpochMs = Instant.now().toEpochMilli(),
            ),
        )
        return Result.success(Unit)
    }

    override suspend fun unsaveChallenge(userId: String, challengeId: String): Result<Unit> {
        savedChallengeDao.delete(userId, challengeId)
        return Result.success(Unit)
    }

    override fun observeSavedChallengeIds(userId: String): Flow<Set<String>> =
        savedChallengeDao.observeSavedIds(userId).map { it.toSet() }

    private suspend fun transition(
        assignmentId: String,
        to: ChallengeStatus,
    ): Result<ChallengeAssignment> {
        val current = assignmentDao.getById(assignmentId)?.toDomain()
            ?: return Result.error(AppError.NotFound)
        if (!ChallengeStateMachine.canTransition(current.status, to)) {
            return Result.error(AppError.Validation(MESSAGE_INVALID_STATE))
        }
        val updated = current.copy(
            status = to,
            updatedAtEpochMs = Instant.now().toEpochMilli(),
        )
        assignmentDao.update(updated.toEntity())
        return Result.success(updated)
    }

    private suspend fun loadDaily(assignmentId: String): Result<DailyChallenge> {
        val assignment = assignmentDao.getById(assignmentId)?.toDomain()
            ?: return Result.error(AppError.NotFound)
        val challenge = challengeDao.getById(assignment.challengeId)?.toDomain()
            ?: return Result.error(AppError.NotFound)
        val category = categoryDao.getById(challenge.categoryId)?.toDomain()
        return Result.success(
            DailyChallenge(
                assignment = assignment,
                challenge = challenge,
                category = category,
                replacementsRemaining = (MAX_REPLACEMENTS - assignment.replacementsUsed).coerceAtLeast(0),
            ),
        )
    }

    private suspend fun selectChallenge(
        userId: String,
        preferences: UserPreferences,
        excludeIds: Set<String> = emptySet(),
        availableMinutesOverride: Int? = null,
        seed: Long = 0L,
    ): Challenge? {
        val since = Instant.now().minusSeconds(30L * 24L * 60L * 60L).toEpochMilli()
        val recent = assignmentDao.recentCompletedChallengeIds(userId, since).toSet()
        val candidates = challengeDao.getActive().map { it.toDomain() }
        return DailyChallengeSelector.select(
            candidates = candidates,
            preferences = preferences,
            recentCompletedIds = recent,
            excludeIds = excludeIds,
            availableMinutesOverride = availableMinutesOverride,
            seed = seed,
        )
    }

    private fun today(): String = LocalDate.now(ZoneId.systemDefault()).toString()

    private companion object {
        const val MAX_REPLACEMENTS = 3
        const val MESSAGE_NO_ELIGIBLE_CHALLENGE = "no_eligible_challenge"
        const val MESSAGE_INVALID_STATE = "invalid_challenge_state"
        const val MESSAGE_NO_REPLACEMENTS = "no_replacements_left"
        const val MESSAGE_NOT_DAILY = "not_daily_assignment"
        const val MESSAGE_FEEDBACK_EXISTS = "feedback_already_submitted"
    }
}
