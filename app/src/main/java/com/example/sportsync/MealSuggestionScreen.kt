package com.example.sportsync

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MealSuggestion(
    val name: String,
    val description: String,
    val requiredIngredients: List<String>
)

val mealDatabase = listOf(
    MealSuggestion(
        name = "Chicken and Rice Bowl",
        description = "A simple and filling meal with lean protein and carbs.",
        requiredIngredients = listOf("chicken", "rice")
    ),
    MealSuggestion(
        name = "Chicken and Spinach Stir Fry",
        description = "A healthy stir fry packed with protein and greens.",
        requiredIngredients = listOf("chicken", "spinach")
    ),
    MealSuggestion(
        name = "Scrambled Eggs and Spinach",
        description = "Quick and nutritious breakfast or light meal.",
        requiredIngredients = listOf("eggs", "spinach")
    ),
    MealSuggestion(
        name = "Egg Fried Rice",
        description = "Classic fried rice with eggs, great for using leftover rice.",
        requiredIngredients = listOf("eggs", "rice")
    ),
    MealSuggestion(
        name = "Chicken Omelette",
        description = "Protein-packed omelette with chicken filling.",
        requiredIngredients = listOf("chicken", "eggs")
    ),
    MealSuggestion(
        name = "Spinach and Rice",
        description = "Simple and healthy side dish or light meal.",
        requiredIngredients = listOf("spinach", "rice")
    ),
    MealSuggestion(
        name = "Chicken, Rice and Spinach Bowl",
        description = "A complete balanced meal with protein, carbs and greens.",
        requiredIngredients = listOf("chicken", "rice", "spinach")
    ),
    MealSuggestion(
        name = "Egg, Spinach and Rice Bowl",
        description = "Nutritious bowl with eggs over rice and wilted spinach.",
        requiredIngredients = listOf("eggs", "rice", "spinach")
    ),
    MealSuggestion(
        name = "Chicken Egg and Rice Skillet",
        description = "One pan meal combining chicken, eggs and rice.",
        requiredIngredients = listOf("chicken", "eggs", "rice")
    ),
    MealSuggestion(
        name = "Full Protein Bowl",
        description = "The ultimate balanced meal with all your ingredients.",
        requiredIngredients = listOf("chicken", "eggs", "rice", "spinach")
    )
)

fun getSuggestions(userIngredients: List<String>): List<MealSuggestion> {
    val normalised = userIngredients.map { it.lowercase().trim() }
    return mealDatabase.filter { meal ->
        meal.requiredIngredients.all { required ->
            normalised.any { it.contains(required) || required.contains(it) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealSuggestionScreen(onNavigateBack: () -> Unit) {
    var ingredientInput by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf(listOf<String>()) }
    var suggestions by remember { mutableStateOf(listOf<MealSuggestion>()) }
    var searched by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meal Suggestions") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                "What ingredients do you have?",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Add your available ingredients and we'll find meals you can make.",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Input row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = ingredientInput,
                    onValueChange = { ingredientInput = it },
                    label = { Text("Add ingredient") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(
                    onClick = {
                        val trimmed = ingredientInput.trim()
                        if (trimmed.isNotEmpty() && !ingredients.map { it.lowercase() }
                                .contains(trimmed.lowercase())) {
                            ingredients = ingredients + trimmed
                            ingredientInput = ""
                            errorMessage = ""
                            searched = false
                        }
                    }
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add ingredient",
                        tint = Color(0xFFff8ea1)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Ingredient chips
            if (ingredients.isNotEmpty()) {
                Text("Your ingredients:", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))

                ingredients.chunked(3).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        rowItems.forEach { ingredient ->
                            InputChip(
                                selected = false,
                                onClick = {},
                                label = { Text(ingredient) },
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            ingredients = ingredients - ingredient
                                            searched = false
                                        },
                                        modifier = Modifier.size(18.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Remove",
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = Color.Red, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        if (ingredients.isEmpty()) {
                            errorMessage = "Please add at least one ingredient."
                            return@Button
                        }
                        suggestions = getSuggestions(ingredients)
                        searched = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFff8ea1)
                    )
                ) {
                    Text("Find Meals", fontSize = 16.sp)
                }
            }

            // Results
            if (searched) {
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                if (suggestions.isEmpty()) {
                    Text(
                        "No meals found with those ingredients. Try adding more!",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                } else {
                    Text(
                        "${suggestions.size} meal${if (suggestions.size > 1) "s" else ""} found",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    suggestions.forEach { meal ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(meal.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(meal.description, fontSize = 13.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Needs: ${meal.requiredIngredients.joinToString(", ")}",
                                    fontSize = 12.sp,
                                    color = Color(0xFFff8ea1)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}