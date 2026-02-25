package com.example.jardineria2025.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "care_logs",
    foreignKeys = [
        ForeignKey(
            entity = PlantEntity::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE // Si se borra una planta, se borran sus registros de cuidados
        )
    ],
    indices = [Index(value = ["plantId"])] // Index para queries por plantId
)
data class CareLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val plantId: Int,             // Clave foránea que referencia a PlantEntity.id
    val careType: String,         // ej: "Riego", "Poda", "Abonado", "Trasplante", "Observación" (Considera un Enum o constantes)
    val date: String,             // ej: "2023-03-15" (o Long para timestamp)
    val notes: String?,
    val imageUri: String? = null  // URI de una foto opcional para este registro de cuidado
)