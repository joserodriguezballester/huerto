package com.example.jardineria2025.data.model


import com.example.jardineria2025.data.database.entity.CareLogEntity
import com.example.jardineria2025.data.database.entity.PlantEntity
import com.example.jardineria2025.data.database.entity.PotEntity
import com.example.jardineria2025.data.database.entity.SpeciesEntity
import com.example.jardineria2025.data.database.relation.PlantWithSpecies


// Pot Mappers
fun PotEntity.toDomainModel(): Pot = Pot(
    id = this.id,
    name = this.name,
    location = this.location,
    startDate = this.startDate,
    imageUri = this.imageUri,
    plants = emptyList() // Puedes cargar las plantas aquí si es necesario

)

fun Pot.toEntity(): PotEntity = PotEntity(
    id = this.id,
    name = this.name,
    location = this.location,
    startDate = this.startDate,
    imageUri = this.imageUri
)

// Plant Mappers



// CareLog Mappers
fun CareLogEntity.toDomainModel(): CareLog = CareLog(id, plantId, careType, date, notes, imageUri)
fun CareLog.toEntity(): CareLogEntity = CareLogEntity(id, plantId, careType, date, notes, imageUri)
// De Modelo de UI a Entity (útil para insertar/actualizar)

fun SpeciesEntity.toDomainModel(): Species = Species(
    id = this.id,
    scientificName = this.scientificName,
    commonName = this.commonName,
    description = this.description,
    careInstructions = this.careInstructions,
    sunlightNeeds = this.sunlightNeeds,
    wateringNeeds = this.wateringNeeds,
    floweringSeason = this.floweringSeason,
    soilType = this.soilType,
    nativeArea = this.nativeArea,
    genericImageUri = this.genericImageUri
)

fun Species.toEntity(): SpeciesEntity = SpeciesEntity(
    id = this.id,
    scientificName = this.scientificName,
    commonName = this.commonName,
    description = this.description,
    careInstructions = this.careInstructions,
    sunlightNeeds = this.sunlightNeeds,
    wateringNeeds = this.wateringNeeds,
    floweringSeason = this.floweringSeason,
    soilType = this.soilType,
    nativeArea = this.nativeArea,
    genericImageUri = this.genericImageUri
)
fun PlantWithSpecies.toDomainModel(): Plant = Plant(
    id = this.plant.id,
    species = this.species.toDomainModel(), // Mapear la SpeciesEntity anidada
    customName = this.plant.customName,
    potId = this.plant.potId,
    plantingDate = this.plant.plantingDate,
    mainImageUri = this.plant.mainImageUri
)

// El mapeador Plant.toEntity() necesitará speciesId
fun Plant.toEntity(): PlantEntity = PlantEntity(
    id = this.id,
    speciesId = this.species.id, // <<<--- Obtener el ID de la especie
    customName = this.customName,
    potId = this.potId,
    plantingDate = this.plantingDate,
    mainImageUri = this.mainImageUri
)

// Para listas
//fun List<PlantEntity>.toDomainModel(): List<Plant> {
//    return this.map { it.toDomainModel() }
//}