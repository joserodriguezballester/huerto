package com.example.jardineria2025.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.example.jardineria2025.data.model.Plant
import com.example.jardineria2025.data.model.Pot
import com.example.jardineria2025.ui.components.AppScreenScaffold
import com.example.jardineria2025.ui.components.ErrorState
import com.example.jardineria2025.ui.components.LoadingState
import com.example.jardineria2025.ui.viewmodel.PotDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PotDetailScreen(
    navController: NavController,
    potId: Int,
  //  mainScaffoldPadding: PaddingValues,
    viewModel: PotDetailViewModel = hiltViewModel()
) {
    // Solicitar al ViewModel que cargue los detalles de la maceta
    LaunchedEffect(potId) {
        viewModel.loadPotDetails(potId)
    }
    val potDetailState by viewModel.potDetailState.collectAsState()
    val title = potDetailState.pot?.name
        ?: if (potDetailState.isLoading) "Cargando..." else "Detalle de Maceta"

//    AppScreenScaffold(
//        title = title,
//        mainScaffoldPadding = mainScaffoldPadding,
//        showNavigationIcon = true,
//        onNavigationIconClick = { navController.popBackStack() }
//
//    )
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) {  paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
              //  .padding(8.dp), // Padding general para el contenido
            contentAlignment = Alignment.Center // Centra el contenido si es más pequeño que la pantalla
        ) {
            when {
                potDetailState.isLoading -> LoadingState()
                potDetailState.error != null -> ErrorState(errorMessage = potDetailState.error!!)
                potDetailState.pot != null -> {
                    PotDetailContent(
                        pot = potDetailState.pot!!,
                        navController = navController)
                }
                else -> {
                    Text("No se encontró la maceta.")
                }
            }
        }
    }
}

// Composable específico para el contenido del detalle (puedes empezar copiando PotItem y adaptándolo)
@Composable
fun PotDetailContent(
    pot: Pot,
    navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize() // Ocupa todo el espacio disponible
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        //   verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Aquí puedes reusar partes de PotItem o construir una vista más detallada
        Text(pot.name, style = MaterialTheme.typography.headlineMedium)
        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f) // Por ejemplo, 80% del ancho
                .aspectRatio(1f) // Cuadrada
                .background(MaterialTheme.colorScheme.surface)
                .clip(MaterialTheme.shapes.medium)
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
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        pot.location?.let {
            if (it.isNotBlank()) {
                DetailRow(label = "Ubicación:", value = it)
            }
        }
        pot.startDate?.let {
            if (it.isNotBlank()) {
                DetailRow(label = "Desde:", value = it)
            }
        }

        Spacer(Modifier.height(16.dp))

        // --- Lista de Plantas (AHORA DENTRO DEL SCROLL GENEral
        if (pot.plants.isNotEmpty()) {
            Text(
                "Plantas en esta maceta (${pot.plants.size}):",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
            pot.plants.forEach { plant ->
                PlantDetailItem(
                    plant = plant,
                    onPlantClick = { selectedPlant ->
                        // Navegar a la pantalla de detalles de la planta
                        navController.navigate("plant_detail_screen/${selectedPlant.id}")
                    },
                    modifier = Modifier.padding(bottom = 8.dp) // Espacio entre cada PlantDetailItem
                )
            }
        } else {
            Text(
                "No hay plantas asignadas a esta maceta.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        Spacer(Modifier.height(16.dp)) // Espacio al final antes de posibles botones

        // Aquí podrías añadir botones de acción como "Editar Maceta", "Borrar Maceta", etc.
        // Spacer(Modifier.weight(1f)) // Para empujar los botones al final si los añades
        // Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        //     Button(onClick = { /* TODO: Navegar a editar */ }) { Text("Editar") }
        //     Button(onClick = { /* TODO: Lógica de borrado */ }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("Borrar") }
        // }
        // ... Puedes añadir más detalles, botones de acción (Editar, Borrar), etc.
    }
}

@Composable
fun PlantDetailItem(
    plant: Plant,
    modifier: Modifier = Modifier,
    onPlantClick: (Plant) -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = { onPlantClick(plant) }),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // --- Imagen de la Planta ---
            Box(
                modifier = Modifier
                    .size(105.dp) // Un poco más grande para el detalle
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                // Prioriza mainImageUri de la planta, luego genericImageUri de la especie
                val imageUriToDisplay = plant.mainImageUri ?: plant.species.genericImageUri

                if (imageUriToDisplay != null) {
                    Image(
                        painter = rememberAsyncImagePainter(model = imageUriToDisplay.toUri()),
                        contentDescription = "Imagen de ${plant.customName ?: plant.species.commonName}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Filled.Eco, // O el icono que prefieras
                        contentDescription = "Sin imagen de planta",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.width(16.dp))



            Spacer(Modifier.height(16.dp))
            // --- Información Textual de la Planta ---
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plant.customName ?: plant.species.commonName ?: "Planta sin nombre",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Especie: ${plant.species.scientificName} (${plant.species.commonName ?: "N/A"})",
                    style = MaterialTheme.typography.bodyMedium
                )
                // Mostrar fecha de plantación si existe
                plant.plantingDate.let { date ->
                    if (date.isNotBlank()) {
                        Text(
                            text = "Plantada el: $date",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

// Composable auxiliar para filas de detalles de la maceta (opcional, para consistencia)
@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.width(2.dp))
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}