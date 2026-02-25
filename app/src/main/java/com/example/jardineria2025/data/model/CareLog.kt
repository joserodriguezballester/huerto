package com.example.jardineria2025.data.model

data class CareLog(
    val id: Int = 0,
    val plantId: Int,
    val careType: String,
    val date: String,
    val notes: String?,
    val imageUri: String? = null
)