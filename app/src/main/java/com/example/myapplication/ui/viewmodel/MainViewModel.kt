package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.remote.BackendApiClient
import com.example.myapplication.ui.navigation.Screen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val apiClient: BackendApiClient = BackendApiClient
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        testConnection()
    }

    fun selectScreen(screen: Screen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun loadAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null) }
            try {
                // Sincroniza e recarrega dados REST dos módulos
                apiClient.fetchPortCargos()
                apiClient.fetchRegisteredVessels()
                apiClient.fetchRailBranches()
                apiClient.fetchHighwayLines()
                apiClient.fetchHighwaySectors()

                delay(300)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isApiOnline = true,
                        statusMessage = "Todos os módulos sincronizados com o servidor REST!"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isApiOnline = false,
                        statusMessage = "Aviso: Operando em modo offline / local."
                    )
                }
            }
        }
    }

    fun testConnection() {
        viewModelScope.launch {
            try {
                apiClient.fetchPortCargos()
                _uiState.update { it.copy(isApiOnline = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isApiOnline = false) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
