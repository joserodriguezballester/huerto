package com.example.jardineria2025.data.model

data class Pot(
    val id: Int = 0,
    val name: String,
    val location: String?,
    val startDate: String?,
    val imageUri: String? = null,
    // Podrías añadir aquí una lista de Plantas si sueles cargar una maceta con sus plantas
     val plants: List<Plant> = emptyList()
)