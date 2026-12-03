package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.LocomotiveItem

data class RailLocomotivesUiState(
    val locomotivesList: List<LocomotiveItem> = emptyList(),
    val filteredLocomotives: List<LocomotiveItem> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedOperatorFilter: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showAddOrEditDialog: Boolean = false,
    val itemToEdit: LocomotiveItem? = null,
    val showWagonsDialog: Boolean = false,
    val selectedLocomotiveForWagons: LocomotiveItem? = null
) {
    val totalLocomotivesCount: Int get() = locomotivesList.size
    val totalCoupledWagonsSum: Int get() = locomotivesList.sumOf { it.coupledWagonsCount }
    val distinctOperatorsCount: Int get() = locomotivesList.map { it.operator }.distinct().size
}
