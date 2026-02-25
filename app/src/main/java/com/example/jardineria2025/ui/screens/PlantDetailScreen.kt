package com.example.jardineria2025.ui.screens

import androidx.compose.ui.semantics.error
import androidx.compose.ui.text.style.TextOverflow

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.jardineria2025.R // Para el placeholder
import com.example.jardineria2025.data.model.Plant
import com.example.jardineria2025.ui.navigation.Screen
import com.example.jardineria2025.ui.viewmodel.PlantDetailViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailScreen(
    navController: NavController,
    plantId: Int,
    viewModel: PlantDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(plantId) {
        viewModel.loadPlantDetails(plantId)
    }
    val uiState by viewModel.uiState.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.plant?.customName ?: uiState.plant?.species?.commonName ?: "Detalle de Planta") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        },
        // --- 1. USA EL SLOT bottomBar ---
        bottomBar = {
            // Solo muestra la barra si la planta se ha cargado
            if (uiState.plant != null) {
                BottomAppBar(
                    // Puedes añadir un color de fondo si lo deseas
                    // containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    Button(
                        onClick = {
                            // Navegar a la pantalla de cuidados pasando el ID de la planta actual
                            navController.navigate("${Screen.CareLogListScreen.route}/$plantId")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp) // Padding para que no ocupe todo el borde
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = "Historial de Cuidados")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ver Historial de Cuidados")
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator()
                uiState.error != null -> Text("Error: ${uiState.error}", color = MaterialTheme.colorScheme.error)
                uiState.plant != null -> PlantDetailContent(plant = uiState.plant!!, navController = navController, plantId = plantId)
                else -> Text("Planta no encontrada.")
            }
        }
    }
}

@Composable
fun PlantDetailContent(plant: Plant, navController: NavController, plantId: Int) {

        Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = plant.customName ?: plant.species.commonName ?: "Planta sin nombre",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // Imagen de la Planta
        val imageUriToDisplay = plant.mainImageUri ?: plant.species.genericImageUri
        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            if (imageUriToDisplay != null) {
                Image(
                    painter = rememberAsyncImagePainter(model = imageUriToDisplay.toUri()),
                    contentDescription = "Imagen de ${plant.customName ?: plant.species.commonName}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    Icons.Filled.Eco, // O tu placeholder
                    contentDescription = "Sin imagen de planta",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        DetailInfoRow(label = "Nombre Científico:", value = plant.species.scientificName)
        plant.species.commonName?.let { if(it.isNotBlank()) DetailInfoRow(label = "Nombre Común:", value = it) }
        plant.plantingDate.let { if(it.isNotBlank()) DetailInfoRow(label = "Fecha de Plantación:", value = it) }
        plant.species.description?.let { if(it.isNotBlank()) DetailInfoRow(label = "Descripción:", value = it, isMultiline = true) }
        // ... Puedes añadir más detalles de la planta o de la especie aquí ...


        // Si la planta está en una maceta, podrías mostrar información de la maceta.
        // Esto requeriría que tu modelo Plant en el detalle también pueda tener el objeto Pot.
        // plant.pot?.let { pot ->
        //     Text("En maceta: ${pot.name}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top=12.dp))
        // }
    }
}

@Composable
fun DetailInfoRow(label: String, value: String, isMultiline: Boolean = false) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = if (isMultiline) 10 else 2, // Permite más líneas para descripción
            overflow = TextOverflow.Ellipsis
        )
        Divider(modifier = Modifier.padding(vertical = 8.dp))
    }
}

