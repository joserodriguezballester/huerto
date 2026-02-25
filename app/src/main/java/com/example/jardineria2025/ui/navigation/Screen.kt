package com.example.jardineria2025.ui.navigation

sealed class Screen(val route: String) {
    object PotListScreen : Screen("pot_list_screen")
    object AddEditPotScreen : Screen("add_edit_pot_screen") // Ruta base para añadir/editar
    object PotDetailScreen : Screen("pot_detail_screen")
    object PlantListScreen : Screen("plant_list_screen")

    // object AddPlant : Screen("add_plant_screen")
    object AddEditPlantScreen : Screen("add_edit_plant_screen") // <<<--- NUEVA O MODIFICADA

    object SpeciesListScreen : Screen("species_list_screen")
    object SpeciesDetailScreen : Screen("species_detail_screen")

    object AddEditSpeciesScreen : Screen("add_edit_species_screen")
//    object PlantListOverviewScreen :
//        Screen("plant_list_overview_screen") // Pantalla general de plantas

    object PlantDetailScreen : Screen("plant_detail_screen")
    object CareLogOverviewScreen : Screen("care_log_overview_screen")
    object CareLogListScreen : Screen("care_log_list_screen")

    object AddEditCareLogScreen : Screen("add_edit_care_log_screen") // <<<--- AÑADIR ESTA

}