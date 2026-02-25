package com.example.jardineria2025.ui.screens

import android.R.attr.lineHeight
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.jardineria2025.data.model.Plant
import com.example.jardineria2025.data.model.Pot
import com.example.jardineria2025.ui.components.AppScreenScaffold
import com.example.jardineria2025.ui.components.EmptyState
import com.example.jardineria2025.ui.components.ErrorState
import com.example.jardineria2025.ui.components.LoadingState
import com.example.jardineria2025.ui.navigation.Screen
import com.example.jardineria2025.ui.viewmodel.PotViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PotListScreen(
    navController: NavController,
    mainScaffoldPadding: PaddingValues,
    potViewModel: PotViewModel = hiltViewModel()
) {
    val uiState by potViewModel.uiState.collectAsState()
    AppScreenScaffold(
        title = "Mis Macetas",
        mainScaffoldPadding = mainScaffoldPadding,
        showNavigationIcon = false,
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate(Screen.AddEditPotScreen.route) // Navegar sin ID para añadir
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir Maceta")
            }
        }
//    Scaffold(
//        modifier = Modifier
//            .fillMaxSize()
//            .consumeWindowInsets(mainScaffoldPadding) // Consume los insets que ya maneja MainScaffold
//            .windowInsetsPadding(
//                WindowInsets.safeDrawing.only(
//                    WindowInsetsSides.Bottom
//                )
//            ),
//
//        topBar = {
//            TopAppBar(
//                title = { Text("Mis Macetas") },
//                windowInsets = androidx.compose.material3.TopAppBarDefaults.windowInsets
//            )
//        },
//        floatingActionButton = {
//            FloatingActionButton(onClick = {
//                navController.navigate(Screen.AddEditPotScreen.route) // Navegar sin ID para añadir
//            }) {
//                Icon(Icons.Filled.Add, contentDescription = "Añadir Maceta")
//            }
//        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Log.d(
                "PotListScreen",
                "Number of pots to display: ${uiState.pots.size}, isLoading: ${uiState.isLoading}, error: ${uiState.error}"
            )
            when {
                uiState.isLoading -> LoadingState()
                uiState.error != null -> ErrorState(errorMessage = uiState.error!!)
                uiState.pots.isEmpty() -> EmptyState(message = "No tienes macetas todavía. ¡Añade una!")
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.pots, key = { pot -> pot.id }) { pot ->
                            PotItem(
                                pot = pot,
                                onPotClick = {
                                    // Navegar a la pantalla de detalle de la maceta (Fase 2)
                                    navController.navigate("${Screen.PotDetailScreen.route}/${pot.id}")
                                },
                                onEditClick = {
                                    Log.i("PotListScreen", "Edit button clicked for pot ID: ${pot.id}")
                                    navController.navigate("${Screen.AddEditPotScreen.route}?potId=${pot.id}")
                                },
                                onDeleteClick = {
                                    // Aquí podrías mostrar un diálogo de confirmación antes de borrar
                                    //     potViewModel.deletePot(pot)
                                }
                            )
                        }
                    }
                }
            }

        }
    }
}

@Composable
fun PotItem(
    pot: Pot,
    onPotClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable { onPotClick() },
        elevation = CardDefaults.cardElevation()
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            // --- Imagen de la maceta ---
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Color.Gray)
                    .clip(MaterialTheme.shapes.small)
            ) {
                if (pot.imageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(model = pot.imageUri.toUri()),
                        contentDescription = "Imagen de ${pot.name}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Filled.PhotoLibrary,
                        contentDescription = "Sin imagen",
                        modifier = Modifier.fillMaxSize(),
                        tint = Color.Gray, /*...*/
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // --- Información textual de la maceta ---
            Column(modifier = Modifier.weight(1f)) {
                Text(pot.name, style = MaterialTheme.typography.titleMedium)
                pot.location?.let {
                    Text("Ubicación: $it", style = MaterialTheme.typography.bodySmall)
                }
                pot.startDate?.let {
                    Text("Desde: $it", style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(Modifier.width(8.dp))

            // --- Imágenes de las plantas asociadas (HORIZONTAL CON SCROLL) ---
            if (pot.plants.isNotEmpty()) {
                val plantsToShowInitially = 2 // Número de plantas a mostrar completamente visibles
                val hasMorePlants = pot.plants.size > plantsToShowInitially

                Row(
                    modifier = Modifier
                        .widthIn(max = (60.dp * plantsToShowInitially) + (4.dp * (plantsToShowInitially - 1)) + (if (hasMorePlants) 30.dp else 0.dp)) // Ancho máximo aproximado
                        .horizontalScroll(rememberScrollState()), // Permite scroll horizontal si el contenido excede
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Mostrar todas las plantas, el scroll se encargará si son muchas
                    pot.plants.forEach { plant ->
                        PlantIconWithName(plant) // Extraer a un Composable separado
                    }
                }
            }
            Spacer(Modifier.width(8.dp)) // <<< Espacio antes de los botones

            // <<< 1. COLUMNA PARA LOS BOTONES DE ACCIÓN ---
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // <<< 2. BOTÓN DE EDITAR ---
                IconButton(
                    onClick = {
                        // Detiene la propagación del click a la tarjeta principal
                        // para que no navegue a dos sitios a la vez.
                        onEditClick()
                    },
                    modifier = Modifier.size(24.dp) // Botones más compactos
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar Maceta",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                // <<< 3. BOTÓN DE BORRAR ---
                IconButton(
                    onClick = {
                        onDeleteClick()
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Borrar Maceta",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
       }
    }
}


@Composable
fun PlantIconWithName(plant: Plant, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.width(60.dp) // Ancho fijo para cada item de planta
    ) {
        val imageUri =
            plant.mainImageUri // o plant.mainImageUri si tienes imágenes individuales
        if (imageUri != null) {
            Image(
                painter = rememberAsyncImagePainter(model = imageUri.toUri()),
                contentDescription = "Imagen de ${plant.species.commonName}",
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                Icons.Filled.LocalFlorist,
                contentDescription = "Sin imagen de planta",
                modifier = Modifier
                    .size(48.dp)
                    .padding(8.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = plant.customName ?: plant.species.commonName ?: "Planta",
            style = MaterialTheme.typography.labelSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center, // Centrar el texto
            modifier = Modifier.fillMaxWidth(),
            lineHeight = MaterialTheme.typography.labelSmall.fontSize * 1.2 // Opcional: Ajusta el interlineado
        )
    }
}
