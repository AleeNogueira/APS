package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.RailBranchItem

data class RailBranchesUiState(
    val branchesList: List<RailBranchItem> = emptyList(),
    val filteredBranches: List<RailBranchItem> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val totalBranchesCount: Int get() = branchesList.size
    val activeAmvCount: Int get() = branchesList.count { it.isAmvActive }
    val inactiveAmvCount: Int get() = branchesList.count { !it.isAmvActive }
    val totalCapacityWagonsDay: Int get() = branchesList.sumOf { it.capacityWagonsPerDay }
}
