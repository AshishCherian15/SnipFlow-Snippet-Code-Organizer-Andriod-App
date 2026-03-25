package com.example.codesnippetorganizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.codesnippetorganizer.ui.screens.AppNavGraph
import com.example.codesnippetorganizer.ui.theme.CodeSnippetOrganizerTheme
import com.example.codesnippetorganizer.ui.viewmodel.SnippetViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: SnippetViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Read persisted theme setting from ViewModel
            val themeMode by viewModel.themeMode.collectAsState()

            val darkTheme = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme() // "system" or default
            }

            CodeSnippetOrganizerTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AppNavGraph(navController = navController, viewModel = viewModel)
                }
            }
        }
    }
}

