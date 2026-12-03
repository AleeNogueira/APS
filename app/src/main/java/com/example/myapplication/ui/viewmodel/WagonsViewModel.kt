package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.WagonItem
import com.example.myapplication.data.repository.RailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WagonsViewModel(
    private val repository: RailRepository = RailRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WagonsUiState())
    val uiState: StateFlow<WagonsUiState> = _uiState.asStateFlow()

    fun loadData(initialLocomotiveCode: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val locosResult = repository.getLocomotives()
            locosResult.fold(
                onSuccess = { locos ->
                    val targetCode = initialLocomotiveCode ?: _uiState.value.selectedLocomotiveCode.ifBlank {
                        locos.firstOrNull()?.code ?: "LOC-01"
                    }
                    _uiState.update {
                        it.copy(
                            allLocomotives = locos,
                            selectedLocomotiveCode = targetCode
                        )
                    }
                    fetchWagonsForSelectedLocomotive(targetCode)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar locomotivas."
                        )
                    }
                }
            )
        }
    }

    fun onSelectLocomotive(locomotiveCode: String) {
        _uiState.update { it.copy(selectedLocomotiveCode = locomotiveCode) }
        fetchWagonsForSelectedLocomotive(locomotiveCode)
    }

    private fun fetchWagonsForSelectedLocomotive(locomotiveCode: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getWagons(locomotiveCode)
            result.fold(
                onSuccess = { wagons ->
                    _uiState.update {
                        it.copy(
                            wagonsList = wagons,
                            isLoading = false
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar vagões do servidor."
                        )
                    }
                }
            )
        }
    }

    fun openAddWagonDialog() {
        _uiState.update { it.copy(showAddWagonSubDialog = true, errorMessage = null) }
    }

    fun dismissAddWagonDialog() {
        _uiState.update { it.copy(showAddWagonSubDialog = false, errorMessage = null) }
    }

    fun addWagon(
        wagonCodeInput: String,
        productCargo: String,
        capacityStr: String,
        wagonType: String,
        originTerminal: String,
        destinationTerminal: String
    ) {
        val locoCode = _uiState.value.selectedLocomotiveCode
        val code = wagonCodeInput.trim().uppercase()
        val capacity = capacityStr.toDoubleOrNull() ?: 105.0

        if (code.isBlank() || productCargo.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Preencha o código do vagão e o produto de carga.") }
            return
        }

        val newItem = WagonItem(
            wagonCode = code,
            locomotiveCode = locoCode,
            productCargo = productCargo.trim(),
            capacityTons = capacity,
            wagonType = wagonType.ifBlank { "Hopper HPT" },
            originTerminal = originTerminal.ifBlank { "Terminal Rondonópolis (MT)" },
            destinationTerminal = destinationTerminal.ifBlank { "Moega Subterrânea T39 – Outeirinhos (Santos)" }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.addWagon(newItem)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            showAddWagonSubDialog = false,
                            isLoading = false,
                            successMessage = "Vagão $code engatado com sucesso à locomotiva $locoCode no servidor REST (POST)!"
                        )
                    }
                    fetchWagonsForSelectedLocomotive(locoCode)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao adicionar vagão no servidor."
                        )
                    }
                }
            )
        }
    }

    fun deleteWagon(wagonCode: String) {
        val locoCode = _uiState.value.selectedLocomotiveCode
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteWagon(wagonCode)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Vagão $wagonCode desengatado/removido no servidor REST (DELETE)!"
                        )
                    }
                    fetchWagonsForSelectedLocomotive(locoCode)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao remover vagão no servidor."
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
