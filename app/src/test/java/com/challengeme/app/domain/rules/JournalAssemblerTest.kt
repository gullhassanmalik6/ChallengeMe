package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.AssignmentSource
import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.ChallengeAssignment
import com.challengeme.app.domain.model.ChallengeDifficulty
import com.challengeme.app.domain.model.ChallengeFeedback
import com.challengeme.app.domain.model.ChallengeStatus
import com.challengeme.app.domain.model.CompletionMethod
import com.challengeme.app.domain.model.JournalSource
import org.junit.Assert.assertEquals
import org.junit.Test

class JournalAssemblerTest {

    @Test
    fun includesNotesAndReflectionsNewestFirst() {
        val assignment = ChallengeAssignment(
            id = "a1",
            userId = "u1",
            challengeId = "c1",
            localDate = "2026-12-08",
            status = ChallengeStatus.COMPLETED,
            isPrimaryDaily = true,
            source = AssignmentSource.DAILY,
            createdAtEpochMs = 1,
            updatedAtEpochMs = 2,
            completedAtEpochMs = 2,
            completionNote = "Did the walk",
        )
        val challenge = Challenge(
            id = "c1",
            title = "Walk",
            description = "d",
            instructions = "i",
            categoryId = "fitness",
            difficulty = ChallengeDifficulty.EASY,
            estimatedMinutes = 20,
            xpReward = 20,
            completionMethod = CompletionMethod.SELF_CONFIRMATION,
            environment = "Anywhere",
            cost = "Free",
            safetyInfo = "Safe",
            minAge = 13,
        )
        val feedback = ChallengeFeedback(
            assignmentId = "a1",
            enjoymentRating = 5,
            difficultyRating = 2,
            reflection = "Felt great",
            createdAtEpochMs = 3,
        )

        val entries = JournalAssembler.assemble(
            assignments = listOf(assignment),
            challengesById = mapOf("c1" to challenge),
            feedbackByAssignmentId = mapOf("a1" to feedback),
        )

        assertEquals(2, entries.size)
        assertEquals(JournalSource.FEEDBACK_REFLECTION, entries[0].source)
        assertEquals(JournalSource.COMPLETION_NOTE, entries[1].source)
        assertEquals("Felt great", entries[0].body)
    }
}
