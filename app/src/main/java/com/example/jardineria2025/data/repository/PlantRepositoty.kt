package com.example.jardineria2025.data.repository



import com.example.jardineria2025.data.database.dao.PlantDao
import com.example.jardineria2025.data.model.Plant
import com.example.jardineria2025.data.model.toDomainModel
import com.example.jardineria2025.data.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


@Singleton // El repositorio también puede ser un Singleton
class PlantRepository @Inject constructor(
    private val plantDao: PlantDao
) : IPlantRepository {

    private val TAG = "PlantRepository"

    // Este método se podría llamar desde el ViewModel al inicializarse
    // o incluso desde la creación de la instancia del repositorio si se hace con cuidado.

    override fun getAllPlants(): Flow<List<Plant>> {
        // Esta función ya debería devolver Flow<List<Plant>> con la especie incluida
        return plantDao.getAllPlantsWithSpecies().map { list ->
            list.map { it.toDomainModel() } // `it` aquí es PlantWithSpecies
        }
    }

    override suspend fun insertPlant(plant: Plant) {
        plantDao.insertPlant(plant.toEntity())
    }

    override suspend fun updatePlant(plant: Plant) {
        plantDao.updatePlant(plant.toEntity())
    }

    override suspend fun deletePlant(plant: Plant) {
        plantDao.deletePlant(plant.toEntity())
    }

    override suspend fun deleteAllPlants() {
     //   plantDao.deleteAllPlants()
    }

    override fun getPlantById(plantId: Int): Flow<Plant?> {
        return plantDao.getPlantWithSpeciesById(plantId).map { it?.toDomainModel() }
    }

    // Si tienes un método para obtener plantas por maceta:
   override fun getPlantsForPot(potId: Int): Flow<List<Plant>> {
        return plantDao.getPlantsWithSpeciesForPot(potId).map { list ->
            list.map { it.toDomainModel() }
        }
    }

}
