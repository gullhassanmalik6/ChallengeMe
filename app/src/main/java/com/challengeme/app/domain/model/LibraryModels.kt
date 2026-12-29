package com.challengeme.app.domain.model

data class HistoryItem(
    val assignment: ChallengeAssignment,
    val challenge: Challenge,
    val category: Category?,
)

data class SavedChallengeItem(
    val challenge: Challenge,
    val category: Category?,
    val savedAtEpochMs: Long,
)

enum class JournalSource {
    COMPLETION_NOTE,
    FEEDBACK_REFLECTION,
}

data class JournalEntry(
    val id: String,
    val assignmentId: String,
    val challengeTitle: String,
    val localDate: String,
    val body: String,
    val source: JournalSource,
    val createdAtEpochMs: Long,
)

data class SyncStatus(
    val mode: SyncMode = SyncMode.LOCAL_ONLY,
    val pendingProvisionalXpCount: Int = 0,
    val detailMessage: String = "Everything is stored only on this device. Nothing is uploaded.",
)

enum class SyncMode {
    LOCAL_ONLY,
}

data class LocalDataExport(
    val fileName: String,
    val content: String,
)
