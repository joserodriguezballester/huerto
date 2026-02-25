package com.example.jardineria2025.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.jardineria2025.data.database.entity.SpeciesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SpeciesDao {
    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE) // Ignorar si la especie (por scientificName) ya existe
    suspend fun insertSpecies(species: SpeciesEntity): Long

    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
    suspend fun insertAllSpecies(speciesList: List<SpeciesEntity>)

    @Update
    suspend fun updateSpecies(species: SpeciesEntity)

    @Delete
    suspend fun deleteSpecies(species: SpeciesEntity)

    @Query("SELECT * FROM species ORDER BY commonName ASC, scientificName ASC")
    fun getAllSpecies(): Flow<List<SpeciesEntity>>

    @Query("SELECT * FROM species WHERE id = :id")
    fun getSpeciesById(id: Int): Flow<SpeciesEntity?>

    @Query("SELECT * FROM species WHERE scientificName = :scientificName LIMIT 1")
    suspend fun getSpeciesByScientificName(scientificName: String): SpeciesEntity?
    @Insert(onConflict = OnConflictStrategy.ABORT) // O .REPLACE si prefieres actualizar si existe con mismo ID (no usual para insert)
    suspend fun insertSpeciesEntity(speciesEntity: SpeciesEntity): Long // Devuelve el nuevo rowId
    @Update
    suspend fun updateSpeciesEntity(speciesEntity: SpeciesEntity) // Puede devolver Int (filas afectadas) o Unit

}