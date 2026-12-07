package com.challengeme.app.data.mapper

import com.challengeme.app.data.local.entity.CategoryEntity
import com.challengeme.app.data.local.entity.ChallengeAssignmentEntity
import com.challengeme.app.data.local.entity.ChallengeEntity
import com.challengeme.app.data.local.entity.ChallengeFeedbackEntity
import com.challengeme.app.domain.model.AssignmentSource
import com.challengeme.app.domain.model.Category
import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.ChallengeAssignment
import com.challengeme.app.domain.model.ChallengeDifficulty
import com.challengeme.app.domain.model.ChallengeFeedback
import com.challengeme.app.domain.model.ChallengeStatus
import com.challengeme.app.domain.model.CompletionMethod

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    description = description,
)

fun ChallengeEntity.toDomain(): Challenge = Challenge(
    id = id,
    title = title,
    description = description,
    instructions = instructions,
    categoryId = categoryId,
    difficulty = ChallengeDifficulty.valueOf(difficulty),
    estimatedMinutes = estimatedMinutes,
    xpReward = xpReward,
    completionMethod = CompletionMethod.valueOf(completionMethod),
    environment = environment,
    cost = cost,
    safetyInfo = safetyInfo,
    minAge = minAge,
    checklistSteps = if (checklistStepsCsv.isBlank()) {
        emptyList()
    } else {
        checklistStepsCsv.split('|')
    },
    isActive = isActive,
)

fun ChallengeAssignmentEntity.toDomain(): ChallengeAssignment = ChallengeAssignment(
    id = id,
    userId = userId,
    challengeId = challengeId,
    localDate = localDate,
    status = ChallengeStatus.valueOf(status),
    isPrimaryDaily = isPrimaryDaily,
    source = AssignmentSource.valueOf(source),
    replacementsUsed = replacementsUsed,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    completedAtEpochMs = completedAtEpochMs,
    xpAwarded = xpAwarded,
    completionNote = completionNote,
)

fun ChallengeAssignment.toEntity(): ChallengeAssignmentEntity = ChallengeAssignmentEntity(
    id = id,
    userId = userId,
    challengeId = challengeId,
    localDate = localDate,
    status = status.name,
    isPrimaryDaily = isPrimaryDaily,
    source = source.name,
    replacementsUsed = replacementsUsed,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    completedAtEpochMs = completedAtEpochMs,
    xpAwarded = xpAwarded,
    completionNote = completionNote,
)

fun ChallengeFeedback.toEntity(): ChallengeFeedbackEntity = ChallengeFeedbackEntity(
    assignmentId = assignmentId,
    enjoymentRating = enjoymentRating,
    difficultyRating = difficultyRating,
    reflection = reflection,
    createdAtEpochMs = createdAtEpochMs,
)
