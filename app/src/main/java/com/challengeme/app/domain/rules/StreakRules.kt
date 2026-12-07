package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.StreakState
import java.time.LocalDate

object StreakRules {

    fun applyCompletion(
        current: StreakState,
        completionLocalDate: String,
    ): StreakState {
        val today = LocalDate.parse(completionLocalDate)
        val last = current.lastCompletedLocalDate?.let(LocalDate::parse)

        if (last == today) {
            return current
        }

        val yesterday = today.minusDays(1)
        val protectedDay = yesterday.minusDays(1)
        val canUseProtection = last == protectedDay && current.protectionTokens > 0
        val nextCurrent = when {
            last == null -> 1
            last == yesterday -> current.current + 1
            canUseProtection -> current.current + 1
            else -> 1
        }

        return StreakState(
            current = nextCurrent,
            longest = maxOf(current.longest, nextCurrent),
            lastCompletedLocalDate = completionLocalDate,
            protectionTokens = if (canUseProtection) {
                (current.protectionTokens - 1).coerceAtLeast(0)
            } else {
                current.protectionTokens
            },
        )
    }
}
