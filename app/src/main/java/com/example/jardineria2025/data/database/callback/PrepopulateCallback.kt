package com.example.jardineria2025.data.database.callback

import android.util.Log
import android.util.Log.e
import androidx.activity.result.launch
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.jardineria2025.data.database.dao.PlantDao
import com.example.jardineria2025.data.database.entity.PlantEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Provider
import com.example.jardineria2025.R
import com.example.jardineria2025.data.database.dao.CareLogDao
import com.example.jardineria2025.data.database.dao.PotDao
import com.example.jardineria2025.data.database.dao.SpeciesDao
import com.example.jardineria2025.data.database.entity.CareLogEntity
import com.example.jardineria2025.data.database.entity.PotEntity
import com.example.jardineria2025.data.database.entity.SpeciesEntity
import com.example.jardineria2025.data.database.initialdata.InitialCareLogsData
import com.example.jardineria2025.data.database.initialdata.InitialPlantsData
import com.example.jardineria2025.data.database.initialdata.InitialPotsData
import com.example.jardineria2025.data.database.initialdata.InitialSpeciesData

class PrepopulateCallback(
    private val speciesDaoProvider: Provider<SpeciesDao>,
    private val potDaoProvider: Provider<PotDao>,
    private val plantDaoProvider: Provider<PlantDao>,
    private val careLogDaoProvider: Provider<CareLogDao>
) : RoomDatabase.Callback() {
    companion object {
        private const val TAG = "PrepopulateCallback"
    }

    private val applicationScope = CoroutineScope(Dispatchers.IO)

    override fun onCreate(db: SupportSQLiteDatabase) {
        //     Log.d(TAG, "onCreate DEL CALLBACK - ¡SE HA LLAMADO! Base de datos: ${db.path}")

        super.onCreate(db)
        Log.d(
            TAG,
            "onCreate DEL CALLBACK - Después de super.onCreate. Iniciando populateDatabase..."
        )
        applicationScope.launch {
            populateDatabase()
        }
    }

    private suspend fun populateDatabase() {
        Log.d(TAG, "populateDatabase: Obteniendo DAOs...")
        val speciesDao = speciesDaoProvider.get() // <<<--- OBTENER SPECIES DAO
        val potDao = potDaoProvider.get()
        val plantDao = plantDaoProvider.get()
        val careLogDao = careLogDaoProvider.get()
        Log.d(TAG, "populateDatabase: DAOs obtenidos.")

        try {
            // --- 0. Insertar Especies (Species) ---
            speciesDao.insertAllSpecies(InitialSpeciesData.SPECIES_LIST)
            Log.d(TAG, "populateDatabase: ${InitialSpeciesData.SPECIES_LIST.size} Especies iniciales insertadas.")

            // --- 1. Insertar Macetas (Pots) ---
            potDao.insertAllPots(InitialPotsData.POT_LIST)
            Log.d(TAG, "populateDatabase: ${InitialPotsData.POT_LIST.size} Macetas iniciales insertadas.")

            // --- 2. Insertar Plantas (Plants) ---
            plantDao.insertAllPlants(InitialPlantsData.PLANT_LIST)
            Log.d(TAG, "populateDatabase: ${InitialPlantsData.PLANT_LIST.size} Plantas iniciales insertadas.")

            // --- 3. Insertar Registros de Cuidado (CareLogs) ---
            careLogDao.insertAllCareLogs(InitialCareLogsData.CARE_LOG_LIST)
            Log.d(TAG, "populateDatabase: ${InitialCareLogsData.CARE_LOG_LIST.size} Registros de cuidado iniciales insertados.")

            Log.d(TAG, "populateDatabase: ¡Datos iniciales insertados con éxito!")

        } catch (e: Exception) {
            Log.e(TAG, "populateDatabase: Error al insertar datos iniciales", e)
        }
    }
}