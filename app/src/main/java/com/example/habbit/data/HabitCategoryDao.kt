package com.example.habbit.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface HabitCategoryDao {
    @Query("SELECT * FROM habit_categories ORDER BY name ASC")
    fun getAllCategories(): LiveData<List<HabitCategory>>

    @Query("SELECT * FROM habit_categories WHERE id = :id")
    suspend fun getCategoryById(id: Long): HabitCategory?

    @Insert
    suspend fun insertCategory(category: HabitCategory): Long

    @Update
    suspend fun updateCategory(category: HabitCategory)

    @Delete
    suspend fun deleteCategory(category: HabitCategory)

    @Query("DELETE FROM habit_categories")
    suspend fun deleteAllCategories()
}






