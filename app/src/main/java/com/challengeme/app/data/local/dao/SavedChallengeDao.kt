package com.challengeme.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.challengeme.app.data.local.entity.SavedChallengeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedChallengeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(saved: SavedChallengeEntity)

    @Query("SELECT challengeId FROM saved_challenges WHERE userId = :userId")
    fun observeSavedIds(userId: String): Flow<List<String>>

    @Query(
        """
        SELECT * FROM saved_challenges
        WHERE userId = :userId
        ORDER BY savedAtEpochMs DESC
        """,
    )
    fun observeAll(userId: String): Flow<List<SavedChallengeEntity>>

    @Query(
        """
        DELETE FROM saved_challenges
        WHERE userId = :userId AND challengeId = :challengeId
        """,
    )
    suspend fun delete(userId: String, challengeId: String)

    @Query("DELETE FROM saved_challenges WHERE userId = :userId")
    suspend fun deleteForUser(userId: String)
}
