package com.example.jardineria2025.data.database.initialdata

import com.example.jardineria2025.BuildConfig
import com.example.jardineria2025.data.database.entity.PlantEntity

object InitialPlantsData {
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






    // Usamos los IDs de las especies y macetas definidas en los otros archivos
    val PLANT_LIST = listOf(

        PlantEntity(
            id = 1,
            speciesId = 15, // Phothos Dorados
            customName = "Suegricus",
            potId = 1, // "Suegra Ficus"
            plantingDate = "15-01-2023",
            mainImageUri = suegraImageUri
        ),

        // Plantas en Jardinera Balcón (potId = 2)
        PlantEntity(
            id = 2,
            speciesId = 3, //  Tronco de Brasil
            customName = "Brazo moreno",
            potId = 2,
            plantingDate = "20-01-2023",
            mainImageUri = brazoMorenoImageUri
        ),

        PlantEntity(
            id = 3,
            speciesId = 16,//Planta del dinero
            customName = "Money",
            potId = 2,
            plantingDate = "01-03-2023",
            mainImageUri = moneyImageUri
        ),

        // Plantas en Desierto Florido (potId = 3)
        PlantEntity(
            id = 4,
            speciesId =10, // Cactus de Oro
            customName = "Mala Espina",
            potId = 3,
            plantingDate = "10-03-2023",
            mainImageUri = malaEspinaImageUri
        ),
        PlantEntity(
            id = 5,
            speciesId = 13, // Cactus Africano
            customName = "Palmera Espinada",
            potId = 3,
            plantingDate = "05-04-2023",
            mainImageUri = palmeraEspinadaImageUri
        ),

        PlantEntity(
            id = 6,
            speciesId = 11,
            customName = "Yaya Mayor",
            potId = 3,
            plantingDate = "20-03-2023",
            mainImageUri = yayaMayorImageUri
        ),

// Plantas en Desierto Florido (potId = 4 Dúo Contraste)
        PlantEntity(
            id = 7,
            speciesId = 13,
            customName = "Dura",
            potId = 4,
            plantingDate = "20-03-2023",
            mainImageUri = duraImageUri
        ),
        PlantEntity(
            id = 8,
            speciesId = 12,
            customName = "Palmera Seca",
            potId = 4,
            plantingDate = "20-03-2023",
            mainImageUri = palmeraSecaImageUri
        ),

//TODO POR AQUI, RELLENAR PLANTAS DE LAS OTRAS MACETAS
    )
}