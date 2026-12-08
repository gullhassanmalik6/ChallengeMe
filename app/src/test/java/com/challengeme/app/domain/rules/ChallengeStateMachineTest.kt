package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.ChallengeStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChallengeStateMachineTest {

    @Test
    fun assignedCanAcceptSkipOrExpire() {
        assertTrue(ChallengeStateMachine.canTransition(ChallengeStatus.ASSIGNED, ChallengeStatus.ACCEPTED))
        assertTrue(ChallengeStateMachine.canTransition(ChallengeStatus.ASSIGNED, ChallengeStatus.SKIPPED))
        assertTrue(ChallengeStateMachine.canTransition(ChallengeStatus.ASSIGNED, ChallengeStatus.EXPIRED))
        assertFalse(ChallengeStateMachine.canTransition(ChallengeStatus.ASSIGNED, ChallengeStatus.COMPLETED))
        assertFalse(ChallengeStateMachine.canTransition(ChallengeStatus.ASSIGNED, ChallengeStatus.IN_PROGRESS))
    }

    @Test
    fun acceptedCanStartSkipAbandonOrExpire() {
        assertTrue(ChallengeStateMachine.canTransition(ChallengeStatus.ACCEPTED, ChallengeStatus.IN_PROGRESS))
        assertTrue(ChallengeStateMachine.canTransition(ChallengeStatus.ACCEPTED, ChallengeStatus.SKIPPED))
        assertTrue(ChallengeStateMachine.canTransition(ChallengeStatus.ACCEPTED, ChallengeStatus.ABANDONED))
        assertFalse(ChallengeStateMachine.canTransition(ChallengeStatus.ACCEPTED, ChallengeStatus.COMPLETED))
    }

    @Test
    fun inProgressCanCompleteVerifyAbandonOrExpire() {
        assertTrue(ChallengeStateMachine.canTransition(ChallengeStatus.IN_PROGRESS, ChallengeStatus.COMPLETED))
        assertTrue(
            ChallengeStateMachine.canTransition(
                ChallengeStatus.IN_PROGRESS,
                ChallengeStatus.PENDING_VERIFICATION,
            ),
        )
        assertTrue(ChallengeStateMachine.canTransition(ChallengeStatus.IN_PROGRESS, ChallengeStatus.ABANDONED))
        assertFalse(ChallengeStateMachine.canTransition(ChallengeStatus.IN_PROGRESS, ChallengeStatus.ASSIGNED))
    }

    @Test
    fun pendingVerificationCanCompleteOrAbandon() {
        assertTrue(
            ChallengeStateMachine.canTransition(
                ChallengeStatus.PENDING_VERIFICATION,
                ChallengeStatus.COMPLETED,
            ),
        )
        assertTrue(
            ChallengeStateMachine.canTransition(
                ChallengeStatus.PENDING_VERIFICATION,
                ChallengeStatus.ABANDONED,
            ),
        )
        assertFalse(
            ChallengeStateMachine.canTransition(
                ChallengeStatus.PENDING_VERIFICATION,
                ChallengeStatus.IN_PROGRESS,
            ),
        )
    }

    @Test
    fun terminalStatesHaveNoOutgoingTransitions() {
        val terminals = listOf(
            ChallengeStatus.COMPLETED,
            ChallengeStatus.SKIPPED,
            ChallengeStatus.ABANDONED,
            ChallengeStatus.EXPIRED,
        )
        terminals.forEach { from ->
            ChallengeStatus.entries.forEach { to ->
                assertFalse(
                    "Expected no transition from $from to $to",
                    ChallengeStateMachine.canTransition(from, to),
                )
            }
        }
    }
}
