package com.example.jardineria2025.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.jardineria2025.ui.screens.AddEditCareLogScreen
import com.example.jardineria2025.ui.screens.AddEditPlantScreen
import com.example.jardineria2025.ui.screens.AddEditPotScreen
import com.example.jardineria2025.ui.screens.AddEditSpeciesScreen
import com.example.jardineria2025.ui.screens.CareLogListScreen
import com.example.jardineria2025.ui.screens.PlantDetailScreen
import com.example.jardineria2025.ui.screens.PlantListScreen
import com.example.jardineria2025.ui.screens.PotDetailScreen
import com.example.jardineria2025.ui.screens.PotListScreen
import com.example.jardineria2025.ui.screens.SpeciesDetailScreen
import com.example.jardineria2025.ui.screens.SpeciesListScreen
import com.example.jardineria2025.ui.theme.Jardineria2025Theme

// Esta es la función que llamarás desde MainActivity
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    MainAppScaffold(navController = navController)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(
    navController: NavHostController // Recibe el NavController
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        AppNavHost(navController = navController, paddingValues = innerPadding)
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    paddingValues: PaddingValues // Para aplicar el padding del Scaffold al NavHost
) {
    NavHost(
        navController = navController,
        startDestination = Screen.PotListScreen.route, // La pantalla de inicio es una de las del BottomNav
        modifier = Modifier.padding(paddingValues)
    ) {

        composable(Screen.PotListScreen.route) {
            PotListScreen(
                navController = navController,
                mainScaffoldPadding = paddingValues
            )
        }
        composable(Screen.PlantListScreen.route) {
            PlantListScreen(
                navController = navController,
                mainScaffoldPadding = paddingValues
            )
        }
        composable(Screen.SpeciesListScreen.route) {
            SpeciesListScreen(
                navController = navController,
                mainScaffoldPadding = paddingValues
            )

        }
        composable(Screen.CareLogOverviewScreen.route) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Pantalla General de Cuidados (Pendiente)")
            }
        }

        // --- Rutas que NO están en la Bottom Navigation Bar directamente ---
        // (Se navega a ellas desde otras pantallas)
