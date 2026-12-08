package com.challengeme.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ChallengeDifficultyXpTest {

    @Test
    fun defaultXpMatchesPrdTable() {
        assertEquals(10, ChallengeDifficulty.MICRO.defaultXp())
        assertEquals(20, ChallengeDifficulty.EASY.defaultXp())
        assertEquals(35, ChallengeDifficulty.MEDIUM.defaultXp())
        assertEquals(50, ChallengeDifficulty.HARD.defaultXp())
        assertEquals(75, ChallengeDifficulty.EXPERT.defaultXp())
    }
}
