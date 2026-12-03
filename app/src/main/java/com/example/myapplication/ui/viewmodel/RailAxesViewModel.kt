package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.RailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RailAxesViewModel(
    private val repository: RailRepository = RailRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RailAxesUiState())
    val uiState: StateFlow<RailAxesUiState> = _uiState.asStateFlow()

    init {
        loadAxesYards()
    }

    fun loadAxesYards() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getRailAxesYards()
            result.fold(
                onSuccess = { list ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            axesYardsList = list,
                            isLoading = false
                        )
                    }
                    applyFilters()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar eixos e pátios do servidor."
                        )
                    }
                }
            )
        }
    }

    private fun applyFilters() {
        val all = _uiState.value.axesYardsList
        val query = _uiState.value.searchQuery
        val filter = _uiState.value.selectedTypeFilter

        val filtered = all.filter { item ->
            val matchesQuery = query.isBlank() ||
                    item.code.contains(query, ignoreCase = true) ||
                    item.name.contains(query, ignoreCase = true) ||
                    item.concessionaire.contains(query, ignoreCase = true) ||
                    item.status.contains(query, ignoreCase = true)

            val matchesType = when (filter) {
                "EIXOS" -> item.isTrunkAxis
                "PATIOS" -> !item.isTrunkAxis
                else -> true
            }

            matchesQuery && matchesType
        }

        _uiState.update { it.copy(filteredAxesYards = filtered) }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        applyFilters()
    }

    fun onTypeFilterSelected(filter: String) {
        _uiState.update { it.copy(selectedTypeFilter = filter) }
        applyFilters()
    }

    fun clearFilters() {
        _uiState.update { it.copy(searchQuery = "", selectedTypeFilter = "TODOS") }
        applyFilters()
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
