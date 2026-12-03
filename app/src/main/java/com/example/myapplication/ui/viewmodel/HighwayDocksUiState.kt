package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.HighwayLine

data class HighwayDocksUiState(
    val linesList: List<HighwayLine> = emptyList(),
    val filteredLines: List<HighwayLine> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedSectorFilter: String? = null,
    val selectedCargoFilter: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val totalLinesCount: Int get() = linesList.size
    val totalAppointmentsMonthSum: Int get() = linesList.sumOf { it.totalAppointmentsMonth }
    val distinctSectorsCount: Int get() = linesList.map { it.sectorName }.distinct().size
}
