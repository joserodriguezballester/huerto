package com.example.jardineria2025.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Grass
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Species : BottomNavItem(
        route = Screen.SpeciesListScreen.route,
        title = "Especies",
        icon = Icons.Filled.Eco
    )

    object Pots : BottomNavItem(
        route = Screen.PotListScreen.route,
        title = "Macetas",
        icon = Icons.Filled.FilterVintage
    )

    object Plants : BottomNavItem(
        route =Screen.PlantListScreen.route,
        title = "Plantas",
        icon = Icons.Filled.Grass
    )

    object CareLogs : BottomNavItem(
        route = Screen.CareLogOverviewScreen.route,
        title = "Cuidados",
        icon = Icons.Filled.CalendarToday
    )
}

// Lista de items para iterar
val bottomNavItems = listOf(
    BottomNavItem.Pots,
    BottomNavItem.Plants,
    BottomNavItem.Species,
 //   BottomNavItem.CareLogs
)
