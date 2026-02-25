package com.example.jardineria2025.data.repository

import com.example.jardineria2025.data.model.Species
import kotlinx.coroutines.flow.Flow

interface ISpeciesRepository {
    fun getAllSpecies(): Flow<List<Species>>
    fun getSpeciesById(id: Int): Flow<Species?>
    suspend fun findSpeciesByScientificName(name: String): Species?

    // Métodos para añadir y actualizar
    suspend fun addSpecies(speciesToSave: Species) // Hecho suspend
    suspend fun updateSpecies(speciesToSave: Species) // Hecho suspend


    //  suspend fun insertSpecies(species: Species): Long
}

