package com.example.jardineria2025.data.repository

import com.example.jardineria2025.data.model.Plant
import kotlinx.coroutines.flow.Flow

interface IPlantRepository {
    fun getAllPlants(): Flow<List<Plant>>

    fun getPlantById(plantId: Int): Flow<Plant?>
    suspend fun insertPlant(plant: Plant)
    suspend fun updatePlant(plant: Plant)
    suspend fun deletePlant(plant: Plant)
    suspend fun deleteAllPlants()
    fun getPlantsForPot(potId: Int): Flow<List<Plant>>

}