//        composable(
//            route = "${Screen.AddEditPotScreen.route}?potId={potId}",
//            arguments = listOf(navArgument("potId") {
//                type = NavType.StringType
//                nullable = true
//                defaultValue = null
//            })
//        ) { backStackEntry ->
//            val potIdString = backStackEntry.arguments?.getString("potId")
//            AddEditPotScreen(
//                navController = navController,
//                potId = potIdString?.toIntOrNull()
//            )
//        }
        composable(
            // Incorrecto (probablemente): "${Screen.AddEditPotScreen.route}/{potId}"
            // CORRECTO: Usa '?' para el parámetro opcional
            route = "${Screen.AddEditPotScreen.route}?potId={potId}",
            arguments = listOf(
                navArgument("potId") {
                    type = NavType.IntType
                    defaultValue = -1 // MUY IMPORTANTE: -1 indica modo "Añadir"
                }
            )
        ) { backStackEntry ->
            // Recupera el ID. Será -1 si no se pasó (modo añadir).
            val potId = backStackEntry.arguments?.getInt("potId") ?: -1

            AddEditPotScreen(
                navController = navController,
                potId = potId, // Pasa el ID a la pantalla de edición
                mainScaffoldPadding = paddingValues // o como lo llames
            )
        }



        composable(
            route = "${Screen.PotDetailScreen.route}/{potId}",
            arguments = listOf(navArgument("potId") { type = NavType.IntType })
        ) { backStackEntry ->
            val potId = backStackEntry.arguments?.getInt("potId")
            if (potId != null) {
                PotDetailScreen(
                    navController = navController,
                    potId = potId,
                    //       mainScaffoldPadding = paddingValues
                )
            } else {
                // Manejar el caso de ID no válido, quizás navegar hacia atrás o mostrar un error
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("ID de maceta no válido.")
                }
            }
        }

        composable(
            route = "${Screen.PlantDetailScreen.route}/{plantId}",
            arguments = listOf(navArgument("plantId") { type = NavType.IntType })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getInt("plantId")
            if (plantId != null) {
                PlantDetailScreen(
                    navController = navController,
                    //  mainScaffoldPadding = paddingValues,
                    plantId = plantId
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("ID de planta no válido.")
                }
            }
        }

        // Composable para SpeciesDetailScreen
        composable(
            route = "${Screen.SpeciesDetailScreen.route}/{speciesId}", // Ruta con argumento
            arguments = listOf(navArgument("speciesId") { type = NavType.IntType })
        ) { backStackEntry ->
            val speciesId = backStackEntry.arguments?.getInt("speciesId")
            if (speciesId != null) {
                SpeciesDetailScreen(navController = navController, speciesId = speciesId)
            } else {
                // Manejar el caso de ID no válido
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("ID de especie no válido.")
                }
            }
        }

        // >>> NUEVO COMPOSABLE PARA AddEditPlantScreen <<<
        composable(
            route = "${Screen.AddEditPlantScreen.route}?plantId={plantId}", // Ruta base con argumento opcional
            arguments = listOf(navArgument("plantId") {
                type =
                    NavType.StringType // Usar StringType para permitir "null" como valor por defecto literal
                nullable = true
                defaultValue = null // Si no se pasa plantId, será null (para "Añadir")
            })
        ) { backStackEntry ->
            val plantIdString = backStackEntry.arguments?.getString("plantId")
            AddEditPlantScreen(
                navController = navController,
                plantId = plantIdString?.toIntOrNull(), // Convertir a Int?, será null si no se pudo convertir o era "null"
                mainScaffoldPadding = paddingValues
            )
        }
        // >>> NUEVO COMPOSABLE PARA AddEditSpeciesScreen <<<
        composable(
            route = "${Screen.AddEditSpeciesScreen.route}?speciesId={speciesId}", // Argumento opcional
            arguments = listOf(navArgument("speciesId") {
                type = NavType.StringType // Para permitir "null" como defaultValue
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val speciesIdString = backStackEntry.arguments?.getString("speciesId")
            AddEditSpeciesScreen(
                navController = navController,
                speciesId = speciesIdString?.toIntOrNull(),
                mainScaffoldPadding = paddingValues
            )
        }

        // >>> NUEVO COMPOSABLE PARA CareLogListScreen <<<
        composable(
            route = "${Screen.CareLogListScreen.route}/{plantId}",
            arguments = listOf(navArgument("plantId") { type = NavType.IntType })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getInt("plantId")
            if (plantId != null) {
                // Reemplazamos el Box con la llamada real
                CareLogListScreen(
                    navController = navController,
                    plantId = plantId,
                    mainScaffoldPadding = paddingValues
                )
            } else {
                Text("ID de planta no válido.")
            }
        }
        composable(
            route = "${Screen.AddEditCareLogScreen.route}/{plantId}?careLogId={careLogId}",
            arguments = listOf(
                navArgument("plantId") { type = NavType.IntType },
                navArgument("careLogId") {
                    type = NavType.IntType
                    defaultValue = -1 // Un valor por defecto que indique "nuevo registro"
                }
            )
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getInt("plantId")
            val careLogId = backStackEntry.arguments?.getInt("careLogId")

            if (plantId != null) {

                AddEditCareLogScreen(
                    navController = navController,
                    plantId = plantId,
                    careLogId = careLogId ,
                    mainScaffoldPadding = paddingValues
                )
            } else {
                Text("ID de planta no válido.")
            }
        }

    }
}


// --- Preview (Opcional, para ver el Scaffold con la Bottom Bar) ---
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    Jardineria2025Theme {
        val navController = rememberNavController()
        MainAppScaffold(navController = navController)
    }
}