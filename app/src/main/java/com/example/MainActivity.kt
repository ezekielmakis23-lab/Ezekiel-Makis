package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DashboardScreen
import com.example.ui.EditorScreen
import com.example.ui.PreviewScreen
import com.example.ui.ResumeViewModel
import com.example.ui.theme.MyApplicationTheme

enum class Screen {
    DASHBOARD,
    EDITOR,
    PREVIEW
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: ResumeViewModel = viewModel()
                var currentScreen by remember { mutableStateOf(Screen.DASHBOARD) }

                // Graceful Back button behavior
                BackHandler(enabled = currentScreen != Screen.DASHBOARD) {
                    currentScreen = when (currentScreen) {
                        Screen.PREVIEW -> Screen.EDITOR
                        Screen.EDITOR -> Screen.DASHBOARD
                        else -> Screen.DASHBOARD
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (currentScreen) {
                        Screen.DASHBOARD -> {
                            DashboardScreen(
                                viewModel = viewModel,
                                onEditProfile = { id ->
                                    viewModel.selectProfile(id)
                                    currentScreen = Screen.EDITOR
                                },
                                onPreviewProfile = { id ->
                                    viewModel.selectProfile(id)
                                    currentScreen = Screen.PREVIEW
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        Screen.EDITOR -> {
                            EditorScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = Screen.DASHBOARD },
                                onPreview = { currentScreen = Screen.PREVIEW },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        Screen.PREVIEW -> {
                            PreviewScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = Screen.EDITOR },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
