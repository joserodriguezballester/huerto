package com.example.jardineria2025.data.di

import com.example.jardineria2025.data.repository.CareLogRepository
import com.example.jardineria2025.data.repository.ICareLogRepository
import com.example.jardineria2025.data.repository.IPlantRepository
import com.example.jardineria2025.data.repository.IPotRepository
import com.example.jardineria2025.data.repository.ISpeciesRepository
import com.example.jardineria2025.data.repository.PlantRepository
import com.example.jardineria2025.data.repository.PotRepository
import com.example.jardineria2025.data.repository.SpeciesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class) // Las dependencias vivirán mientras la app viva
abstract class RepositoryModule {

    @Binds
    @Singleton // Para que Hilt siempre provea la misma instancia
    abstract fun bindPlantRepository(
        plantRepositoryImpl: PlantRepository // Hilt sabrá cómo crear PlantRepository si tiene @Inject constructor
    ): IPlantRepository // Le dices a Hilt que cuando alguien pida IPlantRepository, use PlantRepository

    // Nuevo Binding para PotRepository
    @Binds
    @Singleton // Si PotRepository también debe ser un singleton
    abstract fun bindPotRepository(
        potRepositoryImpl: PotRepository // Hilt sabrá cómo crear PotRepository si tiene @Inject constructor
    ): IPotRepository // Le dices a Hilt que cuando alguien pida IPotRepository, use PotRepository

    @Binds
    @Singleton // Asegura que la implementación sea un Singleton si es necesario
    abstract fun bindSpeciesRepository(
        speciesRepositoryImpl: SpeciesRepository // Hilt sabe cómo crear SpeciesRepository porque tiene @Inject constructor
    ): ISpeciesRepository
    @Binds
    abstract fun bindCareLogRepository(impl: CareLogRepository): ICareLogRepository
}
