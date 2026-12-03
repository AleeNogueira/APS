package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.HighwaySectorItem

data class HighwaySectorsUiState(
    val sectorsList: List<HighwaySectorItem> = emptyList(),
    val filteredSectors: List<HighwaySectorItem> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val totalSectorsCount: Int get() = sectorsList.size
    val totalDocksCountSum: Int get() = sectorsList.sumOf { it.totalDocksCount }
    val ecopatioCount: Int get() = sectorsList.count { it.isEcopatio }
}
