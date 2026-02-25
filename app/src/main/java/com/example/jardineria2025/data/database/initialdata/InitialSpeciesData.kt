package com.example.jardineria2025.data.database.initialdata

import com.example.jardineria2025.BuildConfig
import com.example.jardineria2025.data.database.entity.SpeciesEntity

object InitialSpeciesData {

    // URI de recurso para la imagen genérica de Monstera (asumiendo que está en res/drawable/monstera_generic.jpg)
    private val kalanchoeImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/species_kalanchoe_generic"
    private val ficusImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/species_ficus_generic"
    private val pothosImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/species_pothos_generic"
    private val moneyImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/species_money_generic"
    private val pachypodiumGenericImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/species_pachypodium_generic"
    private val dracaenaGenericImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/species_dracaena_generic"
    private val catharanthusImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/species_catharanthus_generic"
    private val sansevieriaImageUri=
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/species_sansevieria_generic"

    private val acanthocereusImageUri =
            "android.resource://${BuildConfig.APPLICATION_ID}/drawable/species_acanthocereus_generic"

    private val sinImagenImageUri =
        "android.resource://${BuildConfig.APPLICATION_ID}/drawable/sin_imagen"
    val SPECIES_LIST = listOf(
        SpeciesEntity(
            id = 1,
            scientificName = "Monstera deliciosa",
            commonName = "Costilla de Adán",
            genericImageUri = sinImagenImageUri, // Usar la variable
            description = "Planta tropical de interior popular por sus grandes hojas fenestradas.",
            careInstructions = "Luz indirecta brillante, regar cuando la parte superior del sustrato esté seca.",
            sunlightNeeds = "Media-Alta indirecta",
            wateringNeeds = "Moderado",
            floweringSeason = "Rara vez en interior",
            soilType = "Bien drenado, rico en materia orgánica",
            nativeArea = "Selvas tropicales de México y América Central"
        ),
        SpeciesEntity(
            id = 2,
            scientificName = "Ficus elastica 'Tineke'",
            commonName = "Ficus Tineke",
            genericImageUri = ficusImageUri, // Puedes usar Uri.fromFile(...) si tienes la imagen local
            description = "Planta de interior muy decorativa con hojas variegadas en tonos verde, crema y rosa. Purificadora de aire y de fácil mantenimiento.",
            careInstructions = "Requiere luz brillante indirecta. Regar cuando el sustrato esté seco al tacto. Evitar encharcamientos. Limpiar las hojas regularmente.",
            sunlightNeeds = "Media-Alta indirecta",
            wateringNeeds = "Moderado, dejar secar la capa superior del sustrato",
            floweringSeason = "Rara vez florece en interior",
            soilType = "Sustrato turboso con buen drenaje",
            nativeArea = "India e Indonesia"
        ),
        SpeciesEntity(
            id = 3,
            scientificName = "Dracaena fragrans",
            commonName = "Tronco de Brasil",
            genericImageUri = dracaenaGenericImageUri, // Usar la variable correspondiente
            description = "Planta de interior resistente, conocida por su tallo leñoso y hojas largas y arqueadas de color verde brillante.",
            careInstructions = "Prefiere luz indirecta, riego moderado dejando secar la capa superior del sustrato entre riegos.",
            sunlightNeeds = "Media indirecta",
            wateringNeeds = "Moderado",
            floweringSeason = "Rara vez florece en interior",
            soilType = "Sustrato bien drenado con mezcla de turba y perlita",
            nativeArea = "África tropical, especialmente en regiones como Uganda y Guinea"
        ),
        SpeciesEntity(
            id = 4,
            scientificName = "Catharanthus roseus",
            commonName = "Vinca de Madagascar, Pervinca rosa",
            genericImageUri = catharanthusImageUri, // Usar la variable correspondiente
            description = "Planta ornamental perenne conocida por sus flores de cinco pétalos, comúnmente rosadas, blancas o púrpuras. Muy resistente y de floración prolongada.",
            careInstructions = "Requiere luz solar directa o parcial, riego moderado dejando secar ligeramente el sustrato entre riegos. Evitar el exceso de humedad.",
            sunlightNeeds = "Alta o parcial",
            wateringNeeds = "Moderado",
            floweringSeason = "Primavera a otoño, especialmente en climas cálidos",
            soilType = "Sustrato bien drenado, ligeramente ácido y rico en materia orgánica",
            nativeArea = "Madagascar"
        ),
        SpeciesEntity(
            id = 5,
            scientificName = "Mentha spicata",
            commonName = "Menta",
            genericImageUri = sinImagenImageUri, // Usar la variable correspondiente
            description = "Planta aromática perenne con hojas verdes dentadas y un aroma mentolado característico. Muy utilizada en cocina, infusiones y medicina natural.",
            careInstructions = "Requiere luz solar parcial o plena, riego frecuente para mantener el sustrato húmedo pero no encharcado. Poda regular para evitar floración temprana.",
            sunlightNeeds = "Alta o parcial",
            wateringNeeds = "Frecuente",
            floweringSeason = "Verano",
            soilType = "Sustrato húmedo, bien drenado y rico en nutrientes",
            nativeArea = "Europa y Asia occidental"
        ),
        SpeciesEntity(
            id = 6,
            scientificName = "Sansevieria trifasciata",
            commonName = "Lengua de suegra",
            genericImageUri = sansevieriaImageUri, // Usar la variable correspondiente
            description = "Planta de interior muy resistente, conocida por sus hojas verticales en forma de espada con franjas verdes. Ideal para purificar el aire y decorar espacios urbanos.",
            careInstructions = "Requiere luz indirecta o sombra parcial, riego escaso (una vez cada 2 semanas), y sustrato bien drenado. Evitar el exceso de agua.",
            sunlightNeeds = "Baja a media",
            wateringNeeds = "Escaso",
            floweringSeason = "Ocasional en primavera o verano, pero no es común",
            soilType = "Sustrato arenoso o universal con buen drenaje",
            nativeArea = "África occidental tropical"
        ),
        SpeciesEntity(
            id = 7,
            scientificName = "Gasteria spp.",
            commonName = "Gasteria",
            genericImageUri = sinImagenImageUri, // Usar la variable correspondiente
            description = "Suculenta de hojas gruesas y moteadas, dispuestas en roseta o espiral. Muy resistente y decorativa, ideal para espacios urbanos.",
            careInstructions = "Requiere luz indirecta, riego muy escaso y sustrato bien drenado. Evitar el exceso de agua.",
            sunlightNeeds = "Media a baja",
            wateringNeeds = "Muy escaso",
            floweringSeason = "Primavera, aunque no siempre florece en maceta",
            soilType = "Sustrato para cactus o suculentas",
            nativeArea = "Sudáfrica"
        ),
        SpeciesEntity(
            id = 8,
            scientificName = "Euphorbia milii",
            commonName = "Corona de espinas",
            genericImageUri = sinImagenImageUri, // Usar la variable correspondiente
            description = "Planta ornamental con tallos espinosos y flores pequeñas de colores vivos. Muy resistente y decorativa, ideal para exteriores soleados.",
            careInstructions = "Requiere luz solar directa, riego moderado dejando secar el sustrato entre riegos. Evitar el exceso de agua y proteger del frío intenso.",
            sunlightNeeds = "Alta",
            wateringNeeds = "Moderado",
            floweringSeason = "Primavera a otoño, aunque puede florecer todo el año en climas cálidos",
            soilType = "Sustrato bien drenado, tipo cactus",
            nativeArea = "Madagascar"
        ),
        SpeciesEntity(
            id = 9,
            scientificName = "Pelargonium × hortorum",
            commonName = "Geranio zonal",
            genericImageUri = sinImagenImageUri, // Usar la variable correspondiente
            description = "Planta ornamental muy popular por sus flores coloridas y su resistencia. Ideal para balcones, jardineras y espacios soleados.",
            careInstructions = "Requiere al menos 6 horas de sol directo al día, riego moderado dejando secar la capa superior del sustrato, poda regular para estimular la floración.",
            sunlightNeeds = "Alta",
            wateringNeeds = "Moderado",
            floweringSeason = "Primavera a otoño",
            soilType = "Sustrato bien drenado, ligeramente seco",
            nativeArea = "Híbrido originado en Europa a partir de especies sudafricanas"
        ),
        SpeciesEntity(
            id = 10,
            scientificName = "Mammillaria elongata",
            commonName = "Cactus dedo de oro",
            genericImageUri = sinImagenImageUri,
            description = "Cactus pequeño y cilíndrico con múltiples tallos cubiertos de espinas doradas o blancas. Muy popular en arreglos de suculentas por su forma compacta.",
            careInstructions = "Requiere luz solar directa, riego muy escaso y sustrato arenoso. Evitar el exceso de humedad.",
            sunlightNeeds = "Alta",
            wateringNeeds = "Muy escaso",
            floweringSeason = "Primavera",
            soilType = "Sustrato para cactus, bien drenado",
            nativeArea = "México"
        ),
        SpeciesEntity(
            id = 11,
            scientificName = "Euphorbia trigona",
            commonName = "Cactus africano",
            genericImageUri = sinImagenImageUri,
            description = "Planta suculenta con tallos verticales espinosos y hojas alargadas. Aunque se parece a un cactus, pertenece al género Euphorbia.",
            careInstructions = "Requiere luz solar directa o parcial, riego moderado dejando secar el sustrato entre riegos. No tolera heladas.",
            sunlightNeeds = "Alta o parcial",
            wateringNeeds = "Moderado",
            floweringSeason = "Rara vez florece en interiores",
            soilType = "Sustrato para cactus o suculentas",
            nativeArea = "África tropical"
        ),
        SpeciesEntity(
            id = 12,
            scientificName = "Chamaedorea elegans",
            commonName = "Pacaya",
            genericImageUri = sinImagenImageUri, // Usar la variable correspondiente
            description = "Palmera ornamental de porte pequeño, ideal para interiores y balcones protegidos. Sus hojas verdes arqueadas le dan un aspecto tropical y elegante.",
            careInstructions = "Prefiere luz indirecta o sombra parcial, riego moderado dejando secar ligeramente el sustrato entre riegos. Evitar corrientes de aire y exceso de sol directo.",
            sunlightNeeds = "Media a baja",
            wateringNeeds = "Moderado",
            floweringSeason = "Primavera a verano (flores discretas)",
            soilType = "Sustrato universal con buen drenaje",
            nativeArea = "Selvas tropicales de México y Guatemala"
        ),
        SpeciesEntity(
            id = 13,
            scientificName = "Kalanchoe blossfeldiana",
            commonName = "Kalanchoe",
            genericImageUri = kalanchoeImageUri, // Usar la variable correspondiente
            description = "Suculenta ornamental muy popular por sus flores brillantes y su resistencia. Ideal para balcones, jardineras y espacios interiores bien iluminados.",
            careInstructions = "Requiere luz solar directa o parcial, riego moderado dejando secar el sustrato entre riegos. Evitar el exceso de agua.",
            sunlightNeeds = "Alta o parcial",
            wateringNeeds = "Moderado",
            floweringSeason = "Invierno a primavera, aunque puede florecer varias veces al año",
            soilType = "Sustrato para suculentas, bien drenado",
            nativeArea = "Madagascar"
        ),
//    REPE
//        SpeciesEntity(
//            id = 14,
//            scientificName = "Catharanthus roseus",
//            commonName = "Pervinca rosa",
//            genericImageUri = kalanchoeImageUri, // Usar la variable correspondiente
//            description = "Planta ornamental de hojas verdes brillantes y flores pequeñas en tonos rosados o blancos. Muy resistente, con floración prolongada y fácil de cuidar.",
//            careInstructions = "Requiere luz solar directa o parcial, riego moderado dejando secar la capa superior del sustrato entre riegos. Tolera calor y sequía.",
//            sunlightNeeds = "Alta",
//            wateringNeeds = "Moderado",
//            floweringSeason = "Primavera a otoño",
//            soilType = "Sustrato universal bien drenado",
//            nativeArea = "Madagascar"
//        ),
        SpeciesEntity(
            id = 15,
            scientificName = "Epipremnum aureum",
            commonName = "Pothos dorado",
            genericImageUri = pothosImageUri, // Usar la variable correspondiente
            description = "Planta trepadora de hojas verdes con vetas amarillas, muy resistente y decorativa. Ideal para interiores, balcones y espacios con luz indirecta.",
            careInstructions = "Prefiere luz indirecta, aunque tolera sombra. Riego moderado dejando secar la capa superior del sustrato. Puede trepar si se le da soporte.",
            sunlightNeeds = "Media",
            wateringNeeds = "Moderado",
            floweringSeason = "Rara vez florece en interiores",
            soilType = "Sustrato universal bien drenado",
            nativeArea = "Islas Salomón (Pacífico sur)"
        ),
        SpeciesEntity(
            id = 16,
            scientificName = "Plectranthus verticillatus",
            commonName = "Planta del dinero",
            genericImageUri = moneyImageUri, // Usar la variable correspondiente
            description = "Planta ornamental de porte rastrero con hojas verdes brillantes y bordes dentados. Muy resistente y fácil de cuidar, ideal para interiores y balcones.",
            careInstructions = "Prefiere luz indirecta o semisombra, riego moderado dejando secar ligeramente el sustrato entre riegos. Puede podarse para mantener su forma compacta.",
            sunlightNeeds = "Media",
            wateringNeeds = "Moderado",
            floweringSeason = "Primavera a verano (flores pequeñas y discretas)",
            soilType = "Sustrato universal bien drenado",
            nativeArea = "África austral"
        ),
        SpeciesEntity(
            id = 17,
            scientificName = "Pachypodium lamerei",
            commonName = "Palma de Madagascar",
            genericImageUri = pachypodiumGenericImageUri, // Usar la variable correspondiente
            description = "Suculenta arbórea con tallo espinoso y hojas alargadas en la parte superior, que recuerda a una palmera. Muy decorativa y resistente a la sequía.",
            careInstructions = "Requiere luz solar directa, riego escaso dejando secar completamente el sustrato entre riegos. Evitar el frío intenso.",
            sunlightNeeds = "Alta",
            wateringNeeds = "Baja",
            floweringSeason = "Verano (flores blancas con centro amarillo)",
            soilType = "Sustrato para cactus y suculentas, bien drenado",
            nativeArea = "Madagascar"
        ),
        SpeciesEntity(
            id = 18,
            scientificName = "Acanthocereus tetragonus",
            commonName = "Cactus Castillo de Hadas",
            genericImageUri = acanthocereusImageUri, // Usar la variable
            description = "Cactus columnar muy ramificado con forma que recuerda a las torres de un castillo medieval.",
            careInstructions = "Ubicar en lugar con luz solar directa, regar solo cuando el sustrato esté completamente seco.",
            sunlightNeeds = "Alta, pleno sol",
            wateringNeeds = "Bajo",
            floweringSeason = "Floración nocturna ocasional",
            soilType = "Sustrato arenoso, bien drenado",
            nativeArea = "Sur de EE.UU., México, América Central y el Caribe"
        )
    )
}