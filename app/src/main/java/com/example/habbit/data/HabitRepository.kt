package com.example.habbit.data

class HabitRepository(
    private val habitDao: HabitDao, 
    private val moodDao: MoodDao, 
    private val goalDao: GoalDao,
    private val habitCompletionDao: HabitCompletionDao,
    private val habitCategoryDao: HabitCategoryDao,
    private val achievementDao: AchievementDao,
    private val habitReminderDao: HabitReminderDao
) {
    val habits = habitDao.getAllHabits()
    val goals = goalDao.getAllGoals()
    val categories = habitCategoryDao.getAllCategories()
    val achievements = achievementDao.getAllAchievements()
    val recentMoods = moodDao.getRecentMoods()
    val allMoods = moodDao.getAllMoods()

    suspend fun addHabit(
        name: String, 
        goalPerDay: Int, 
        color: Int, 
        emoji: String = "", 
        habitType: String = "good", 
        iconRes: Int = 0,
        description: String = "",
        categoryId: Long? = null
    ) {
        habitDao.insert(Habit(
            name = name, 
            goalPerDay = goalPerDay, 
            color = color, 
            emoji = emoji, 
            habitType = habitType, 
            iconRes = iconRes,
            description = description,
            categoryId = categoryId
        ))
    }

    suspend fun updateHabit(habit: Habit) {
        habitDao.update(habit)
    }

    suspend fun deleteHabit(habit: Habit) {
        habitDao.delete(habit)
    }

    suspend fun addMood(emoji: String) {
        moodDao.insert(MoodLog(emoji = emoji))
    }

    suspend fun updateMood(id: Long, newEmoji: String) {
        moodDao.updateMood(id, newEmoji)
    }

    suspend fun deleteMood(id: Long) {
        moodDao.deleteMood(id)
    }

    suspend fun addGoal(title: String, description: String, targetValue: Int, unit: String, color: Int, emoji: String = "", targetDate: Long = 0L) {
        goalDao.insertGoal(Goal(title = title, description = description, targetValue = targetValue, unit = unit, color = color, emoji = emoji, targetDate = targetDate))
    }

    suspend fun updateGoal(goal: Goal) {
        goalDao.updateGoal(goal)
    }

    suspend fun deleteGoal(goal: Goal) {
        goalDao.deleteGoal(goal)
    }

    // Habit Completion Methods
    suspend fun completeHabit(habitId: Long, date: Long = System.currentTimeMillis(), notes: String = "", mood: String = "") {
        val completion = HabitCompletion(
            habitId = habitId,
            completionDate = getStartOfDay(date),
            notes = notes,
            mood = mood
        )
        habitCompletionDao.insertCompletion(completion)
        updateHabitStats(habitId)
    }

    suspend fun uncompleteHabit(habitId: Long, date: Long) {
        val completion = habitCompletionDao.getCompletionForDate(habitId, getStartOfDay(date))
        completion?.let { habitCompletionDao.deleteCompletion(it) }
        updateHabitStats(habitId)
    }

    suspend fun isHabitCompleted(habitId: Long, date: Long): Boolean {
        return habitCompletionDao.getCompletionForDate(habitId, getStartOfDay(date)) != null
    }

    fun getCompletionsForHabit(habitId: Long) = habitCompletionDao.getCompletionsForHabit(habitId)

    suspend fun getCompletionsInRange(habitId: Long, startDate: Long, endDate: Long) = 
        habitCompletionDao.getCompletionsInRange(habitId, startDate, endDate)

    // Category Methods
    suspend fun addCategory(name: String, color: Int, emoji: String = "", iconRes: Int = 0, description: String = "") {
        habitCategoryDao.insertCategory(HabitCategory(name = name, color = color, emoji = emoji, iconRes = iconRes, description = description))
    }

    suspend fun updateCategory(category: HabitCategory) {
        habitCategoryDao.updateCategory(category)
    }

    suspend fun deleteCategory(category: HabitCategory) {
        habitCategoryDao.deleteCategory(category)
    }

    // Achievement Methods
    suspend fun addAchievement(title: String, description: String, type: String, targetValue: Int, emoji: String = "", iconRes: Int = 0, habitId: Long? = null, categoryId: Long? = null) {
        achievementDao.insertAchievement(Achievement(
            title = title,
            description = description,
            type = type,
            targetValue = targetValue,
            emoji = emoji,
            iconRes = iconRes,
            habitId = habitId,
            categoryId = categoryId
        ))
    }

    suspend fun updateAchievement(achievement: Achievement) {
        achievementDao.updateAchievement(achievement)
    }

    suspend fun unlockAchievement(achievementId: Long) {
        val achievement = achievementDao.getAchievementById(achievementId)
        achievement?.let {
            achievementDao.updateAchievement(it.copy(isUnlocked = true, unlockedAt = System.currentTimeMillis()))
        }
    }

    // Reminder Methods
    suspend fun addReminder(habitId: Long, hour: Int, minute: Int, message: String = "", repeatDays: String = "1,2,3,4,5,6,7") {
        habitReminderDao.insertReminder(HabitReminder(
            habitId = habitId,
            hour = hour,
            minute = minute,
            message = message,
            repeatDays = repeatDays
        ))
    }

    suspend fun updateReminder(reminder: HabitReminder) {
        habitReminderDao.updateReminder(reminder)
    }

    suspend fun deleteReminder(reminder: HabitReminder) {
        habitReminderDao.deleteReminder(reminder)
    }

    fun getRemindersForHabit(habitId: Long) = habitReminderDao.getRemindersForHabit(habitId)

    suspend fun getEnabledReminders() = habitReminderDao.getEnabledReminders()

    // Statistics and Streak Methods
    private suspend fun updateHabitStats(habitId: Long) {
        val habit = habitDao.getHabitById(habitId) ?: return
        val totalCompletions = habitCompletionDao.getTotalCompletions(habitId)
        val currentStreak = calculateCurrentStreak(habitId)
        val longestStreak = maxOf(habit.longestStreak, currentStreak)
        
        habitDao.update(habit.copy(
            totalCompletions = totalCompletions,
            currentStreak = currentStreak,
            longestStreak = longestStreak
        ))
        
        checkAchievements(habitId)
    }

    private suspend fun calculateCurrentStreak(habitId: Long): Int {
        val today = getStartOfDay(System.currentTimeMillis())
        var streak = 0
        var currentDate = today
        
        while (true) {
            val completion = habitCompletionDao.getCompletionForDate(habitId, currentDate)
            if (completion != null) {
                streak++
                currentDate -= 24 * 60 * 60 * 1000 // Subtract one day
            } else {
                break
            }
        }
        
        return streak
    }

    private suspend fun checkAchievements(habitId: Long) {
        val habit = habitDao.getHabitById(habitId) ?: return
        val achievements = achievementDao.getAllAchievements()
        
        // Check streak achievements
        achievements.value?.forEach { achievement ->
            if (!achievement.isUnlocked && achievement.habitId == habitId && achievement.type == "streak") {
                if (habit.currentStreak >= achievement.targetValue) {
                    unlockAchievement(achievement.id)
                }
            }
        }
    }

    private fun getStartOfDay(timestamp: Long): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}




