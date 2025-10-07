package com.example.habbit.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val iconRes: Int = 0,
    val emoji: String = "",
    val type: String, // "streak", "completion", "goal", "category"
    val targetValue: Int,
    val currentValue: Int = 0,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long = 0L,
    val habitId: Long? = null, // For habit-specific achievements
    val categoryId: Long? = null, // For category-specific achievements
    val createdAt: Long = System.currentTimeMillis()
)






