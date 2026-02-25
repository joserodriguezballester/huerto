package com.example.jardineria2025.data.database.entity


import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "species",
    indices = [Index(value = ["scientificName"], unique = true)] // Nombre científico debería ser único
)
data class SpeciesEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val scientificName: String,         // Ej: "Monstera deliciosa"
    val commonName: String?,            // Ej: "Costilla de Adán"
    val description: String?,
    val careInstructions: String?,      // Instrucciones generales de cuidado para la especie
    val sunlightNeeds: String?,         // Ej: "Luz indirecta brillante", "Sombra parcial"
    val wateringNeeds: String?,         // Ej: "Regar cuando el sustrato esté seco", "Mantener húmedo"
    val floweringSeason: String?,       // Ej: "Primavera", "Verano"
    val soilType: String?,              // Ej: "Bien drenado", "Ácido"
    val nativeArea: String?,            // Ej: "Selvas tropicales de México"
    val genericImageUri: String? = null // URI de una imagen genérica representativa de la especie
    // Otros campos relevantes: toxicidad, temperatura ideal, humedad, etc.
)
