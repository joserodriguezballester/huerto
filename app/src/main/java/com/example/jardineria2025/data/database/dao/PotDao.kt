package com.example.jardineria2025.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.jardineria2025.data.database.entity.PotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PotDao {
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertPot(pot: PotEntity): Long // Devuelve el id de la maceta insertada
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPots(pots: List<PotEntity>)
    @Update
    suspend fun updatePot(pot: PotEntity)

    @Delete
    suspend fun deletePot(pot: PotEntity)

    @Query("SELECT * FROM pots WHERE id = :id")
    fun getPotById(id: Int): Flow<PotEntity?>

    @Query("SELECT * FROM pots ORDER BY name ASC")
    fun getAllPots(): Flow<List<PotEntity>>
    @Query("SELECT * FROM pots") // "pots" es el nombre de tu tabla (generalmente el nombre de la clase Entity en minúsculas)
    fun getAllPotEntities(): Flow<List<PotEntity>> // Asegúrate de que el tipo de retorno es Flow<List<PotEntity>>

}