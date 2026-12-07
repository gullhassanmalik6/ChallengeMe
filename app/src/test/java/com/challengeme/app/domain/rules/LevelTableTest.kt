package com.challengeme.app.domain.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelTableTest {

    @Test
    fun startsAtBeginner() {
        val progress = LevelTable.resolve(0)
        assertEquals(1, progress.level)
        assertEquals("Beginner", progress.title)
    }

    @Test
    fun reachesExplorerAtFiveHundred() {
        val progress = LevelTable.resolve(500)
        assertEquals(5, progress.level)
        assertEquals("Explorer", progress.title)
    }

    @Test
    fun interpolatesBetweenMilestones() {
        val progress = LevelTable.resolve(250)
        assertTrue(progress.level in 2..4)
        assertEquals("Beginner", progress.title)
    }

    @Test
    fun legendAtFiftyThousand() {
        val progress = LevelTable.resolve(50_000)
        assertEquals(100, progress.level)
        assertEquals("Legend", progress.title)
        assertEquals(0, progress.xpForNextLevel)
    }
}
