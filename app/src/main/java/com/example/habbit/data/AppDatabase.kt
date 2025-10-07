package com.example.habbit.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Habit::class, 
        MoodLog::class, 
        Goal::class, 
        HabitCompletion::class,
        HabitCategory::class,
        Achievement::class,
        HabitReminder::class
    ], 
    version = 7, 
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun moodDao(): MoodDao
    abstract fun goalDao(): GoalDao
    abstract fun habitCompletionDao(): HabitCompletionDao
    abstract fun habitCategoryDao(): HabitCategoryDao
    abstract fun achievementDao(): AchievementDao
    abstract fun habitReminderDao(): HabitReminderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "habbit-db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}




