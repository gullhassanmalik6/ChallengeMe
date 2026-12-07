package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.ChallengeStatus

object ChallengeStateMachine {

    private val transitions: Map<ChallengeStatus, Set<ChallengeStatus>> = mapOf(
        ChallengeStatus.ASSIGNED to setOf(
            ChallengeStatus.ACCEPTED,
            ChallengeStatus.SKIPPED,
            ChallengeStatus.EXPIRED,
        ),
        ChallengeStatus.ACCEPTED to setOf(
            ChallengeStatus.IN_PROGRESS,
            ChallengeStatus.SKIPPED,
            ChallengeStatus.ABANDONED,
            ChallengeStatus.EXPIRED,
        ),
        ChallengeStatus.IN_PROGRESS to setOf(
            ChallengeStatus.COMPLETED,
            ChallengeStatus.PENDING_VERIFICATION,
            ChallengeStatus.ABANDONED,
            ChallengeStatus.EXPIRED,
        ),
        ChallengeStatus.PENDING_VERIFICATION to setOf(
            ChallengeStatus.COMPLETED,
            ChallengeStatus.ABANDONED,
        ),
        ChallengeStatus.COMPLETED to emptySet(),
        ChallengeStatus.SKIPPED to emptySet(),
        ChallengeStatus.ABANDONED to emptySet(),
        ChallengeStatus.EXPIRED to emptySet(),
    )

    fun canTransition(from: ChallengeStatus, to: ChallengeStatus): Boolean =
        transitions[from]?.contains(to) == true

    fun requireTransition(from: ChallengeStatus, to: ChallengeStatus) {
        require(canTransition(from, to)) {
            "Invalid challenge transition: $from -> $to"
        }
    }
}
