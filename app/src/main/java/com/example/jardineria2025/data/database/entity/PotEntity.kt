package com.example.jardineria2025.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pots")
data class PotEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,             // ej: "Maceta balcón 1"
    val location: String?,        // ej: "Balcón", "Terraza", "Interior Salón"
    val startDate: String?,        // ej: "2023-01-15" (o Long para timestamp)
    val imageUri: String? = null
    // Fecha en que se empezó a usar la maceta, podría ser la fecha de la primera planta
)