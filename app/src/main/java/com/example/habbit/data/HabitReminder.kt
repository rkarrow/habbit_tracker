package com.example.habbit.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "habit_reminders",
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habitId"])]
)
data class HabitReminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val habitId: Long,
    val hour: Int, // 0-23
    val minute: Int, // 0-59
    val isEnabled: Boolean = true,
    val message: String = "",
    val repeatDays: String = "1,2,3,4,5,6,7", // Comma-separated days (1=Monday, 7=Sunday)
    val createdAt: Long = System.currentTimeMillis()
)






