package com.example.jardineria2025.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.jardineria2025.data.database.dao.CareLogDao
import com.example.jardineria2025.data.database.dao.PlantDao
import com.example.jardineria2025.data.database.dao.PotDao
import com.example.jardineria2025.data.database.dao.SpeciesDao
import com.example.jardineria2025.data.database.entity.CareLogEntity
import com.example.jardineria2025.data.database.entity.PlantEntity
import com.example.jardineria2025.data.database.entity.PotEntity
import com.example.jardineria2025.data.database.entity.SpeciesEntity

@Database(
    entities = [
        PotEntity::class,
        PlantEntity::class,
        CareLogEntity::class,
        SpeciesEntity::class],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun potDao(): PotDao
    abstract fun plantDao(): PlantDao
    abstract fun careLogDao(): CareLogDao
    abstract fun speciesDao(): SpeciesDao

    companion object {
        // Volatile asegura que el valor de INSTANCE sea siempre actualizado y visible para todos los hilos.
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // Si INSTANCE no es null, se retorna; sino, se crea la base de datos.
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jardineria_database" // Nombre del archivo de la base de datos
                )
                    // .fallbackToDestructiveMigration() // Útil durante el desarrollo si cambias el esquema frecuentemente
                    .build()
                INSTANCE = instance
                // retorna la instancia
                instance
            }
        }
    }
}