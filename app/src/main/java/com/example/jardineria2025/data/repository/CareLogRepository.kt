package com.example.jardineria2025.data.repository

import com.example.jardineria2025.data.database.dao.CareLogDao
import com.example.jardineria2025.data.model.CareLog
import com.example.jardineria2025.data.model.toDomainModel
import com.example.jardineria2025.data.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CareLogRepository @Inject constructor(
    private val careLogDao: CareLogDao
) : ICareLogRepository {

    override fun getCareLogsForPlant(plantId: Int): Flow<List<CareLog>> {
        // Llama al método del DAO y mapea el resultado de Entity a Domain Model
        return careLogDao.getCareLogsForPlant(plantId).map { list ->
            list.map { it.toDomainModel() }
        }
    }

    override suspend fun insertCareLog(careLog: CareLog) {
        // Mapea el Domain Model a Entity antes de insertarlo
        careLogDao.insertCareLog(careLog.toEntity())
    }

    override suspend fun updateCareLog(careLog: CareLog) {
        careLogDao.updateCareLog(careLog.toEntity())
    }

    override suspend fun deleteCareLog(careLog: CareLog) {
        careLogDao.deleteCareLog(careLog.toEntity())
    }

    override suspend fun getCareLogById(careLogId: Int): CareLog? {
        return careLogDao.getCareLogById(careLogId)?.toDomainModel()
    }

}