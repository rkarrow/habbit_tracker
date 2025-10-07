package com.example.habbit.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String = "",
    val targetValue: Int,
    val currentValue: Int = 0,
    val unit: String = "times", // times, days, hours, etc.
    val targetDate: Long = 0L, // 0 means no specific end date
    val color: Int,
    val emoji: String = "",
    val createdAt: Long = System.currentTimeMillis()
)






