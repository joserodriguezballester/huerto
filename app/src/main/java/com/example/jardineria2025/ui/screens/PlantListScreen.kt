package com.example.jardineria2025.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.jardineria2025.ui.components.AppScreenScaffold
import com.example.jardineria2025.ui.components.EmptyState
import com.example.jardineria2025.ui.components.ErrorState
import com.example.jardineria2025.ui.components.LoadingState
import com.example.jardineria2025.ui.viewmodel.PlantViewModel
import com.example.jardineria2025.ui.navigation.Screen // Importa tu clase Screen

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantListScreen(
    navController: NavController,
    mainScaffoldPadding: PaddingValues,
    plantViewModel: PlantViewModel = hiltViewModel() // Puedes obtenerlo aquí o pasarlo como parámetro
) {
    val uiState by plantViewModel.uiState.collectAsState()
    AppScreenScaffold(
        title = "Mis Plantas",
        mainScaffoldPadding = mainScaffoldPadding,
        showNavigationIcon = false,
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate(Screen.AddEditPlantScreen.route)
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir planta")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Aplicar padding del Scaffold
        ) {
            when {
                uiState.isLoading -> LoadingState()
                uiState.error != null -> ErrorState(errorMessage = uiState.error!!) // Usar !! si estás seguro de que no es null
                uiState.plants.isEmpty() -> EmptyState(message = "No hay plantas todavía. ¡Añade algunas!")
                else -> {
                    PlantList(
                        plants = uiState.plants,
                        onDeletePlant = { plant -> plantViewModel.deletePlant(plant) },
                        onPlantClick = { plant -> // <<< --- NUEVO CALLBACK
                            navController.navigate("${Screen.PlantDetailScreen.route}/${plant.id}")
                        },
                        modifier = Modifier.fillMaxSize() // Asegúrate de que PlantList ocupe el espacio
                    )
                }
            }
        }
    }
}

