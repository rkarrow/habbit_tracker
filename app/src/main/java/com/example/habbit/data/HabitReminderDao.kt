package com.example.habbit.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface HabitReminderDao {
    @Query("SELECT * FROM habit_reminders WHERE habitId = :habitId")
    fun getRemindersForHabit(habitId: Long): LiveData<List<HabitReminder>>

    @Query("SELECT * FROM habit_reminders WHERE isEnabled = 1")
    suspend fun getEnabledReminders(): List<HabitReminder>

    @Query("SELECT * FROM habit_reminders WHERE id = :id")
    suspend fun getReminderById(id: Long): HabitReminder?

    @Insert
    suspend fun insertReminder(reminder: HabitReminder): Long

    @Update
    suspend fun updateReminder(reminder: HabitReminder)

    @Delete
    suspend fun deleteReminder(reminder: HabitReminder)

    @Query("DELETE FROM habit_reminders WHERE habitId = :habitId")
    suspend fun deleteRemindersForHabit(habitId: Long)
}






