package com.example.a220886_niknurulaliaa_sirnelson_project2

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController


@Composable
fun AppNavigation(viewModel: SwiftBiteViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            if (currentRoute != "setup") {
                BottomMenu(navController)
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (viewModel.isProfileSetup) "dashboard" else "setup",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("setup") {
                SetupScreen(
                    viewModel = viewModel,
                    onSetupComplete = {
                        navController.navigate("dashboard") {
                            popUpTo("setup") { inclusive = true }
                        }
                    }
                )
            }
            composable("dashboard") {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToAddFood = { navController.navigate("add_food") },
                    onNavigateToDetail = { index ->
                        navController.navigate("food_detail/$index")
                    },
                    onNavigateToSteps = { navController.navigate("steps") }
                )
            }
            composable("add_food") {
                AddFoodScreen(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("profile") {
                ProfileScreen(viewModel = viewModel)
            }
            composable("history") {
                FoodHistoryScreen(viewModel)
            }
            composable("food_detail/{index}") { backStackEntry ->
                val index = backStackEntry.arguments?.getString("index")!!.toInt()
                FoodDetailScreen(food = viewModel.foodLog[index])
            }
            // ✅ NEW: Step Tracker Screen
            composable("steps") {
                StepTrackerScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun BottomMenu(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, "Home") },
            label = { Text("Home") },
            selected = currentRoute == "dashboard",
            onClick = { if (currentRoute != "dashboard") navController.navigate("dashboard") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.DateRange, "History") },
            label = { Text("History") },
            selected = currentRoute == "history",
            onClick = { if (currentRoute != "history") navController.navigate("history") }
        )
        // ✅ NEW: Steps tab in bottom nav
        NavigationBarItem(
            icon = { Icon(Icons.Default.DirectionsWalk, "Steps") },
            label = { Text("Steps") },
            selected = currentRoute == "steps",
            onClick = { if (currentRoute != "steps") navController.navigate("steps") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, "Profile") },
            label = { Text("Profile") },
            selected = currentRoute == "profile",
            onClick = { if (currentRoute != "profile") navController.navigate("profile") }
        )
    }
}