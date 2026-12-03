package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.LocomotiveItem
import com.example.myapplication.data.model.WagonItem

data class WagonsUiState(
    val wagonsList: List<WagonItem> = emptyList(),
    val allLocomotives: List<LocomotiveItem> = emptyList(),
    val selectedLocomotiveCode: String = "LOC-01",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showAddWagonSubDialog: Boolean = false
) {
    val coupledCount: Int get() = wagonsList.size
    val totalCapacityTonsSum: Double get() = wagonsList.sumOf { it.capacityTons }
}
