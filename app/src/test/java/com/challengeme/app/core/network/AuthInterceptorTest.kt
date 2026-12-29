package com.challengeme.app.core.network

import com.challengeme.app.data.local.database.ChallengeCatalogSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Launch catalog sanity checks. (This file previously tested the removed
 * network layer; ChallengeMe 1.0.0 is fully offline.)
 */
class ChallengeCatalogSeedTest {

    @Test
    fun catalog_hasUniqueIdsAndValidCategories() {
        val categoryIds = ChallengeCatalogSeed.categories.map { it.id }.toSet()
        val challenges = ChallengeCatalogSeed.challenges
        assertEquals(challenges.size, challenges.map { it.id }.toSet().size)
        assertTrue(challenges.all { it.categoryId in categoryIds })
        assertTrue(challenges.all { it.isActive })
    }

    @Test
    fun catalog_isLargeEnoughForDailyUse() {
        assertTrue(ChallengeCatalogSeed.challenges.size >= 48)
        // Every onboarding time budget must have eligible challenges.
        for (budget in listOf(5, 15, 30, 60)) {
            val eligible = ChallengeCatalogSeed.challenges.count { it.estimatedMinutes <= budget }
            assertTrue("budget $budget has only $eligible challenges", eligible >= 6)
        }
    }

    @Test
    fun catalog_coversEveryCategory() {
        val covered = ChallengeCatalogSeed.challenges.map { it.categoryId }.toSet()
        assertEquals(ChallengeCatalogSeed.categories.map { it.id }.toSet(), covered)
    }
}
