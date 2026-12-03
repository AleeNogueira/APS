package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.RailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RailBranchesViewModel(
    private val repository: RailRepository = RailRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RailBranchesUiState())
    val uiState: StateFlow<RailBranchesUiState> = _uiState.asStateFlow()

    init {
        loadBranches()
    }

    fun loadBranches() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getRailBranches()
            result.fold(
                onSuccess = { list ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            branchesList = list,
                            isLoading = false
                        )
                    }
                    applyFilters()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar ramais do servidor."
                        )
                    }
                }
            )
        }
    }

    private fun applyFilters() {
        val all = _uiState.value.branchesList
        val query = _uiState.value.searchQuery

        val filtered = all.filter { branch ->
            query.isBlank() ||
                    branch.code.contains(query, ignoreCase = true) ||
                    branch.amvCode.contains(query, ignoreCase = true) ||
                    branch.description.contains(query, ignoreCase = true) ||
                    branch.terminalLocation.contains(query, ignoreCase = true)
        }

        _uiState.update { it.copy(filteredBranches = filtered) }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        applyFilters()
    }

    fun toggleAmvState(amvCode: String, newActiveState: Boolean) {
        viewModelScope.launch {
            // Otimismo na UI
            _uiState.update { currentState ->
                val updatedList = currentState.branchesList.map {
                    if (it.amvCode.equals(amvCode, ignoreCase = true)) it.copy(isAmvActive = newActiveState) else it
                }
                currentState.copy(branchesList = updatedList)
            }
            applyFilters()

            val result = repository.toggleAmvState(amvCode, newActiveState)
            result.fold(
                onSuccess = { updatedItem ->
                    val statusMsg = if (updatedItem.isAmvActive) {
                        "Chave ${updatedItem.amvCode} alinhada / ativa no servidor (REST PATCH)!"
                    } else {
                        "Chave ${updatedItem.amvCode} em desvio / inativa no servidor (REST PATCH)!"
                    }
                    _uiState.update { it.copy(successMessage = statusMsg) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Erro ao alternar chave AMV no servidor.")
                    }
                    loadBranches() // Reverte se falhar
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
