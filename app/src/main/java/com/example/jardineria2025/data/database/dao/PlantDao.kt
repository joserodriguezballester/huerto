package com.example.jardineria2025.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.jardineria2025.data.database.entity.PlantEntity
import com.example.jardineria2025.data.database.relation.PlantWithSpecies
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertPlant(plant: PlantEntity) // 'suspend' para operaciones asíncronas

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertAllPlants(plants: List<PlantEntity>)

    @Update
    suspend fun updatePlant(plant: PlantEntity)

    @Delete
    suspend fun deletePlant(plant: PlantEntity)

    // En PlantDao.kt
// ...
    @Transaction
    @Query("SELECT * FROM plants")
    fun getAllPlantsWithSpecies(): Flow<List<PlantWithSpecies>>

    @Transaction
    @Query("SELECT * FROM plants WHERE id = :plantId")
    fun getPlantWithSpeciesById(plantId: Int): Flow<PlantWithSpecies?>

    @Transaction
    @Query("SELECT * FROM plants WHERE potId = :potId")
    fun getPlantsWithSpeciesForPot(potId: Int): Flow<List<PlantWithSpecies>>

    @Query("SELECT * FROM plants WHERE id = :id")
    fun getPlantById(id: Int): Flow<PlantEntity?>

    @Query("SELECT * FROM plants ORDER BY customName ASC, speciesId ASC")
    fun getAllPlants(): Flow<List<PlantEntity>>

    @Query("SELECT * FROM plants WHERE potId = :potId ORDER BY customName ASC, speciesId ASC")
    fun getPlantsForPot(potId: Int): Flow<List<PlantEntity>> // Nuevo método

    @Query("SELECT COUNT(id) FROM plants") // Para el PrepopulateCallback si lo necesitas
    suspend fun countPlants(): Int


}