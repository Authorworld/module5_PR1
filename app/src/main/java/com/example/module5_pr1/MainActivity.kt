package com.example.module5_pr1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DiaryApp()
            }
        }
    }
}

sealed class Screen {
    object List : Screen()
    data class Edit(val fileName: String? = null) : Screen()
}

@Composable
fun DiaryApp() {
    val viewModel: DiaryViewModel = viewModel()
    var currentScreen by remember { mutableStateOf<Screen>(Screen.List) }

    when (val screen = currentScreen) {
        is Screen.List -> DiaryListScreen(
            viewModel = viewModel,
            onNewEntry = { currentScreen = Screen.Edit(null) },
            onOpenEntry = { fileName -> currentScreen = Screen.Edit(fileName) }
        )
        is Screen.Edit -> DiaryEditScreen(
            viewModel = viewModel,
            fileName = screen.fileName,
            onBack = { currentScreen = Screen.List }
        )
    }
}