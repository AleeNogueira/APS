package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.HighwayCargoItem

data class HighwayCargosUiState(
    val cargosList: List<HighwayCargoItem> = emptyList(),
    val filteredCargos: List<HighwayCargoItem> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedDirectionFilter: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showAddOrEditDialog: Boolean = false,
    val itemToEdit: HighwayCargoItem? = null
) {
    val totalCargosCount: Int get() = cargosList.size
    val dischargeCargosCount: Int get() = cargosList.count { !it.isReturnCargo }
    val returnCargosCount: Int get() = cargosList.count { it.isReturnCargo }
    val averageDwellHours: Double get() = if (cargosList.isEmpty()) 0.0 else (cargosList.map { it.dwellTimeSlots * 15.0 / 60.0 }.average())
}
