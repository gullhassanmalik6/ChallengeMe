package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.ChallengeDifficulty
import com.challengeme.app.domain.model.CompletionMethod
import com.challengeme.app.domain.model.DifficultyPreference
import com.challengeme.app.domain.model.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DailyChallengeSelectorTest {

    @Test
    fun prefersInterestMatchAndAvoidsRecent() {
        val prefs = UserPreferences(
            interests = setOf("kindness"),
            preferredDifficulty = DifficultyPreference.EASY,
            availableDailyMinutes = 30,
        )
        val selected = DailyChallengeSelector.select(
            candidates = listOf(
                challenge("a", "fitness", ChallengeDifficulty.EASY, 10),
                challenge("b", "kindness", ChallengeDifficulty.EASY, 10),
            ),
            preferences = prefs,
            recentCompletedIds = setOf("b"),
        )
        assertEquals("a", selected?.id)
    }

    @Test
    fun returnsNullWhenNoEligibleCandidates() {
        val prefs = UserPreferences(availableDailyMinutes = 5)
        val selected = DailyChallengeSelector.select(
            candidates = listOf(challenge("long", "fitness", ChallengeDifficulty.HARD, 60)),
            preferences = prefs,
            recentCompletedIds = emptySet(),
        )
        assertNull(selected)
    }

    @Test
    fun selectsWithinTimeBudget() {
        val prefs = UserPreferences(availableDailyMinutes = 15)
        val selected = DailyChallengeSelector.select(
            candidates = listOf(
                challenge("short", "mindfulness", ChallengeDifficulty.MICRO, 5),
                challenge("long", "fitness", ChallengeDifficulty.HARD, 45),
            ),
            preferences = prefs,
            recentCompletedIds = emptySet(),
        )
        assertNotNull(selected)
        assertEquals("short", selected?.id)
    }

    @Test
    fun emptyCandidateListReturnsNull() {
        val selected = DailyChallengeSelector.select(
            candidates = emptyList(),
            preferences = UserPreferences(),
            recentCompletedIds = emptySet(),
        )
        assertNull(selected)
    }

    @Test
    fun canStillSelectRecentWhenNoAlternatives() {
        val prefs = UserPreferences(availableDailyMinutes = 30)
        val only = challenge("only", "fitness", ChallengeDifficulty.EASY, 10)
        val selected = DailyChallengeSelector.select(
            candidates = listOf(only),
            preferences = prefs,
            recentCompletedIds = setOf("only"),
        )
        assertEquals("only", selected?.id)
    }

    @Test
    fun hardPreferenceBiasesTowardHarderChallenges() {
        val prefs = UserPreferences(
            preferredDifficulty = DifficultyPreference.HARD,
            availableDailyMinutes = 60,
        )
        val selected = DailyChallengeSelector.select(
            candidates = listOf(
                challenge("easy", "fitness", ChallengeDifficulty.EASY, 10),
                challenge("hard", "fitness", ChallengeDifficulty.HARD, 40),
            ),
            preferences = prefs,
            recentCompletedIds = emptySet(),
        )
        assertEquals("hard", selected?.id)
    }

    private fun challenge(
        id: String,
        categoryId: String,
        difficulty: ChallengeDifficulty,
        minutes: Int,
    ) = Challenge(
        id = id,
        title = id,
        description = id,
        instructions = id,
        categoryId = categoryId,
        difficulty = difficulty,
        estimatedMinutes = minutes,
        xpReward = 10,
        completionMethod = CompletionMethod.SELF_CONFIRMATION,
        environment = "Anywhere",
        cost = "Free",
        safetyInfo = "Safe",
        minAge = 13,
    )
}
