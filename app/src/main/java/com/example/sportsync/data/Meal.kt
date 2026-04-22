package com.example.sportsync.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "meals")
data class Meal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val calories: Int,
    val protein: Float,
    val carbohydrates: Float,
    val fats: Float,
    val category: String,
    val date: String
)