package com.example.sportsync

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val categoryDao = AppDatabase.getDatabase(application).categoryDao()
    private val workoutDao = AppDatabase.getDatabase(application).workoutDao()

    // All categories and workouts as state
    val categories = categoryDao.getAllCategories().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val workouts = workoutDao.getAllWorkouts().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // Category form fields
    var categoryName = mutableStateOf("")
    var categoryDescription = mutableStateOf("")

    // Workout form fields
    var workoutName = mutableStateOf("")
    var selectedCategory = mutableStateOf<Category?>(null)
    var goal = mutableStateOf("")
    var duration = mutableStateOf("")
    var sets = mutableStateOf("")
    var reps = mutableStateOf("")
    var notes = mutableStateOf("")
    var date = mutableStateOf("")

    // Error message
    var errorMessage = mutableStateOf("")

    fun insertCategory(onSuccess: () -> Unit) {
        val nameVal = categoryName.value.trim()

        if (nameVal.isEmpty()) {
            errorMessage.value = "Category name is required."
            return
        }

        viewModelScope.launch {
            categoryDao.insertCategory(
                Category(
                    name = nameVal,
                    description = categoryDescription.value.trim()
                )
            )
            categoryName.value = ""
            categoryDescription.value = ""
            errorMessage.value = ""
            onSuccess()
        }
    }

    fun insertWorkout(onSuccess: () -> Unit) {
        val nameVal = workoutName.value.trim()
        val category = selectedCategory.value
        val goalVal = goal.value.trim()
        val durationVal = duration.value.trim()
        val setsVal = sets.value.trim()
        val repsVal = reps.value.trim()
        val dateVal = date.value.trim()

        if (nameVal.isEmpty() || goalVal.isEmpty() || durationVal.isEmpty()
            || setsVal.isEmpty() || repsVal.isEmpty() || dateVal.isEmpty()
        ) {
            errorMessage.value = "All fields except notes are required."
            return
        }

        if (category == null) {
            errorMessage.value = "Please select a category."
            return
        }

        viewModelScope.launch {
            workoutDao.insertWorkout(
                Workout(
                    name = nameVal,
                    categoryId = category.id,
                    goal = goalVal,
                    duration = durationVal,
                    sets = setsVal,
                    reps = repsVal,
                    notes = notes.value.trim(),
                    date = dateVal
                )
            )
            // Clear form
            workoutName.value = ""
            selectedCategory.value = null
            goal.value = ""
            duration.value = ""
            sets.value = ""
            reps.value = ""
            notes.value = ""
            date.value = ""
            errorMessage.value = ""
            onSuccess()
        }
    }

    fun clearError() {
        errorMessage.value = ""
    }
}