package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.AgeGroup
import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.ChallengeDifficulty
import com.challengeme.app.domain.model.DifficultyPreference
import com.challengeme.app.domain.model.UserPreferences
import kotlin.random.Random

object DailyChallengeSelector {

    fun select(
        candidates: List<Challenge>,
        preferences: UserPreferences,
        recentCompletedIds: Set<String>,
        excludeIds: Set<String> = emptySet(),
        availableMinutesOverride: Int? = null,
        seed: Long = 0L,
    ): Challenge? {
        val minAge = preferences.ageGroup.toMinAge()
        val maxMinutes = availableMinutesOverride ?: preferences.availableDailyMinutes
        val filtered = candidates.filter { challenge ->
            challenge.isActive &&
                challenge.minAge <= minAge &&
                challenge.estimatedMinutes <= maxMinutes &&
                challenge.id !in excludeIds
        }
        if (filtered.isEmpty()) return null

        val preferredDifficulties = preferences.preferredDifficulty.compatibleDifficulties()
        val interestBoost = preferences.interests

        val scored = filtered.map { challenge ->
            var score = 0
            if (challenge.categoryId in interestBoost) score += 30
            if (challenge.difficulty in preferredDifficulties) score += 15
            if (challenge.id !in recentCompletedIds) score += 10 else score -= 40
            if (challenge.estimatedMinutes <= maxMinutes / 2) score += 5
            challenge to score
        }.sortedByDescending { it.second }

        val eligible = scored.filter { it.second >= 0 }.ifEmpty { scored }
        if (eligible.isEmpty()) return null
        // Pick among near-equal top scorers using the caller's seed (the date
        // for the daily challenge) so users do not get the same single
        // top-scored challenge every day.
        val topScore = eligible.maxOf { it.second }
        val nearTop = eligible.filter { it.second >= topScore - SCORE_WINDOW }
        return nearTop[Random(seed).nextInt(nearTop.size)].first
    }

    private const val SCORE_WINDOW = 9

    private fun AgeGroup?.toMinAge(): Int = when (this) {
        AgeGroup.AGE_13_17 -> 13
        AgeGroup.AGE_18_24 -> 18
        AgeGroup.AGE_25_34 -> 25
        AgeGroup.AGE_35_44 -> 35
        AgeGroup.AGE_45_PLUS -> 45
        null -> 18
    }

    private fun DifficultyPreference.compatibleDifficulties(): Set<ChallengeDifficulty> = when (this) {
        DifficultyPreference.EASY -> setOf(ChallengeDifficulty.MICRO, ChallengeDifficulty.EASY)
        DifficultyPreference.MEDIUM -> setOf(
            ChallengeDifficulty.EASY,
            ChallengeDifficulty.MEDIUM,
            ChallengeDifficulty.HARD,
        )
        DifficultyPreference.HARD -> setOf(
            ChallengeDifficulty.MEDIUM,
            ChallengeDifficulty.HARD,
            ChallengeDifficulty.EXPERT,
        )
    }
}
