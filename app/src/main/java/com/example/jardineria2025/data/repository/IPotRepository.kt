package com.example.jardineria2025.data.repository

import com.example.jardineria2025.data.model.Pot
import kotlinx.coroutines.flow.Flow

interface IPotRepository {
    fun getAllPots(): Flow<List<Pot>>
    fun getPotById(id: Int): Flow<Pot?>
    suspend fun insertPot(pot: Pot): Long
    suspend fun updatePot(pot: Pot)
    suspend fun deletePot(pot: Pot)
}