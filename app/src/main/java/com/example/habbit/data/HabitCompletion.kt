package com.example.habbit.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "habit_completions",
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habitId", "completionDate"], unique = true)]
)
data class HabitCompletion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val habitId: Long,
    val completionDate: Long, // Date in milliseconds (start of day)
    val completedAt: Long = System.currentTimeMillis(), // Exact timestamp
    val notes: String = "",
    val mood: String = "", // Emoji or mood indicator
    val isCompleted: Boolean = true
)






