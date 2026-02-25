package com.example.jardineria2025.data.database.dao

import androidx.room.*
import com.example.jardineria2025.data.database.entity.CareLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CareLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCareLog(careLog: CareLogEntity): Long // Devuelve el id del registro insertado

    @Update
    suspend fun updateCareLog(careLog: CareLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCareLogs(careLogs: List<CareLogEntity>) // <<<--- AÑADE ESTE

    @Delete
    suspend fun deleteCareLog(careLog: CareLogEntity)

    @Query("SELECT * FROM care_logs WHERE id = :id")
  //  fun getCareLogById(id: Int): Flow<CareLogEntity?>
    suspend fun getCareLogById(id: Int): CareLogEntity?

    @Query("SELECT * FROM care_logs WHERE plantId = :plantId ORDER BY date DESC")
    fun getCareLogsForPlant(plantId: Int): Flow<List<CareLogEntity>>

    @Query("SELECT * FROM care_logs ORDER BY date DESC")
    fun getAllCareLogs(): Flow<List<CareLogEntity>> // Podría ser útil para un historial general
}