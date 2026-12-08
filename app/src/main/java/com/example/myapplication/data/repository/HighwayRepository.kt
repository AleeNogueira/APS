package com.example.myapplication.data.repository

import com.example.myapplication.data.model.HighwayCargoItem
import com.example.myapplication.data.model.HighwayLine
import com.example.myapplication.data.model.HighwaySectorItem
import com.example.myapplication.data.model.TruckAppointment
import com.example.myapplication.data.remote.BackendApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HighwayRepository(
    private val apiClient: BackendApiClient = BackendApiClient
) {
    private val _appointmentsFlow = MutableStateFlow<List<TruckAppointment>>(emptyList())
    val appointmentsFlow: StateFlow<List<TruckAppointment>> = _appointmentsFlow.asStateFlow()

    suspend fun getHighwayLines(): Result<List<HighwayLine>> {
        return try {
            val list = apiClient.fetchHighwayLines()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHighwaySectors(): Result<List<HighwaySectorItem>> {
        return try {
            val list = apiClient.fetchHighwaySectors()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAppointments(): Result<List<TruckAppointment>> {
        return try {
            val list = apiClient.fetchTruckAppointments()
            _appointmentsFlow.value = list
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addAppointment(item: TruckAppointment): Result<Unit> {
        return try {
            apiClient.addTruckAppointment(item)
            getAppointments()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAppointment(item: TruckAppointment): Result<Unit> {
        return try {
            apiClient.updateTruckAppointment(item)
            getAppointments()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAppointment(id: Long): Result<Unit> {
        return try {
            apiClient.deleteTruckAppointment(id)
            getAppointments()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- CATÁLOGO DE CARGAS RODOVIÁRIAS (RF021) ---

    suspend fun getHighwayCargos(): Result<List<HighwayCargoItem>> {
        return try {
            val list = apiClient.fetchHighwayCargos()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addHighwayCargo(item: HighwayCargoItem): Result<Unit> {
        return try {
            apiClient.addHighwayCargo(item)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateHighwayCargo(item: HighwayCargoItem): Result<Unit> {
        return try {
            apiClient.updateHighwayCargo(item)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHighwayCargo(cargoCode: String): Result<Unit> {
        return try {
            apiClient.deleteHighwayCargo(cargoCode)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
