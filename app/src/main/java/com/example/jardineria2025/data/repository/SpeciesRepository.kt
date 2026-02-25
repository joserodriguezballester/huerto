package com.example.jardineria2025.data.repository

import com.example.jardineria2025.data.database.dao.SpeciesDao
import com.example.jardineria2025.data.model.Species
import com.example.jardineria2025.data.model.toDomainModel
import com.example.jardineria2025.data.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

//interface ISpeciesRepository {
//    fun getAllSpecies(): Flow<List<Species>>
//    fun getSpeciesById(id: Int): Flow<Species?>
//    suspend fun insertSpecies(species: Species): Long
//    suspend fun findSpeciesByScientificName(name: String): Species?
//    // ... otros métodos
//}

@Singleton
class SpeciesRepository @Inject constructor(
    private val speciesDao: SpeciesDao
) : ISpeciesRepository {
    override fun getAllSpecies(): Flow<List<Species>> =
        speciesDao.getAllSpecies().map { list -> list.map { it.toDomainModel() } }

    override fun getSpeciesById(id: Int): Flow<Species?> =
        speciesDao.getSpeciesById(id).map { it?.toDomainModel() }

//    override suspend fun insertSpecies(species: Species): Long =
//        speciesDao.insertSpecies(species.toEntity())

    override suspend fun findSpeciesByScientificName(name: String): Species? =
        speciesDao.getSpeciesByScientificName(name)?.toDomainModel()

    /**
     * Añade una nueva especie a la base de datos.
     */
    override suspend fun addSpecies(speciesToSave: Species) {
        // Asumimos que speciesDao.insertSpeciesEntity devuelve Long (el nuevo ID) o Unit.
        // Si devuelve Long y no lo necesitas, simplemente llamas al método.
        // Si tu speciesDao.insertSpecies espera una SpeciesEntity:
        speciesDao.insertSpeciesEntity(speciesToSave.toEntity())
    }
    /**
     * Actualiza una especie existente en la base de datos.
     */
    override suspend fun updateSpecies(speciesToSave: Species) {
        // Asumimos que speciesDao.updateSpeciesEntity no devuelve nada o un Int (filas afectadas).
        // Si tu speciesDao.updateSpecies espera una SpeciesEntity:
        speciesDao.updateSpeciesEntity(speciesToSave.toEntity())
    }
}
    