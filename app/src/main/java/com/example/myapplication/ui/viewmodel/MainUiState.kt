package com.example.myapplication.ui.viewmodel

import com.example.myapplication.ui.navigation.Screen

data class MainUiState(
    val currentScreen: Screen = Screen.Lineup,
    val isApiOnline: Boolean = true,
    val isLoading: Boolean = false,
    val statusMessage: String? = null
) {
    val connectionPillText: String
        get() = if (isApiOnline) "● API Online (LineupBackend)" else "● Modo Local / Offline"
}
