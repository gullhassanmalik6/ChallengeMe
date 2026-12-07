package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.AchievementDefinition
import com.challengeme.app.domain.model.AchievementKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementEvaluatorTest {

    @Test
    fun unlocksFirstStepOnFirstCompletion() {
        val unlocked = AchievementEvaluator.newlyUnlocked(
            definitions = listOf(
                AchievementDefinition(
                    id = "first_step",
                    title = "First Step",
                    description = "Complete your first challenge.",
                    kind = AchievementKind.COMPLETIONS,
                    threshold = 1,
                ),
            ),
            context = AchievementEvaluationContext(
                completedCount = 1,
                currentStreak = 1,
                longestStreak = 1,
                categoriesExplored = 1,
                completedByCategory = mapOf("kindness" to 1),
                level = 1,
                alreadyUnlockedIds = emptySet(),
            ),
        )
        assertEquals(listOf("first_step"), unlocked.map { it.id })
    }

    @Test
    fun skipsAlreadyUnlocked() {
        val unlocked = AchievementEvaluator.newlyUnlocked(
            definitions = AchievementCatalog.definitions,
            context = AchievementEvaluationContext(
                completedCount = 10,
                currentStreak = 7,
                longestStreak = 7,
                categoriesExplored = 3,
                completedByCategory = mapOf("kindness" to 2, "creativity" to 1),
                level = 5,
                alreadyUnlockedIds = setOf("first_step", "on_fire", "unstoppable"),
            ),
        )
        assertTrue(unlocked.none { it.id == "first_step" })
        assertTrue(unlocked.any { it.id == "explorer" })
    }
}
