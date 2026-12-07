package com.challengeme.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.challengeme.app.data.local.entity.ChallengeFeedbackEntity

@Dao
interface ChallengeFeedbackDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(feedback: ChallengeFeedbackEntity)
}
