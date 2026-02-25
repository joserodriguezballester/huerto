package com.example.jardineria2025.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.example.jardineria2025.data.database.AppDatabase
import com.example.jardineria2025.data.database.dao.PlantDao
import com.example.jardineria2025.data.database.callback.PrepopulateCallback // Importa tu callback
import com.example.jardineria2025.data.database.dao.CareLogDao
import com.example.jardineria2025.data.database.dao.PotDao
import com.example.jardineria2025.data.database.dao.SpeciesDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val TAG = "DatabaseModule"

    @Provides
    @Singleton
    fun providePrepopulateCallback(
        speciesDaoProvider: Provider<SpeciesDao>,
        careLogDaoProvider: Provider<CareLogDao>,
        plantDaoProvider: Provider<PlantDao>,
        potDaoProvider: Provider<PotDao>

    ): PrepopulateCallback {
        Log.d(TAG, "providePrepopulateCallback: Creando instancia de PrepopulateCallback.")
        return PrepopulateCallback(speciesDaoProvider,potDaoProvider, plantDaoProvider,careLogDaoProvider)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        prepopulateCallback: PrepopulateCallback // Hilt inyecta el callback aquí
    ): AppDatabase {
        Log.d(TAG, "provideAppDatabase: Iniciando construcción de AppDatabase.")
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "jardineria_database"
        )
            .fallbackToDestructiveMigration()
            .addCallback(prepopulateCallback) // <<<--- ESTA LÍNEA ES CRUCIAL
            .build().also {
                Log.d(TAG, "provideAppDatabase: AppDatabase construida y callback AÑADIDO.")
            }
    }
    @Provides
    @Singleton
    fun provideSpeciesDao(appDatabase: AppDatabase): SpeciesDao {
        return appDatabase.speciesDao() // Assuming your AppDatabase class has a speciesDao() method
    }
    @Provides
    @Singleton
    fun providePlantDao(appDatabase: AppDatabase): PlantDao {
        Log.d(TAG, "providePlantDao: Proveyendo PlantDao desde AppDatabase.")
        return appDatabase.plantDao()
    }
    // ...
    @Provides
    @Singleton
    fun providePotDao(appDatabase: AppDatabase): PotDao {
        return appDatabase.potDao()
    }

    @Provides
    @Singleton
    fun provideCareLogDao(appDatabase: AppDatabase): CareLogDao {
        return appDatabase.careLogDao()
    }
    // ...

}
