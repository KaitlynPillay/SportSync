package com.example.sportsync

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutListScreen(
    viewModel: WorkoutViewModel,
    onAddWorkout: () -> Unit,
    onAddCategory: () -> Unit,
    onNavigateToMeals: () -> Unit
) {
    val workouts by viewModel.workouts.collectAsState()
    val categories by viewModel.categories.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Workouts") },
                actions = {
                    TextButton(onClick = onNavigateToMeals) {
                        Text("Nutrition", color = Color(0xFFff8ea1))
                    }
                }
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = onAddCategory,
                    containerColor = Color(0xFFff8ea1)
                ) {
                    Text("+Cat", fontSize = 10.sp, color = Color.White)
                }
                Spacer(modifier = Modifier.height(8.dp))
                FloatingActionButton(
                    onClick = onAddWorkout,
                    containerColor = Color(0xFFff8ea1)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Workout", tint = Color.White)
                }
            }
        }
    ) { innerPadding ->
        if (workouts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("No workouts yet. Tap + to add one!", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(workouts) { workout ->
                    val categoryName = categories.find { it.id == workout.categoryId }?.name ?: "Unknown"
                    WorkoutCard(workout = workout, categoryName = categoryName)
                }
            }
        }
    }
}

@Composable
fun WorkoutCard(workout: Workout, categoryName: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(workout.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Category: $categoryName", fontSize = 13.sp, color = Color.Gray)
            Text("Goal: ${workout.goal}", fontSize = 13.sp, color = Color.Gray)
            Text("Duration: ${workout.duration}", fontSize = 13.sp, color = Color.Gray)
            Text("Sets: ${workout.sets}  |  Reps: ${workout.reps}", fontSize = 13.sp, color = Color.Gray)
            Text("Date: ${workout.date}", fontSize = 13.sp, color = Color.Gray)
            if (workout.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Notes: ${workout.notes}", fontSize = 13.sp, color = Color.Gray)
            }
        }
    }
}