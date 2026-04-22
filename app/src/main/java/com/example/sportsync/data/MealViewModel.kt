package com.example.sportsync.data

import android.annotation.SuppressLint
import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sportsync.AppDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDate.now

class MealViewModel(application: Application) : AndroidViewModel(application) {

    private val mealDao = AppDatabase.getDatabase(application).mealDao()

    // Current date as default
    @SuppressLint("NewApi")
    private val today = now().toString()

    val allMeals = mealDao.getAllMeals().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val totalCaloriesToday = mealDao.getTotalCaloriesForDate(today).stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    // Form fields
    var mealName = mutableStateOf("")
    var calories = mutableStateOf("")
    var protein = mutableStateOf("")
    var carbohydrates = mutableStateOf("")
    var fats = mutableStateOf("")
    var selectedCategory = mutableStateOf("Breakfast")
    var date = mutableStateOf(today)

    var errorMessage = mutableStateOf("")

    val mealCategories = listOf("Breakfast", "Lunch", "Dinner", "Snack")

    fun insertMeal(onSuccess: () -> Unit) {
        val nameVal = mealName.value.trim()
        val caloriesVal = calories.value.trim()
        val proteinVal = protein.value.trim()
        val carbsVal = carbohydrates.value.trim()
        val fatsVal = fats.value.trim()
        val dateVal = date.value.trim()

        if (nameVal.isEmpty() || caloriesVal.isEmpty() || proteinVal.isEmpty()
            || carbsVal.isEmpty() || fatsVal.isEmpty()
        ) {
            errorMessage.value = "All fields are required."
            return
        }

        val caloriesInt = caloriesVal.toIntOrNull()
        val proteinFloat = proteinVal.toFloatOrNull()
        val carbsFloat = carbsVal.toFloatOrNull()
        val fatsFloat = fatsVal.toFloatOrNull()

        if (caloriesInt == null || proteinFloat == null || carbsFloat == null || fatsFloat == null) {
            errorMessage.value = "Please enter valid numbers."
            return
        }

        viewModelScope.launch {
            mealDao.insertMeal(
                Meal(
                    name = nameVal,
                    calories = caloriesInt,
                    protein = proteinFloat,
                    carbohydrates = carbsFloat,
                    fats = fatsFloat,
                    category = selectedCategory.value,
                    date = dateVal
                )
            )
            // Clear form
            mealName.value = ""
            calories.value = ""
            protein.value = ""
            carbohydrates.value = ""
            fats.value = ""
            selectedCategory.value = "Breakfast"
            date.value = today
            errorMessage.value = ""
            onSuccess()
        }
    }

    fun clearError() {
        errorMessage.value = ""
    }
}