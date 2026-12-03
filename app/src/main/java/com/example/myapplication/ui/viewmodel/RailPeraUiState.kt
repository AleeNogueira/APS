package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.RailPeraState
import com.example.myapplication.data.model.TrainScheduleItem

data class RailPeraUiState(
    val selectedDate: String = "04/11/2026",
    val selectedHour: Int = 9,
    val peraState: RailPeraState? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val totalDailyTrainsCount: Int get() = peraState?.dailyTrains?.size ?: 0
    val activeTrainNow: TrainScheduleItem? get() = peraState?.activeTrain
    val totalWagonsSum: Int get() = peraState?.dailyTrains?.sumOf { it.wagonsCount } ?: 0
    val totalWeightSum: Double get() = peraState?.dailyTrains?.sumOf { it.totalWeightTons } ?: 0.0
}
