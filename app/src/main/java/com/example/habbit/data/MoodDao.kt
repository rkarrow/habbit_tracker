package com.example.habbit.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MoodDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: MoodLog)

    @Query("SELECT * FROM mood_logs ORDER BY createdAt DESC LIMIT 50")
    suspend fun recent(): List<MoodLog>

    @Query("SELECT * FROM mood_logs ORDER BY createdAt DESC LIMIT 10")
    fun getRecentMoods(): LiveData<List<MoodLog>>

    @Query("SELECT * FROM mood_logs ORDER BY createdAt DESC")
    fun getAllMoods(): LiveData<List<MoodLog>>

    @Query("UPDATE mood_logs SET emoji = :newEmoji WHERE id = :id")
    suspend fun updateMood(id: Long, newEmoji: String)

    @Query("DELETE FROM mood_logs WHERE id = :id")
    suspend fun deleteMood(id: Long)
}




