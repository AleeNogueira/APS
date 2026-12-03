package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.RailAxisYardItem

data class RailAxesUiState(
    val axesYardsList: List<RailAxisYardItem> = emptyList(),
    val filteredAxesYards: List<RailAxisYardItem> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedTypeFilter: String = "TODOS", // "TODOS", "EIXOS", "PATIOS"
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val totalItemsCount: Int get() = axesYardsList.size
    val trunkAxesCount: Int get() = axesYardsList.count { it.isTrunkAxis }
    val yardsCount: Int get() = axesYardsList.count { !it.isTrunkAxis }
}
