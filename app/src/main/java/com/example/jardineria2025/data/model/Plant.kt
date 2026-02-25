package com.example.jardineria2025.data.model

import androidx.annotation.DrawableRes

data class Plant(
    val id: Int = 0,
    val species: Species,
    val customName: String?,
    val potId: Int, // Mantienes el potId para saber a qué maceta pertenece
    val plantingDate: String,
    val mainImageUri: String? = null
    // Podrías añadir aquí una lista de CareLogs si sueles cargar una planta con sus cuidados
    // val careLogs: List<CareLog> = emptyList()
)