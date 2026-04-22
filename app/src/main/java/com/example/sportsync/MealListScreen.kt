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
import com.example.sportsync.data.Meal
import com.example.sportsync.data.MealViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealListScreen(
    viewModel: MealViewModel,
    onAddMeal: () -> Unit,
    onNavigateToSuggestions: () -> Unit
) {
    val meals by viewModel.allMeals.collectAsState()
    val totalCalories by viewModel.totalCaloriesToday.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nutrition Tracker") },
                actions = {
                    TextButton(onClick = onNavigateToSuggestions) {
                        Text("Suggest Meals", color = Color(0xFFff8ea1))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMeal,
                containerColor = Color(0xFFff8ea1)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Meal", tint = Color.White)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Daily calories summary card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFff8ea1).copy(alpha = 0.15f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Today's Calories", fontSize = 14.sp, color = Color.Gray)
                    Text(
                        text = "${totalCalories ?: 0} kcal",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFff8ea1)
                    )
                }
            }

            if (meals.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No meals logged yet. Tap + to add one!", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(meals) { meal ->
                        MealCard(meal = meal)
                    }
                }
            }
        }
    }
}

@Composable
fun MealCard(meal: Meal) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(meal.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("${meal.calories} kcal", fontSize = 16.sp, color = Color(0xFFff8ea1), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "${meal.category}  •  ${meal.date}",
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MacroChip(label = "Protein", value = "${meal.protein}g")
                MacroChip(label = "Carbs", value = "${meal.carbohydrates}g")
                MacroChip(label = "Fats", value = "${meal.fats}g")
            }
        }
    }
}

@Composable
fun MacroChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(label, fontSize = 11.sp, color = Color.Gray)
    }
}