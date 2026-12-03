package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.TruckAppointment
import com.example.myapplication.data.repository.HighwayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HighwaySchedulesViewModel(
    private val repository: HighwayRepository = HighwayRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HighwaySchedulesUiState())
    val uiState: StateFlow<HighwaySchedulesUiState> = _uiState.asStateFlow()

    init {
        loadAppointments()
        viewModelScope.launch {
            // Sincronização Reativa Bidirecional (RN018)
            repository.appointmentsFlow.collect { appointments ->
                _uiState.update { currentState ->
                    currentState.copy(
                        appointmentsList = appointments.sortedWith(compareBy({ it.lineNumber }, { it.startSlot }))
                    )
                }
                applyFilters()
            }
        }
    }

    fun loadAppointments() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val linesResult = repository.getHighwayLines()
            val linesList = linesResult.getOrDefault(emptyList())

            val result = repository.getAppointments()
            result.fold(
                onSuccess = { list ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            appointmentsList = list.sortedWith(compareBy({ it.lineNumber }, { it.startSlot })),
                            allLines = linesList,
                            isLoading = false
                        )
                    }
                    applyFilters()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar agendamentos rodoviários."
                        )
                    }
                }
            )
        }
    }

    private fun applyFilters() {
        val all = _uiState.value.appointmentsList
        val query = _uiState.value.searchQuery
        val dirFilter = _uiState.value.selectedDirectionFilter

        val filtered = all.filter { item ->
            val matchesQuery = query.isBlank() ||
                    item.truckCode.contains(query, ignoreCase = true) ||
                    item.plateAndFleet.contains(query, ignoreCase = true) ||
                    "LINHA-%03d".format(item.lineNumber).contains(query, ignoreCase = true) ||
                    item.carrierName.contains(query, ignoreCase = true) ||
                    item.cargoName.contains(query, ignoreCase = true)

            val matchesDirection = when (dirFilter) {
                "DESCARGA" -> !item.isReturnCargo && !item.status.equals("CONCLUIDO", ignoreCase = true)
                "RETORNO" -> item.isReturnCargo && !item.status.equals("CONCLUIDO", ignoreCase = true)
                "CONCLUIDO" -> item.status.equals("CONCLUIDO", ignoreCase = true)
                else -> true
            }

            matchesQuery && matchesDirection
        }

        _uiState.update { it.copy(filteredAppointments = filtered) }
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

    fun openEditDialog(item: TruckAppointment) {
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

    fun saveAppointment(
        truckCodeInput: String,
        plateAndFleet: String,
        carrierName: String,
        cargoName: String,
        isReturnCargo: Boolean,
        startSlot: Int,
        endSlot: Int,
        lineNumber: Int
    ) {
        val rawCode = truckCodeInput.trim().uppercase()
        val formattedCode = if (rawCode.startsWith("TRK-")) rawCode else "TRK-$rawCode"

        if (plateAndFleet.isBlank() || carrierName.isBlank() || cargoName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Preencha todos os campos obrigatórios (Placa, Transportadora e Carga).") }
            return
        }

        if (startSlot >= endSlot) {
            _uiState.update { it.copy(errorMessage = "O slot inicial deve ser menor que o slot final.") }
            return
        }

        val isEditMode = _uiState.value.itemToEdit != null
        val id = _uiState.value.itemToEdit?.id ?: System.currentTimeMillis()

        val appointment = TruckAppointment(
            id = id,
            truckCode = formattedCode,
            plateAndFleet = plateAndFleet.trim(),
            carrierName = carrierName.trim(),
            cargoName = cargoName.trim(),
            isReturnCargo = isReturnCargo,
            startSlot = startSlot,
            endSlot = endSlot,
            lineNumber = lineNumber
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (isEditMode) {
                repository.updateAppointment(appointment)
            } else {
                repository.addAppointment(appointment)
            }

            result.fold(
                onSuccess = {
                    val msg = if (isEditMode) {
                        "Agendamento $formattedCode na LINHA-%03d atualizado no servidor (REST PUT)!".format(lineNumber)
                    } else {
                        "Agendamento $formattedCode na LINHA-%03d cadastrado no servidor (REST POST)!".format(lineNumber)
                    }
                    _uiState.update {
                        it.copy(
                            showAddOrEditDialog = false,
                            itemToEdit = null,
                            isLoading = false,
                            successMessage = msg
                        )
                    }
                    loadAppointments()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao salvar agendamento rodoviário."
                        )
                    }
                }
            )
        }
    }

    fun deleteAppointment(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteAppointment(id)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Agendamento rodoviário removido do servidor (REST DELETE)!"
                        )
                    }
                    loadAppointments()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao remover agendamento."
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
