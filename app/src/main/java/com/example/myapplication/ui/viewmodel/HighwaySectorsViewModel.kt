package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.HighwayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HighwaySectorsViewModel(
    private val repository: HighwayRepository = HighwayRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HighwaySectorsUiState())
    val uiState: StateFlow<HighwaySectorsUiState> = _uiState.asStateFlow()

    init {
        loadHighwaySectors()
    }

    fun loadHighwaySectors() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getHighwaySectors()
            result.fold(
                onSuccess = { list ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            sectorsList = list,
                            isLoading = false
                        )
                    }
                    applyFilters()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar setores logísticos do servidor."
                        )
                    }
                }
            )
        }
    }

    private fun applyFilters() {
        val all = _uiState.value.sectorsList
        val query = _uiState.value.searchQuery

        val filtered = all.filter { sector ->
            query.isBlank() ||
                    sector.code.contains(query, ignoreCase = true) ||
                    sector.name.contains(query, ignoreCase = true) ||
                    sector.accessHighway.contains(query, ignoreCase = true) ||
                    sector.docksRange.contains(query, ignoreCase = true) ||
                    sector.status.contains(query, ignoreCase = true)
        }

        _uiState.update { it.copy(filteredSectors = filtered) }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        applyFilters()
    }

    fun clearFilters() {
        _uiState.update { it.copy(searchQuery = "") }
        applyFilters()
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
