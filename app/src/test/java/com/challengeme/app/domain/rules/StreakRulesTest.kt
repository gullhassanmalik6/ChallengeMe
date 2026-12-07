package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.StreakState
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakRulesTest {

    @Test
    fun firstCompletionStartsStreak() {
        val next = StreakRules.applyCompletion(StreakState(), "2026-12-08")
        assertEquals(1, next.current)
        assertEquals(1, next.longest)
        assertEquals("2026-12-08", next.lastCompletedLocalDate)
    }

    @Test
    fun consecutiveDayIncrements() {
        val current = StreakState(current = 2, longest = 2, lastCompletedLocalDate = "2026-12-07")
        val next = StreakRules.applyCompletion(current, "2026-12-08")
        assertEquals(3, next.current)
        assertEquals(3, next.longest)
    }

    @Test
    fun missedDayResetsWithoutProtection() {
        val current = StreakState(current = 5, longest = 5, lastCompletedLocalDate = "2026-12-05")
        val next = StreakRules.applyCompletion(current, "2026-12-08")
        assertEquals(1, next.current)
        assertEquals(5, next.longest)
    }

    @Test
    fun protectionCoversSingleMissedDay() {
        val current = StreakState(
            current = 4,
            longest = 4,
            lastCompletedLocalDate = "2026-12-06",
            protectionTokens = 1,
        )
        val next = StreakRules.applyCompletion(current, "2026-12-08")
        assertEquals(5, next.current)
        assertEquals(0, next.protectionTokens)
    }

    @Test
    fun sameDayDoesNotDoubleCount() {
        val current = StreakState(current = 3, longest = 3, lastCompletedLocalDate = "2026-12-08")
        val next = StreakRules.applyCompletion(current, "2026-12-08")
        assertEquals(3, next.current)
    }
}
