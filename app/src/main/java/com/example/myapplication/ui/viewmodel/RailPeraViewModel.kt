package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.RailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RailPeraViewModel(
    private val repository: RailRepository = RailRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RailPeraUiState())
    val uiState: StateFlow<RailPeraUiState> = _uiState.asStateFlow()

    init {
        loadPeraState()
    }

    fun loadPeraState(
        date: String = _uiState.value.selectedDate,
        hour: Int = _uiState.value.selectedHour
    ) {
        val validHour = hour.coerceIn(0, 23)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedDate = date, selectedHour = validHour) }
            val result = repository.getRailPeraState(date, validHour)
            result.fold(
                onSuccess = { state ->
                    _uiState.update {
                        it.copy(
                            peraState = state,
                            isLoading = false
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar estado da Pera Ferroviária FIPS."
                        )
                    }
                }
            )
        }
    }

    fun onHourChanged(newHour: Int) {
        val valid = newHour.coerceIn(0, 23)
        loadPeraState(hour = valid)
    }

    fun incrementHour() {
        val next = (_uiState.value.selectedHour + 1) % 24
        loadPeraState(hour = next)
    }

    fun decrementHour() {
        val prev = if (_uiState.value.selectedHour == 0) 23 else _uiState.value.selectedHour - 1
        loadPeraState(hour = prev)
    }

    fun onDateChanged(newDate: String) {
        if (newDate.isNotBlank()) {
            loadPeraState(date = newDate)
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
