package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.LevelProgress

/**
 * Configurable XP thresholds. Milestone titles come from the PRD;
 * intermediate levels are linearly interpolated between milestones.
 */
object LevelTable {

    data class Milestone(val level: Int, val minXp: Int, val title: String)

    val milestones: List<Milestone> = listOf(
        Milestone(1, 0, "Beginner"),
        Milestone(5, 500, "Explorer"),
        Milestone(10, 1_500, "Adventurer"),
        Milestone(20, 4_000, "Achiever"),
        Milestone(35, 9_000, "Champion"),
        Milestone(50, 18_000, "Master"),
        Milestone(100, 50_000, "Legend"),
    )

    private val thresholds: IntArray by lazy { buildThresholds() }
    private val titles: Array<String> by lazy { buildTitles() }

    fun resolve(totalXp: Int): LevelProgress {
        val xp = totalXp.coerceAtLeast(0)
        var level = 1
        for (i in thresholds.indices) {
            if (xp >= thresholds[i]) {
                level = i + 1
            } else {
                break
            }
        }
        val minXp = thresholds[level - 1]
        val nextIndex = level.coerceAtMost(thresholds.lastIndex)
        val nextXp = if (level >= thresholds.size) {
            thresholds.last()
        } else {
            thresholds[nextIndex]
        }
        val xpIntoLevel = xp - minXp
        val xpForNext = if (level >= thresholds.size) {
            0
        } else {
            (nextXp - minXp).coerceAtLeast(0)
        }
        return LevelProgress(
            level = level,
            title = titles[level - 1],
            totalXp = xp,
            xpIntoLevel = xpIntoLevel,
            xpForNextLevel = xpForNext,
        )
    }

    private fun buildThresholds(): IntArray {
        val maxLevel = milestones.last().level
        val values = IntArray(maxLevel)
        for (i in 0 until milestones.lastIndex) {
            val start = milestones[i]
            val end = milestones[i + 1]
            val span = end.level - start.level
            for (level in start.level..end.level) {
                val t = (level - start.level).toDouble() / span.toDouble()
                values[level - 1] = (start.minXp + (end.minXp - start.minXp) * t).toInt()
            }
        }
        values[0] = 0
        return values
    }

    private fun buildTitles(): Array<String> {
        val maxLevel = milestones.last().level
        val values = Array(maxLevel) { "Beginner" }
        for (i in 0 until milestones.lastIndex) {
            val start = milestones[i]
            val end = milestones[i + 1]
            for (level in start.level until end.level) {
                values[level - 1] = start.title
            }
        }
        values[milestones.last().level - 1] = milestones.last().title
        // Fill named milestones exactly
        milestones.forEach { values[it.level - 1] = it.title }
        return values
    }
}
