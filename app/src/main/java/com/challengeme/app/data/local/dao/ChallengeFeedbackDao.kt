package com.challengeme.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.challengeme.app.data.local.entity.ChallengeFeedbackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeFeedbackDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(feedback: ChallengeFeedbackEntity)

    @Query(
        """
        SELECT f.* FROM challenge_feedback f
        INNER JOIN challenge_assignments a ON a.id = f.assignmentId
        WHERE a.userId = :userId
        ORDER BY f.createdAtEpochMs DESC
        """,
    )
    fun observeForUser(userId: String): Flow<List<ChallengeFeedbackEntity>>

    @Query(
        """
        DELETE FROM challenge_feedback
        WHERE assignmentId IN (
            SELECT id FROM challenge_assignments WHERE userId = :userId
        )
        """,
    )
    suspend fun deleteForUser(userId: String)
}
