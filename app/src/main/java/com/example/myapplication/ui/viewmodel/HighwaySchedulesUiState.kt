package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.HighwayLine
import com.example.myapplication.data.model.TruckAppointment

data class HighwaySchedulesUiState(
    val appointmentsList: List<TruckAppointment> = emptyList(),
    val filteredAppointments: List<TruckAppointment> = emptyList(),
    val allLines: List<HighwayLine> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedDirectionFilter: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showAddOrEditDialog: Boolean = false,
    val itemToEdit: TruckAppointment? = null
) {
    val totalAppointmentsCount: Int get() = appointmentsList.size
    val dischargeCount: Int get() = appointmentsList.count { !it.isReturnCargo && !it.status.equals("CONCLUIDO", ignoreCase = true) }
    val returnCargoCount: Int get() = appointmentsList.count { it.isReturnCargo && !it.status.equals("CONCLUIDO", ignoreCase = true) }
    val completedCount: Int get() = appointmentsList.count { it.status.equals("CONCLUIDO", ignoreCase = true) }
}
