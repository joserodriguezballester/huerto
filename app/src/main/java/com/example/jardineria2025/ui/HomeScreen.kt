package com.example.jardineria2025.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.jardineria2025.ui.navigation.Screen

import com.example.jardineria2025.ui.screens.PlantList

import com.example.jardineria2025.ui.viewmodel.PlantViewModel

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    plantViewModel: PlantViewModel = hiltViewModel() // Obtiene la instancia del ViewModel
) {
    val uiState by plantViewModel.uiState.collectAsState()

    var showAddPlantDialog by rememberSaveable { mutableStateOf(false) } // Estado para mostrar/ocultar el diálogo

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddPlantDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir planta")
            }
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Aplicar padding del Scaffold
        ) {
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error: ${uiState.error}")
                }
            } else if (uiState.plants.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay plantas todavía. ¡Añade algunas!")
                }
            } else {
//                PlantList(
//                    plants = uiState.plants,
//                    onDeletePlant = { plant -> plantViewModel.deletePlant(plant) },
//                    onPlantClick = { plant ->
//                        navController.navigate("${Screen.PlantDetailScreen.route}/${plant.id}")
//                    },
//                    modifier = Modifier.fillMaxSize() // Asegúrate de que PlantList ocupe el espacio
//                )
            }
        }
    }

    if (showAddPlantDialog) {
//        AddPlantDialog(
//            onDismissRequest = { showAddPlantDialog = false },
//            onConfirmPlant = { name, date ->
//                // Usaremos un recurso de imagen predeterminado por ahora
//                // Podrías expandir esto para permitir al usuario seleccionar una imagen
//                plantViewModel.addPlant(
//                    name,
//                    date,
//                    R.drawable.ic_launcher_background
//                ) // O un placeholder mejor
//                showAddPlantDialog = false
//            }
//        )
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlantDialog1(
    onDismissRequest: () -> Unit,
    onConfirmPlant: (name: String, plantingDate: String) -> Unit
) {
    var plantName by rememberSaveable { mutableStateOf("") }
    var plantingDate by rememberSaveable { mutableStateOf("") } // Podrías usar un DatePicker aquí

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Añadir Nueva Planta", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = plantName,
                    onValueChange = { plantName = it },
                    label = { Text("Nombre de la planta") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = plantingDate,
                    onValueChange = { plantingDate = it },
                    label = { Text("Fecha de plantación (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                    // Idealmente, aquí usarías un DatePickerDialog
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (plantName.isNotBlank() && plantingDate.isNotBlank()) {
                                onConfirmPlant(plantName, plantingDate)
                            }
                            // Podrías añadir validación o feedback al usuario aquí
                        },
                        enabled = plantName.isNotBlank() && plantingDate.isNotBlank()
                    ) {
                        Text("Añadir")
                    }
                }
            }
        }
    }
}