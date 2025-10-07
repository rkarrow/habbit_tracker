package com.example.habbit.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.habbit.data.AppDatabase
import com.example.habbit.data.Habit
import com.example.habbit.data.Goal
import com.example.habbit.data.HabitCategory
import com.example.habbit.data.Achievement
import com.example.habbit.data.HabitCompletion
import com.example.habbit.data.HabitReminder
import com.example.habbit.data.MoodLog
import com.example.habbit.data.HabitRepository
import kotlinx.coroutines.launch

class HabitViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HabitRepository

    val habits: LiveData<List<Habit>>
    val goals: LiveData<List<Goal>>
    val categories: LiveData<List<HabitCategory>>
    val achievements: LiveData<List<Achievement>>
    val recentMoods: LiveData<List<MoodLog>>
    val allMoods: LiveData<List<MoodLog>>

    init {
        val db = AppDatabase.getInstance(application)
        repository = HabitRepository(
            db.habitDao(), 
            db.moodDao(), 
            db.goalDao(),
            db.habitCompletionDao(),
            db.habitCategoryDao(),
            db.achievementDao(),
            db.habitReminderDao()
        )
        habits = repository.habits
        goals = repository.goals
        categories = repository.categories
        achievements = repository.achievements
        recentMoods = repository.recentMoods
        allMoods = repository.allMoods
    }

    fun addHabit(name: String, goalPerDay: Int, color: Int, emoji: String = "", habitType: String = "good", iconRes: Int = 0, description: String = "", categoryId: Long? = null) {
        viewModelScope.launch {
            repository.addHabit(name, goalPerDay, color, emoji, habitType, iconRes, description, categoryId)
        }
    }

    fun addMood(emoji: String) {
        android.util.Log.d("HabitViewModel", "addMood called with emoji: $emoji")
        viewModelScope.launch {
            try {
                repository.addMood(emoji)
                android.util.Log.d("HabitViewModel", "Mood added successfully: $emoji")
            } catch (e: Exception) {
                android.util.Log.e("HabitViewModel", "Error adding mood: ${e.message}")
            }
        }
    }

    fun updateMood(id: Long, newEmoji: String) {
        viewModelScope.launch {
            repository.updateMood(id, newEmoji)
        }
    }

    fun deleteMood(id: Long) {
        viewModelScope.launch {
            repository.deleteMood(id)
        }
    }

    fun updateHabit(habit: Habit) {
        viewModelScope.launch { repository.updateHabit(habit) }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch { repository.deleteHabit(habit) }
    }

    fun addGoal(title: String, description: String, targetValue: Int, unit: String, color: Int, emoji: String = "", targetDate: Long = 0L) {
        viewModelScope.launch {
            repository.addGoal(title, description, targetValue, unit, color, emoji, targetDate)
        }
    }

    fun updateGoal(goal: Goal) {
        viewModelScope.launch { repository.updateGoal(goal) }
    }

    fun deleteGoal(goal: Goal) {
        viewModelScope.launch { repository.deleteGoal(goal) }
    }

    // Habit Completion Methods
    fun completeHabit(habitId: Long, date: Long = System.currentTimeMillis(), notes: String = "", mood: String = "") {
        viewModelScope.launch { repository.completeHabit(habitId, date, notes, mood) }
    }

    fun uncompleteHabit(habitId: Long, date: Long) {
        viewModelScope.launch { repository.uncompleteHabit(habitId, date) }
    }

    suspend fun isHabitCompleted(habitId: Long, date: Long): Boolean {
        return repository.isHabitCompleted(habitId, date)
    }

    fun getCompletionsForHabit(habitId: Long) = repository.getCompletionsForHabit(habitId)

    suspend fun getCompletionsInRange(habitId: Long, startDate: Long, endDate: Long) = 
        repository.getCompletionsInRange(habitId, startDate, endDate)

    // Category Methods
    fun addCategory(name: String, color: Int, emoji: String = "", iconRes: Int = 0, description: String = "") {
        viewModelScope.launch { repository.addCategory(name, color, emoji, iconRes, description) }
    }

    fun updateCategory(category: HabitCategory) {
        viewModelScope.launch { repository.updateCategory(category) }
    }

    fun deleteCategory(category: HabitCategory) {
        viewModelScope.launch { repository.deleteCategory(category) }
    }

    // Achievement Methods
    fun addAchievement(title: String, description: String, type: String, targetValue: Int, emoji: String = "", iconRes: Int = 0, habitId: Long? = null, categoryId: Long? = null) {
        viewModelScope.launch { repository.addAchievement(title, description, type, targetValue, emoji, iconRes, habitId, categoryId) }
    }

    fun updateAchievement(achievement: Achievement) {
        viewModelScope.launch { repository.updateAchievement(achievement) }
    }

    fun unlockAchievement(achievementId: Long) {
        viewModelScope.launch { repository.unlockAchievement(achievementId) }
    }

    // Reminder Methods
    fun addReminder(habitId: Long, hour: Int, minute: Int, message: String = "", repeatDays: String = "1,2,3,4,5,6,7") {
        viewModelScope.launch { repository.addReminder(habitId, hour, minute, message, repeatDays) }
    }

    fun updateReminder(reminder: HabitReminder) {
        viewModelScope.launch { repository.updateReminder(reminder) }
    }

    fun deleteReminder(reminder: HabitReminder) {
        viewModelScope.launch { repository.deleteReminder(reminder) }
    }

    fun getRemindersForHabit(habitId: Long) = repository.getRemindersForHabit(habitId)

    suspend fun getEnabledReminders() = repository.getEnabledReminders()
}




