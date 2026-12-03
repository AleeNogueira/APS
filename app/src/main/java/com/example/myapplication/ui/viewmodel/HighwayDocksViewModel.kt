package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.HighwayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HighwayDocksViewModel(
    private val repository: HighwayRepository = HighwayRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HighwayDocksUiState())
    val uiState: StateFlow<HighwayDocksUiState> = _uiState.asStateFlow()

    init {
        loadHighwayLines()
    }

    fun loadHighwayLines() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getHighwayLines()
            result.fold(
                onSuccess = { list ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            linesList = list,
                            isLoading = false
                        )
                    }
                    applyFilters()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar docas rodoviárias do servidor."
                        )
                    }
                }
            )
        }
    }

    private fun applyFilters() {
        val all = _uiState.value.linesList
        val query = _uiState.value.searchQuery
        val sectorFilter = _uiState.value.selectedSectorFilter
        val cargoFilter = _uiState.value.selectedCargoFilter

        val filtered = all.filter { line ->
            val matchesQuery = query.isBlank() ||
                    line.lineCode.contains(query, ignoreCase = true) ||
                    "LINHA-%03d".format(line.lineNumber).contains(query, ignoreCase = true) ||
                    line.lineNumber.toString() == query.trim() ||
                    line.sectorName.contains(query, ignoreCase = true) ||
                    line.cargoProfile.contains(query, ignoreCase = true)

            val matchesSector = sectorFilter == null || line.sectorName.equals(sectorFilter, ignoreCase = true)
            val matchesCargo = cargoFilter == null || line.cargoProfile.contains(cargoFilter, ignoreCase = true)

            matchesQuery && matchesSector && matchesCargo
        }

        _uiState.update { it.copy(filteredLines = filtered) }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        applyFilters()
    }

    fun onSectorFilterSelected(sector: String?) {
        val newSector = if (_uiState.value.selectedSectorFilter == sector) null else sector
        _uiState.update { it.copy(selectedSectorFilter = newSector) }
        applyFilters()
    }

    fun onCargoFilterSelected(cargo: String?) {
        val newCargo = if (_uiState.value.selectedCargoFilter == cargo) null else cargo
        _uiState.update { it.copy(selectedCargoFilter = newCargo) }
        applyFilters()
    }

    fun clearFilters() {
        _uiState.update { it.copy(searchQuery = "", selectedSectorFilter = null, selectedCargoFilter = null) }
        applyFilters()
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
