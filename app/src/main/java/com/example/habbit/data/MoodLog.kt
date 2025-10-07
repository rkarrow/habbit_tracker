package com.example.habbit.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_logs")
data class MoodLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val emoji: String,
    val createdAt: Long = System.currentTimeMillis()
)




