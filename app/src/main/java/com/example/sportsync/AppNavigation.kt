package com.example.sportsync

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            loginScreen(
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            registrationScreen(
                onNavigateToLogin = { navController.navigate("login") }
            )
        }
    }
}