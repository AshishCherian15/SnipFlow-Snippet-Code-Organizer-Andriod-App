package com.example.codesnippetorganizer.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.codesnippetorganizer.ui.viewmodel.SnippetViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    viewModel: SnippetViewModel
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        // Splash
        composable("splash") {
            SplashScreen(onDone = {
                navController.navigate(if (isLoggedIn) "dashboard" else "login") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }

        // Login
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // Dashboard
        composable("dashboard") {
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToAdd = { navController.navigate("add_snippet") },
                onNavigateToDetail = { id -> navController.navigate("snippet_detail/$id") },
                onNavigateToProfile = { navController.navigate("profile") },
                onNavigateToCollections = { navController.navigate("collections") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToAbout = { navController.navigate("about") }
            )
        }

        // Add / Edit Snippet
        composable(
            route = "add_snippet?snippetId={snippetId}",
            arguments = listOf(navArgument("snippetId") { 
                type = NavType.IntType 
                defaultValue = -1 
            })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("snippetId") ?: -1
            AddSnippetScreen(
                viewModel = viewModel,
                snippetId = if (id == -1) null else id,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Snippet Detail
        composable(
            route = "snippet_detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: return@composable
            SnippetDetailScreen(
                snippetId = id,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSnapCode = { snippetId -> navController.navigate("snapcode/$snippetId") },
                onNavigateToEdit = { snippetId -> navController.navigate("add_snippet?snippetId=$snippetId") }
            )
        }

        // SnapCode (Code-to-Image)
        composable(
            route = "snapcode/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: return@composable
            val currentSnippet by viewModel.currentSnippet.collectAsState()
            currentSnippet?.let { snippet ->
                SnapCodeScreen(snippet = snippet, onNavigateBack = { navController.popBackStack() })
            }
        }

        // Profile
        composable("profile") {
            ProfileScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("dashboard") { inclusive = true }
                    }
                }
            )
        }

        // Collections
        composable("collections") {
            CollectionsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Settings
        composable("settings") {
            SettingsScreen(viewModel = viewModel, onNavigateBack = { navController.popBackStack() })
        }

        // About
        composable("about") {
            AboutScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
