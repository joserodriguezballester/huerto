package com.example.jardineria2025.data.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.jardineria2025.data.database.entity.PlantEntity
import com.example.jardineria2025.data.database.entity.SpeciesEntity

data class PlantWithSpecies(
    @Embedded val plant: PlantEntity,
    @Relation(
        parentColumn = "speciesId", // Campo 'speciesId' en PlantEntity
        entityColumn = "id"         // Campo 'id' en SpeciesEntity
    )
    val species: SpeciesEntity
)