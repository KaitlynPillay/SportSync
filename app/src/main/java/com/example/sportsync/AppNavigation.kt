package com.example.sportsync

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sportsync.data.AuthViewModel


@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val workoutViewModel: WorkoutViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    authViewModel.clearErrors()
                    navController.navigate("register")
                },
                onLoginSuccess = {
                    navController.navigate("workoutList") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("register") {
            RegistrationScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    authViewModel.clearErrors()
                    navController.navigate("login")
                }
            )
        }
        composable("workoutList") {
            WorkoutListScreen(
                viewModel = workoutViewModel,
                onAddWorkout = { navController.navigate("addWorkout") },
                onAddCategory = { navController.navigate("addCategory") }
            )
        }
        composable("addWorkout") {
            AddWorkoutScreen(
                viewModel = workoutViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("addCategory") {
            AddCategoryScreen(
                viewModel = workoutViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}