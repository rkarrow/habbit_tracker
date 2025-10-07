package com.example.habbit.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val goalPerDay: Int,
    val color: Int,
    val iconRes: Int = 0,
    val emoji: String = "",
    val habitType: String = "good", // "good" or "bad"
    val categoryId: Long? = null,
    val startDate: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalCompletions: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)






