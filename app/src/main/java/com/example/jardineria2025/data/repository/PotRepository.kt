package com.example.jardineria2025.data.repository

import com.example.jardineria2025.data.database.dao.PotDao
import com.example.jardineria2025.data.model.Pot
import com.example.jardineria2025.data.model.toDomainModel
import com.example.jardineria2025.data.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PotRepository @Inject constructor(
    private val potDao: PotDao
) : IPotRepository {

    override fun getAllPots(): Flow<List<Pot>> {
        return potDao.getAllPotEntities().map { entities -> // Asumiendo que potDao.getAllPotEntities() devuelve Flow<List<PotEntity>>
            entities.map { it.toDomainModel() } // Mapea a Pot (con plants vacía)
        }
        }

    override fun getPotById(id: Int): Flow<Pot?> {
        return potDao.getPotById(id).map { entity ->
            entity?.toDomainModel()
        }
    }

    override suspend fun insertPot(pot: Pot): Long {
        return potDao.insertPot(pot.toEntity())
    }

    override suspend fun updatePot(pot: Pot) {
        potDao.updatePot(pot.toEntity())
    }

    override suspend fun deletePot(pot: Pot) {
        potDao.deletePot(pot.toEntity())
    }
}