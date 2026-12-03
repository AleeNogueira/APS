package com.example.myapplication.data.repository

import com.example.myapplication.data.model.LocomotiveItem
import com.example.myapplication.data.model.RailAxisYardItem
import com.example.myapplication.data.model.RailBranchItem
import com.example.myapplication.data.model.RailPeraState
import com.example.myapplication.data.model.TrainArrivalItem
import com.example.myapplication.data.model.WagonItem
import com.example.myapplication.data.remote.BackendApiClient

class RailRepository(
    private val apiClient: BackendApiClient = BackendApiClient
) {
    suspend fun getRailPeraState(date: String, hour: Int): Result<RailPeraState> {
        return try {
            val state = apiClient.fetchRailPeraState(date, hour)
            Result.success(state)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRailBranches(): Result<List<RailBranchItem>> {
        return try {
            val list = apiClient.fetchRailBranches()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleAmvState(amvCode: String, isAmvActive: Boolean): Result<RailBranchItem> {
        return try {
            val updated = apiClient.patchAmvState(amvCode, isAmvActive)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRailAxesYards(): Result<List<RailAxisYardItem>> {
        return try {
            val list = apiClient.fetchRailAxesYards()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getLocomotives(): Result<List<LocomotiveItem>> {
        return try {
            val list = apiClient.fetchLocomotives()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addLocomotive(item: LocomotiveItem): Result<Unit> {
        return try {
            apiClient.addLocomotive(item)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateLocomotive(item: LocomotiveItem): Result<Unit> {
        return try {
            apiClient.updateLocomotive(item)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteLocomotive(code: String): Result<Unit> {
        return try {
            apiClient.deleteLocomotive(code)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWagons(locomotiveCode: String? = null): Result<List<WagonItem>> {
        return try {
            val list = apiClient.fetchWagons(locomotiveCode)
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addWagon(item: WagonItem): Result<Unit> {
        return try {
            apiClient.addWagon(item)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteWagon(wagonCode: String): Result<Unit> {
        return try {
            apiClient.deleteWagon(wagonCode)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRailArrivals(): Result<List<TrainArrivalItem>> {
        return try {
            val list = apiClient.fetchRailArrivals()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addRailArrival(item: TrainArrivalItem): Result<Unit> {
        return try {
            apiClient.addRailArrival(item)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateRailArrival(item: TrainArrivalItem): Result<Unit> {
        return try {
            apiClient.updateRailArrival(item)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRailArrival(id: Long): Result<Unit> {
        return try {
            apiClient.deleteRailArrival(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
