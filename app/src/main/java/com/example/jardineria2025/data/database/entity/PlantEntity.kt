package com.example.jardineria2025.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "plants",
    foreignKeys = [
        ForeignKey(
            entity = PotEntity::class,
            parentColumns = ["id"],
            childColumns = ["potId"],
            onDelete = ForeignKey.CASCADE // Si se borra una maceta, se borran sus plantas
        ),
        ForeignKey( // <<<--- NUEVA FOREIGN KEY PARA SPECIES
            entity = SpeciesEntity::class,
            parentColumns = ["id"],
            childColumns = ["speciesId"],
            onDelete = ForeignKey.RESTRICT // O SET_NULL si quieres mantener la planta si se borra la especie
        )
    ],
    indices = [Index(value = ["potId"]), Index(value = ["speciesId"])]

)
data class PlantEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val speciesId: Int,          // ej: "Aloe vera", "Monstera deliciosa" (nombre científico o común de la especie)
    val customName: String?,      // ej: "Aloecito", "Mony" (nombre personalizado que le das)
    val potId: Int,               // Clave foránea que referencia a PotEntity.id
    val plantingDate: String,     // ej: "2023-03-10" (fecha en que se plantó ESTE ejemplar)
    val mainImageUri: String? = null // URI de la foto principal de esta planta
)