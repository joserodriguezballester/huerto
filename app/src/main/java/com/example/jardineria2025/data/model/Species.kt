package com.example.jardineria2025.data.model

data class Species(
    val id: Int = 0,
    val scientificName: String,
    val commonName: String?,
    val description: String?,
    val careInstructions: String?,
    val sunlightNeeds: String?,
    val wateringNeeds: String?,
    val floweringSeason: String?,
    val soilType: String?,
    val nativeArea: String?,
    val genericImageUri: String? = null
)