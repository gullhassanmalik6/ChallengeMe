package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.model.ChallengeAssignment
import com.challengeme.app.domain.model.ChallengeFeedback
import com.challengeme.app.domain.model.JournalEntry
import com.challengeme.app.domain.model.JournalSource

object JournalAssembler {

    fun assemble(
        assignments: List<ChallengeAssignment>,
        challengesById: Map<String, Challenge>,
        feedbackByAssignmentId: Map<String, ChallengeFeedback>,
    ): List<JournalEntry> {
        val entries = mutableListOf<JournalEntry>()
        assignments.forEach { assignment ->
            val challenge = challengesById[assignment.challengeId] ?: return@forEach
            val note = assignment.completionNote?.trim().orEmpty()
            if (note.isNotEmpty()) {
                entries += JournalEntry(
                    id = "note:${assignment.id}",
                    assignmentId = assignment.id,
                    challengeTitle = challenge.title,
                    localDate = assignment.localDate,
                    body = note,
                    source = JournalSource.COMPLETION_NOTE,
                    createdAtEpochMs = assignment.completedAtEpochMs
                        ?: assignment.updatedAtEpochMs,
                )
            }
            val reflection = feedbackByAssignmentId[assignment.id]?.reflection?.trim().orEmpty()
            if (reflection.isNotEmpty()) {
                val feedback = feedbackByAssignmentId.getValue(assignment.id)
                entries += JournalEntry(
                    id = "reflection:${assignment.id}",
                    assignmentId = assignment.id,
                    challengeTitle = challenge.title,
                    localDate = assignment.localDate,
                    body = reflection,
                    source = JournalSource.FEEDBACK_REFLECTION,
                    createdAtEpochMs = feedback.createdAtEpochMs,
                )
            }
        }
        return entries.sortedByDescending { it.createdAtEpochMs }
    }
}
