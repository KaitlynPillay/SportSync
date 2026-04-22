package com.example.sportsync.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    @Insert
    suspend fun insertMeal(meal: Meal)

    @Query("SELECT * FROM meals ORDER BY date DESC")
    fun getAllMeals(): Flow<List<Meal>>

    @Query("SELECT * FROM meals WHERE date = :date ORDER BY category ASC")
    fun getMealsByDate(date: String): Flow<List<Meal>>

    @Query("SELECT SUM(calories) FROM meals WHERE date = :date")
    fun getTotalCaloriesForDate(date: String): Flow<Int?>
}