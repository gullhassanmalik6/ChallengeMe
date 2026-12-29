package com.challengeme.app.core.network

import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.ChallengeDifficulty
import com.challengeme.app.domain.model.CompletionMethod
import com.challengeme.app.domain.model.DifficultyPreference
import com.challengeme.app.domain.model.UserPreferences
import com.challengeme.app.domain.rules.DailyChallengeSelector
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Daily selection must vary day to day instead of always returning the
 * single top-scored challenge. (This file previously tested the removed
 * network layer; ChallengeMe 1.0.0 is fully offline.)
 */
class DailyChallengeSelectorVarietyTest {

    @Test
    fun selection_variesWithSeedAmongNearEqualCandidates() {
        val candidates = (1..12).map { index ->
            Challenge(
                id = "c$index",
                title = "c$index",
                description = "c$index",
                instructions = "c$index",
                categoryId = "kindness",
                difficulty = ChallengeDifficulty.EASY,
                estimatedMinutes = 10,
                xpReward = 10,
                completionMethod = CompletionMethod.SELF_CONFIRMATION,
                environment = "Anywhere",
                cost = "Free",
                safetyInfo = "Safe",
                minAge = 13,
            )
        }
        val prefs = UserPreferences(
            interests = setOf("kindness"),
            preferredDifficulty = DifficultyPreference.EASY,
            availableDailyMinutes = 30,
        )
        val picks = (1L..30L).map { seed ->
            DailyChallengeSelector.select(candidates, prefs, emptySet(), seed = seed)?.id
        }.toSet()
        assertTrue("expected varied picks, got $picks", picks.size >= 4)
    }
}
