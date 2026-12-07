package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.ChallengeStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChallengeStateMachineTest {

    @Test
    fun assignedCanAcceptOrSkip() {
        assertTrue(ChallengeStateMachine.canTransition(ChallengeStatus.ASSIGNED, ChallengeStatus.ACCEPTED))
        assertTrue(ChallengeStateMachine.canTransition(ChallengeStatus.ASSIGNED, ChallengeStatus.SKIPPED))
        assertFalse(ChallengeStateMachine.canTransition(ChallengeStatus.ASSIGNED, ChallengeStatus.COMPLETED))
    }

    @Test
    fun completedIsTerminal() {
        assertFalse(ChallengeStateMachine.canTransition(ChallengeStatus.COMPLETED, ChallengeStatus.ACCEPTED))
    }

    @Test
    fun inProgressCanComplete() {
        assertTrue(ChallengeStateMachine.canTransition(ChallengeStatus.IN_PROGRESS, ChallengeStatus.COMPLETED))
    }
}
