package com.example.jardineria2025.data.repository

import com.example.jardineria2025.data.model.CareLog
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz para el repositorio que maneja las operaciones de los registros de cuidado (CareLog).
 */
interface ICareLogRepository {

    /**
     * Obtiene todos los registros de cuidado para una planta específica, ordenados por fecha descendente.
     * @param plantId El ID de la planta.
     * @return Un Flow que emite una lista de CareLog.
     */
    fun getCareLogsForPlant(plantId: Int): Flow<List<CareLog>>

    /**
     * Inserta un nuevo registro de cuidado en la base de datos.
     * @param careLog El registro de cuidado a insertar.
     */
    suspend fun insertCareLog(careLog: CareLog)

    /**
     * Actualiza un registro de cuidado existente.
     * @param careLog El registro de cuidado a actualizar.
     */
    suspend fun updateCareLog(careLog: CareLog)

    /**
     * Borra un registro de cuidado de la base de datos.
     * @param careLog El registro de cuidado a borrar.
     */
    suspend fun deleteCareLog(careLog: CareLog)

    /**
     * Obtiene un registro de cuidado por su ID.
     * @param careLogId El ID del registro de cuidado a obtener.
     **/
    suspend fun getCareLogById(careLogId: Int): CareLog?
}