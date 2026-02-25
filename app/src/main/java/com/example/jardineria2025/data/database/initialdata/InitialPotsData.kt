package com.example.jardineria2025.data.database.initialdata

import com.example.jardineria2025.BuildConfig
import com.example.jardineria2025.data.database.entity.PotEntity

object InitialPotsData {

    val POT_LIST = listOf(
        PotEntity(
            id = 1,
            name = "Suegra Ficus",
            location = "Comedor",
            startDate = "10-03-2024",
            imageUri = "android.resource://${BuildConfig.APPLICATION_ID}/drawable/pot_suegra_ficus"
        ),
        PotEntity(
            id = 2,
            name = "Altura Botánica",
            location = "Balcón 1",
            startDate = "15-02-2023",
            imageUri = "android.resource://${BuildConfig.APPLICATION_ID}/drawable/pot_altura_botanica"
        ),
        PotEntity(
            id = 3,
            name = "Desierto Florido",
            location = "Mesa Balcon",
            startDate = "01-04-2024",
            imageUri = "android.resource://${BuildConfig.APPLICATION_ID}/drawable/pot_desierto_florido"
        ),
        PotEntity(
            id = 4,
            name = "Dúo Contraste",
            location = "Balcón 4",
            startDate = "20-03-2024",
            imageUri = "android.resource://${BuildConfig.APPLICATION_ID}/drawable/pot_duo_contraste"
        ),
        PotEntity(
            id = 5,
            name = "Espina Zen",
            location = "Balcón 3",
            startDate = "05-05-2024",
            imageUri = "android.resource://${BuildConfig.APPLICATION_ID}/drawable/pot_espina_zen"
        ),
        PotEntity(
            id = 6,
            name = "Fiesta Silvestre",
            location = "Balcón 2",
            startDate = "12-06-2024",
            imageUri = "android.resource://${BuildConfig.APPLICATION_ID}/drawable/pot_fiesta_silvestre"
        ),
        PotEntity(
            id = 7,
            name = "Poto",
            location = "Columna en Balcon ",
            startDate = "08-01-2024",
            imageUri = "android.resource://${BuildConfig.APPLICATION_ID}/drawable/pot_poto"
        ),
        PotEntity(
            id = 8,
            name = "Sombra Viva",
            location = "Mesa Balcon",
            startDate = "22-02-2024",
            imageUri = "android.resource://${BuildConfig.APPLICATION_ID}/drawable/pot_sombra_viva"
        ),
        PotEntity(
            id = 9,
            name = "Suspiro Carmesí",
            location = "Mesa Balcon",
            startDate = "30-03-2024",
            imageUri = "android.resource://${BuildConfig.APPLICATION_ID}/drawable/pot_suspiro_carmesi"
        )
    )

}