package com.example.jardineria2025.data.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.jardineria2025.data.database.entity.PlantEntity
import com.example.jardineria2025.data.database.entity.PotEntity

data class PotWithDetailedPlants( // Renombrado para claridad
    @Embedded val pot: PotEntity,
    @Relation(
        // Aquí no podemos anidar @Relation directamente a PlantWithSpecies de forma sencilla.
        // Lo más fácil es que PotWithPlants siga teniendo List<PlantEntity>
        // y el PlantRepository se encargue de "enriquecer" esas PlantEntity
        // con sus SpeciesEntity.
        // O, que el PotRepository devuelva un Pot, y luego el ViewModel
        // o UseCase cargue las PlantWithSpecies para ese Pot.

        // Por simplicidad para PotItem, mantengamos que PotRepository carga
        // Plantas que YA tienen su objeto Species (gracias a PlantRepository).
        // Esto significa que el mapeo de PotWithPlants a Pot (modelo UI)
        // necesitará acceso al PlantRepository o a un SpeciesRepository para
        // obtener los detalles de la especie para cada planta.

        // Alternativa para PotWithPlants si PotDao obtiene PlantEntity:
        // El mapeador de PotWithPlants a Pot (modelo UI) tendría que
        // cargar las Species para cada PlantEntity.
        // Esto se complica.

        // Opción más viable para PotListScreen:
        // Que Pot siga teniendo plants: List<Plant>, y que el PlantRepository
        // ya haya hecho el trabajo de que cada Plant tenga su objeto Species.
        // Esto implica que la relación original en PotDao que carga PotWithPlants
        // (donde PlantEntity aún tenía speciesId) es suficiente.
        // El cambio clave es que el modelo Pot.plants ahora es List<Plant (modelo UI)>
        // y el Plant (modelo UI) tiene un objeto Species.
        // El `PotRepository` al mapear `PotWithPlants` (de Room) a `Pot` (UI)
        // llamará al `PlantRepository` (o `SpeciesRepository`) para poblar los detalles de la especie.
        // Esto puede ser ineficiente (N+1 querys).

        // MEJOR ENFOQUE PARA PotWithPlants y PotDao:
        // Que el DAO obtenga PlantWithSpecies directamente para la relación en Pot.
        // Esto requiere que Room soporte anidar relaciones o usar un @Map.
        // Si no, la carga de Species para cada planta de una maceta se hará en el Repository/ViewModel.
        entity = PlantEntity::class, // Sigue siendo PlantEntity
        parentColumn = "id",
        entityColumn = "potId"
    )
    val plants: List<PlantEntity> // Mantenemos List<PlantEntity> aquí
)
data class PotWithPlants( // Esta es la que usa el PotDao para cargar una maceta con sus plantas
    @Embedded val pot: PotEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "potId"
    )
    val plants: List<PlantEntity> // <<<--- OJO: Sigue siendo List<PlantEntity>
)