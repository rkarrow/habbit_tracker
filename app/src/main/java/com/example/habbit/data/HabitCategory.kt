package com.example.habbit.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habit_categories")
data class HabitCategory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val color: Int,
    val iconRes: Int = 0,
    val emoji: String = "",
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)






