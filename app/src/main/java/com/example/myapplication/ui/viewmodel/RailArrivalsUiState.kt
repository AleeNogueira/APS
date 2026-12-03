package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.LocomotiveItem
import com.example.myapplication.data.model.TrainArrivalItem

data class RailArrivalsUiState(
    val arrivalsList: List<TrainArrivalItem> = emptyList(),
    val filteredArrivals: List<TrainArrivalItem> = emptyList(),
    val allLocomotives: List<LocomotiveItem> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedStatusFilter: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showAddOrEditDialog: Boolean = false,
    val itemToEdit: TrainArrivalItem? = null
) {
    val totalArrivalsCount: Int get() = arrivalsList.size
    val occupyingCount: Int get() = arrivalsList.count { it.status.equals("OCUPANDO_PERA", ignoreCase = true) }
    val approachingCount: Int get() = arrivalsList.count { it.status.equals("EM_APROXIMACAO", ignoreCase = true) }
    val completedCount: Int get() = arrivalsList.count { it.status.equals("CONCLUIDA", ignoreCase = true) }
    val totalWeightSum: Double get() = arrivalsList.sumOf { it.totalWeightTons }
}
