package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.HighwayCargoItem
import com.example.myapplication.data.repository.HighwayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HighwayCargosViewModel(
    private val repository: HighwayRepository = HighwayRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HighwayCargosUiState())
    val uiState: StateFlow<HighwayCargosUiState> = _uiState.asStateFlow()

    init {
        loadHighwayCargos()
    }

    fun loadHighwayCargos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getHighwayCargos()
            result.fold(
                onSuccess = { list ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            cargosList = list,
                            isLoading = false
                        )
                    }
                    applyFilters()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar catálogo de cargas rodoviárias."
                        )
                    }
                }
            )
        }
    }

    private fun applyFilters() {
        val all = _uiState.value.cargosList
        val query = _uiState.value.searchQuery
        val dirFilter = _uiState.value.selectedDirectionFilter

        val filtered = all.filter { item ->
            val matchesQuery = query.isBlank() ||
                    item.cargoCode.contains(query, ignoreCase = true) ||
                    item.cargoName.contains(query, ignoreCase = true) ||
                    item.equipmentType.contains(query, ignoreCase = true)

            val matchesDirection = when (dirFilter) {
                "DESCARGA" -> !item.isReturnCargo
                "RETORNO" -> item.isReturnCargo
                else -> true
            }

            matchesQuery && matchesDirection
        }

        _uiState.update { it.copy(filteredCargos = filtered) }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        applyFilters()
    }

    fun onDirectionFilterSelected(filter: String?) {
        val newFilter = if (_uiState.value.selectedDirectionFilter == filter) null else filter
        _uiState.update { it.copy(selectedDirectionFilter = newFilter) }
        applyFilters()
    }

    fun clearFilters() {
        _uiState.update { it.copy(searchQuery = "", selectedDirectionFilter = null) }
        applyFilters()
    }

    fun openAddDialog() {
        _uiState.update {
            it.copy(
                showAddOrEditDialog = true,
                itemToEdit = null,
                errorMessage = null
            )
        }
    }

    fun openEditDialog(item: HighwayCargoItem) {
        _uiState.update {
            it.copy(
                showAddOrEditDialog = true,
                itemToEdit = item,
                errorMessage = null
            )
        }
    }

    fun dismissDialog() {
        _uiState.update {
            it.copy(
                showAddOrEditDialog = false,
                itemToEdit = null,
                errorMessage = null
            )
        }
    }

    fun saveHighwayCargo(
        cargoCodeInput: String,
        cargoName: String,
        equipmentType: String,
        dwellSlotsStr: String,
        isReturnCargo: Boolean
    ) {
        val rawCode = cargoCodeInput.trim().uppercase()
        val formattedCode = if (rawCode.startsWith("CRG-ROD-")) rawCode else "CRG-ROD-$rawCode"

        if (cargoName.isBlank() || equipmentType.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Preencha todos os campos obrigatórios (Nome da Carga e Equipamento).") }
            return
        }

        val dwellSlots = dwellSlotsStr.toIntOrNull()
        if (dwellSlots == null || dwellSlots <= 0) {
            _uiState.update { it.copy(errorMessage = "Informe um Dwell Time em slots válido (número inteiro positivo).") }
            return
        }

        val isEditMode = _uiState.value.itemToEdit != null
        val item = HighwayCargoItem(
            cargoCode = formattedCode,
            cargoName = cargoName.trim(),
            equipmentType = equipmentType.trim(),
            dwellTimeSlots = dwellSlots,
            isReturnCargo = isReturnCargo
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (isEditMode) {
                repository.updateHighwayCargo(item)
            } else {
                repository.addHighwayCargo(item)
            }

            result.fold(
                onSuccess = {
                    val msg = if (isEditMode) {
                        "Carga rodoviária $formattedCode atualizada no servidor (REST PUT)!"
                    } else {
                        "Carga rodoviária $formattedCode cadastrada no servidor (REST POST)!"
                    }
                    _uiState.update {
                        it.copy(
                            showAddOrEditDialog = false,
                            itemToEdit = null,
                            isLoading = false,
                            successMessage = msg
                        )
                    }
                    loadHighwayCargos()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao salvar perfil de carga rodoviária."
                        )
                    }
                }
            )
        }
    }

    fun deleteHighwayCargo(cargoCode: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteHighwayCargo(cargoCode)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Perfil de carga rodoviária $cargoCode removido do servidor (REST DELETE)!"
                        )
                    }
                    loadHighwayCargos()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao remover carga rodoviária."
                        )
                    }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
