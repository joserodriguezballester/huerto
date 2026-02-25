package com.example.jardineria2025.ui.screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.jardineria2025.data.model.CareLog
import com.example.jardineria2025.ui.components.AppScreenScaffold
import com.example.jardineria2025.ui.navigation.Screen
import com.example.jardineria2025.ui.viewmodel.CareLogViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun CareLogListScreen(
    navController: NavController,
    plantId: Int,
    mainScaffoldPadding: PaddingValues,
    viewModel: CareLogViewModel = hiltViewModel()
) {
    LaunchedEffect(plantId) {
        viewModel.loadCareLogsForPlant(plantId)
    }

    val uiState by viewModel.uiState.collectAsState()
    val plantName = uiState.plant?.customName ?: uiState.plant?.species?.commonName ?: "Cuidados"

    AppScreenScaffold(
        title = "Cuidados de $plantName",
        mainScaffoldPadding = mainScaffoldPadding,
        showNavigationIcon = true,
        onNavigationIconClick = { navController.popBackStack() },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                // Navegar a la pantalla AddEditCareLogScreen pasando el plantId
                navController.navigate("${Screen.AddEditCareLogScreen.route}/$plantId")
            }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir registro de cuidado")
            }
        }
    ) { contentPadding ->
        when {
            uiState.isLoading -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            uiState.error != null -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text("Error: ${uiState.error}") }

            uiState.careLogs.isEmpty() -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Aún no hay registros de cuidado para esta planta.")
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = contentPadding
                ) {
                    item { Spacer(modifier = Modifier.height(8.dp)) } // Espacio superior

                    items(uiState.careLogs, key = { it.id }) { log ->
                        CareLogItem(
                            log = log,
                            plantId = plantId,
                            navController = navController,
                            onDeleteClick = { viewModel.deleteCareLog(log) },
//                            onEditClick = {
//                                // Ahora pasamos tanto el plantId como el log.id
//                                navController.navigate("${Screen.AddEditCareLogScreen.route}/$plantId?careLogId=${log.id}")
//                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) } // Espacio para el FAB
                }
            }
        }
    }
}


@Composable
fun CareLogItem(
    log: CareLog,
    plantId: Int,
    navController: NavController,
    onDeleteClick: () -> Unit,
  //  onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        // 1. Usamos un Row como contenedor principal
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp), // Padding general dentro de la tarjeta
            verticalAlignment = Alignment.CenterVertically // Alinea verticalmente los items del Row
        ) {
            // Fecha
            val formattedDate = remember(log.date) {
                try {
                    val inputFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                    val date = inputFormat.parse(log.date)
                    val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    outputFormat.format(date!!)
                } catch (e: Exception) {
                    log.date
                }
            }
            Text(
                formattedDate,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // <<< 1. AÑADIMOS UN SPACER PARA SEPARAR LA FECHA DE LA INFO
            Spacer(modifier = Modifier.padding(horizontal = 8.dp))

            // 2. Columna izquierda para toda la información de texto
            Column(
                modifier = Modifier
                    .weight(1f) // Ocupa todo el espacio disponible, empujando la imagen a la derecha
                    .padding(end = 16.dp), // Espacio entre el texto y la imagen
                verticalArrangement = Arrangement.spacedBy(4.dp) // Espacio entre los textos
            ) {
                // Tipo de cuidado (Headline)
                Text(
                    log.careType,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )


                // Notas
                Text(
                    log.notes.takeIf { !it.isNullOrBlank() } ?: "Sin notas adicionales.",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3, // Limita las líneas para que no ocupe demasiado espacio
                    overflow = TextOverflow.Ellipsis
                )
                // Notas
                Text(
                    log.id.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3, // Limita las líneas para que no ocupe demasiado espacio
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 3. Contenedor derecho para la imagen y el botón de borrar
            Box(modifier = Modifier.size(80.dp)) { // Un tamaño fijo para la imagen
                if (!log.imageUri.isNullOrBlank()) {
                    Image(
                        painter = rememberAsyncImagePainter(model = log.imageUri.toUri()),
                        contentDescription = "Imagen del cuidado: ${log.careType}",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Placeholder si no hay imagen
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                MaterialTheme.shapes.medium
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Add, // Puedes usar otro icono como Image, Photo, etc.
                            contentDescription = "Sin imagen",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            // <<< 1. AÑADIMOS UN SPACER PARA SEPARAR LA FECHA DE LA INFO
            Spacer(modifier = Modifier.padding(horizontal = 8.dp))
            Column {

                IconButton(
                  //  onClick = onEditClick,
                    onClick = {
                        Log.d("CareLogItem", "Iniciando navegación para editar. Plant ID: $plantId, CareLog ID: ${log.id}")

                        // --- CORRECCIÓN AQUÍ ---
                        navController.navigate("${Screen.AddEditCareLogScreen.route}/$plantId?careLogId=${log.id}")
                    },
                    modifier = Modifier

                        .padding(0.dp) // Quita el padding para que quede pegado a la esquina
                        .size(24.dp) // Tamaño pequeño para el botón
                        .background(
                            color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edita registro",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.padding(vertical = 8.dp))
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        //     .align(Alignment.TopEnd)
                        .padding(0.dp) // Quita el padding para que quede pegado a la esquina
                        .size(24.dp) // Tamaño pequeño para el botón
                        .background(
                            color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Borrar registro",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
    }
