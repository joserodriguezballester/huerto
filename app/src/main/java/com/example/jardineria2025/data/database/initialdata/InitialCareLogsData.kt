package com.example.jardineria2025.data.database.initialdata

import com.example.jardineria2025.BuildConfig
import com.example.jardineria2025.data.database.entity.CareLogEntity

object InitialCareLogsData {
    private val suegraImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/plant_suegra_ficus"
    private val brazoMorenoImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/plant_brazo_moreno"
    private val moneyImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/plant_money"
    private val malaEspinaImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/plant_mala_espina"
    private val palmeraEspinadaImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/plant_palmera_espinada"
    private val yayaMayorImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/plant_yaya_mayor"
    private val duraImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/plant_dura"
    private val palmeraSecaImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/plant_palmera_seca"


    val CARE_LOG_LIST = listOf(
        // Cuidados para Mony (Poto) (plantId = 1)
        CareLogEntity(
            plantId = 1,
            careType = "Riego",
            date = "20-01-2023",
            notes = "Riego ligero",
            imageUri = suegraImageUri
        ),
        CareLogEntity(
            plantId = 1,
            careType = "Observación",
            date = "25-01-2023",
            notes = "Hoja nueva apareciendo",
            imageUri = suegraImageUri
        ),

        // Cuidados para Costillita (plantId = 2)
        CareLogEntity(
            plantId = 2,
            careType = "Riego",
            date = "22-01-2023",
            notes = "Sustrato seco, riego moderado",
            imageUri = brazoMorenoImageUri
        ),

        // Cuidados para Rosita (plantId = 3)
        CareLogEntity(
            plantId = 3,
            careType = "Poda",
            date = "05-03-2023",
            notes = "Poda de formación",
            imageUri = brazoMorenoImageUri
        ),
        CareLogEntity(
            plantId = 3,
            careType = "Abonado",
            date = "10-03-2023",
            notes = "Abono para floración",
            imageUri = brazoMorenoImageUri
        ),

        // Cuidados para Aloecito (plantId = 6)
        CareLogEntity(
            plantId = 6,
            careType = "Trasplante",
            date = "20-03-2023",
            notes = "Trasplantado a maceta de cocina",
            imageUri = null
        )
    )
}