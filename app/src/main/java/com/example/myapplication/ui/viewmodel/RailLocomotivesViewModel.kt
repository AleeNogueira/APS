package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.LocomotiveItem
import com.example.myapplication.data.model.WagonItem
import com.example.myapplication.data.repository.RailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RailLocomotivesViewModel(
    private val repository: RailRepository = RailRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RailLocomotivesUiState())
    val uiState: StateFlow<RailLocomotivesUiState> = _uiState.asStateFlow()

    init {
        loadLocomotives()
    }

    fun loadLocomotives() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getLocomotives()
            result.fold(
                onSuccess = { list ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            locomotivesList = list,
                            isLoading = false
                        )
                    }
                    applyFilters()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar frota de locomotivas do servidor."
                        )
                    }
                }
            )
        }
    }

    private fun applyFilters() {
        val all = _uiState.value.locomotivesList
        val query = _uiState.value.searchQuery
        val operator = _uiState.value.selectedOperatorFilter

        val filtered = all.filter { item ->
            val matchesQuery = query.isBlank() ||
                    item.code.contains(query, ignoreCase = true) ||
                    item.model.contains(query, ignoreCase = true) ||
                    item.operator.contains(query, ignoreCase = true) ||
                    item.powerHp.contains(query, ignoreCase = true)

            val matchesOperator = operator == null || item.operator.equals(operator, ignoreCase = true)

            matchesQuery && matchesOperator
        }

        _uiState.update { it.copy(filteredLocomotives = filtered) }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        applyFilters()
    }

    fun onOperatorFilterSelected(operator: String?) {
        val newOp = if (_uiState.value.selectedOperatorFilter == operator) null else operator
        _uiState.update { it.copy(selectedOperatorFilter = newOp) }
        applyFilters()
    }

    fun clearFilters() {
        _uiState.update { it.copy(searchQuery = "", selectedOperatorFilter = null) }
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

    fun openEditDialog(item: LocomotiveItem) {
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

    fun openWagonsDialog(item: LocomotiveItem) {
        _uiState.update {
            it.copy(
                showWagonsDialog = true,
                selectedLocomotiveForWagons = item
            )
        }
    }

    fun dismissWagonsDialog() {
        _uiState.update {
            it.copy(
                showWagonsDialog = false,
                selectedLocomotiveForWagons = null
            )
        }
    }

    fun saveLocomotive(
        codeInput: String,
        model: String,
        powerHp: String,
        operator: String,
        wagonsCountStr: String
    ) {
        val rawCode = codeInput.trim().uppercase()
        val formattedCode = if (rawCode.startsWith("LOC-")) rawCode else "LOC-$rawCode"
        val wagonsCount = wagonsCountStr.toIntOrNull() ?: 80

        if (model.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Informe o modelo da locomotiva.") }
            return
        }

        if (powerHp.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Informe a potência nominal (ex: 4.500 HP).") }
            return
        }

        val isEditMode = _uiState.value.itemToEdit != null
        val existingWagons = _uiState.value.itemToEdit?.coupledWagons ?: generateSampleWagons(formattedCode, wagonsCount)

        val locomotive = LocomotiveItem(
            code = formattedCode,
            model = model.trim(),
            powerHp = powerHp.trim(),
            operator = operator.trim(),
            coupledWagonsCount = wagonsCount,
            coupledWagons = existingWagons
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (isEditMode) {
                repository.updateLocomotive(locomotive)
            } else {
                repository.addLocomotive(locomotive)
            }

            result.fold(
                onSuccess = {
                    val msg = if (isEditMode) {
                        "Locomotiva $formattedCode atualizada no servidor (REST PUT)!"
                    } else {
                        "Locomotiva $formattedCode cadastrada no servidor (REST POST)!"
                    }
                    _uiState.update {
                        it.copy(
                            showAddOrEditDialog = false,
                            itemToEdit = null,
                            isLoading = false,
                            successMessage = msg
                        )
                    }
                    loadLocomotives()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao salvar locomotiva no servidor."
                        )
                    }
                }
            )
        }
    }

    fun deleteLocomotive(code: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteLocomotive(code)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Locomotiva $code removida do servidor (REST DELETE)!"
                        )
                    }
                    loadLocomotives()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao remover locomotiva do servidor."
                        )
                    }
                }
            )
        }
    }

    private fun generateSampleWagons(locoCode: String, count: Int): List<WagonItem> {
        val types = listOf("Hopper HPT", "Gôndola GND", "Prancha PR", "Tanque TQ")
        val cargoes = listOf("Soja em Grãos (Exportação)", "Milho Exportação", "Açúcar VHP", "Celulose em Fardos")
        val origins = listOf("Terminal Rondonópolis (MT) – Rumo", "Pátio Campo Grande – MRS", "Terminal Araguari (MG) – VLI")
        val destinations = listOf("Moega Subterrânea T39 – Outeirinhos (Santos)", "Moega Subterrânea T12 – Ponta da Praia")

        return (1..count).map { w ->
            val wagonCode = "HPT-${locoCode.takeLast(2)}%02d-%03d".format(w % 100, w)
            val type = types[w % types.size]
            val cargo = cargoes[w % cargoes.size]
            val origin = origins[w % origins.size]
            val dest = destinations[w % destinations.size]

            WagonItem(
                wagonCode = wagonCode,
                locomotiveCode = locoCode,
                productCargo = cargo,
                capacityTons = 105.0,
                wagonType = type,
                originTerminal = origin,
                destinationTerminal = dest,
                isLoaded = w % 5 != 0
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
