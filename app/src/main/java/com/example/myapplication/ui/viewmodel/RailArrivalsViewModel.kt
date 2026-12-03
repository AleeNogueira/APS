package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.TrainArrivalItem
import com.example.myapplication.data.repository.RailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RailArrivalsViewModel(
    private val repository: RailRepository = RailRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RailArrivalsUiState())
    val uiState: StateFlow<RailArrivalsUiState> = _uiState.asStateFlow()

    init {
        loadArrivals()
    }

    fun loadArrivals() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val locosResult = repository.getLocomotives()
            val locosList = locosResult.getOrDefault(emptyList())

            val result = repository.getRailArrivals()
            result.fold(
                onSuccess = { list ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            arrivalsList = list,
                            allLocomotives = locosList,
                            isLoading = false
                        )
                    }
                    applyFilters()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar programação de chegadas do servidor."
                        )
                    }
                }
            )
        }
    }

    private fun applyFilters() {
        val all = _uiState.value.arrivalsList
        val query = _uiState.value.searchQuery
        val statusFilter = _uiState.value.selectedStatusFilter

        val filtered = all.filter { item ->
            val matchesQuery = query.isBlank() ||
                    item.locomotiveCode.contains(query, ignoreCase = true) ||
                    item.trainPrefix.contains(query, ignoreCase = true) ||
                    item.destinationTerminal.contains(query, ignoreCase = true) ||
                    item.status.contains(query, ignoreCase = true)

            val matchesStatus = statusFilter == null || item.status.equals(statusFilter, ignoreCase = true)

            matchesQuery && matchesStatus
        }

        _uiState.update { it.copy(filteredArrivals = filtered) }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        applyFilters()
    }

    fun onStatusFilterSelected(status: String?) {
        val newStatus = if (_uiState.value.selectedStatusFilter == status) null else status
        _uiState.update { it.copy(selectedStatusFilter = newStatus) }
        applyFilters()
    }

    fun clearFilters() {
        _uiState.update { it.copy(searchQuery = "", selectedStatusFilter = null) }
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

    fun openEditDialog(item: TrainArrivalItem) {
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

    fun saveArrival(
        locomotiveCode: String,
        trainPrefix: String,
        startHour: String,
        endHour: String,
        wagonsCountStr: String,
        weightStr: String,
        destinationTerminal: String,
        status: String
    ) {
        val wagonsCount = wagonsCountStr.toIntOrNull() ?: 120
        val weight = weightStr.toDoubleOrNull() ?: 12000.0

        if (locomotiveCode.isBlank() || trainPrefix.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Informe o código da locomotiva e o prefixo da composição.") }
            return
        }

        val isEditMode = _uiState.value.itemToEdit != null
        val id = _uiState.value.itemToEdit?.id ?: System.currentTimeMillis()

        val item = TrainArrivalItem(
            id = id,
            locomotiveCode = locomotiveCode.trim().uppercase(),
            trainPrefix = trainPrefix.trim().uppercase(),
            startHour = startHour.ifBlank { "08:00" },
            endHour = endHour.ifBlank { "12:00" },
            wagonsCount = wagonsCount,
            totalWeightTons = weight,
            destinationTerminal = destinationTerminal.ifBlank { "Moega Subterrânea T39 – Corredor Exportação" },
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (isEditMode) {
                repository.updateRailArrival(item)
            } else {
                repository.addRailArrival(item)
            }

            result.fold(
                onSuccess = {
                    val msg = if (isEditMode) {
                        "Janela de chegada atualizada no servidor (REST PUT)!"
                    } else {
                        "Janela de chegada cadastrada no servidor (REST POST)!"
                    }
                    _uiState.update {
                        it.copy(
                            showAddOrEditDialog = false,
                            itemToEdit = null,
                            isLoading = false,
                            successMessage = msg
                        )
                    }
                    loadArrivals()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao salvar janela de chegada no servidor."
                        )
                    }
                }
            )
        }
    }

    fun deleteArrival(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteRailArrival(id)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Janela de chegada $id removida do servidor (REST DELETE)!"
                        )
                    }
                    loadArrivals()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao remover janela de chegada."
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
