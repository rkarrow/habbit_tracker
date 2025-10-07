package com.example.habbit.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface HabitCompletionDao {
    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId ORDER BY completionDate DESC")
    fun getCompletionsForHabit(habitId: Long): LiveData<List<HabitCompletion>>

    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId AND completionDate = :date")
    suspend fun getCompletionForDate(habitId: Long, date: Long): HabitCompletion?

    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId AND completionDate BETWEEN :startDate AND :endDate ORDER BY completionDate ASC")
    suspend fun getCompletionsInRange(habitId: Long, startDate: Long, endDate: Long): List<HabitCompletion>

    @Query("SELECT COUNT(*) FROM habit_completions WHERE habitId = :habitId")
    suspend fun getTotalCompletions(habitId: Long): Int

    @Query("SELECT COUNT(*) FROM habit_completions WHERE habitId = :habitId AND completionDate >= :startDate")
    suspend fun getCompletionsSince(habitId: Long, startDate: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: HabitCompletion): Long

    @Update
    suspend fun updateCompletion(completion: HabitCompletion)

    @Delete
    suspend fun deleteCompletion(completion: HabitCompletion)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId")
    suspend fun deleteCompletionsForHabit(habitId: Long)

    @Query("SELECT * FROM habit_completions WHERE completionDate = :date")
    suspend fun getCompletionsForDate(date: Long): List<HabitCompletion>

    @Query("SELECT * FROM habit_completions WHERE completionDate BETWEEN :startDate AND :endDate ORDER BY completionDate DESC")
    suspend fun getCompletionsInDateRange(startDate: Long, endDate: Long): List<HabitCompletion>
}






