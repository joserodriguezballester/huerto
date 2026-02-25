package com.example.jardineria2025.ui.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.jardineria2025.data.model.Species
import com.example.jardineria2025.ui.viewmodel.SpeciesDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeciesDetailScreen(
    navController: NavController,
    speciesId: Int,
    viewModel: SpeciesDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(speciesId) {
        viewModel.loadSpeciesDetails(speciesId)
    }

    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        uiState.species?.commonName ?: uiState.species?.scientificName
                        ?: "Detalle de Especie"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center // Centra el contenido si es un estado de carga/error
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator()
                uiState.error != null -> Text(
                    "Error: ${uiState.error}",
                    color = MaterialTheme.colorScheme.error
                )

                uiState.species != null -> SpeciesDetailContent(species = uiState.species!!)
                else -> Text("Especie no encontrada.")
            }
        }
    }
}
@Composable
fun SpeciesDetailContent(species: Species) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp) // Aumentamos el espacio
    ) {
        // --- SECCIÓN DE IDENTIFICACIÓN ---
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = species.commonName ?: species.scientificName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            // Muestra el nombre científico si es diferente al nombre común
            if (species.commonName != null && species.commonName != species.scientificName) {
                Text(
                    text = species.scientificName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Light
                )
            }
        }

        // --- IMAGEN DE LA ESPECIE ---
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            if (!species.genericImageUri.isNullOrBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(model = species.genericImageUri.toUri()),
                    contentDescription = "Imagen de ${species.commonName ?: species.scientificName}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.FilterVintage, // Icono más representativo
                    contentDescription = "Sin imagen de especie",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(40.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // --- TARJETAS DE INFORMACIÓN DETALLADA ---
        // Usamos un helper para no repetir código y mostrar solo los campos con datos.

        // Descripción
        DisplayInfoCard(icon = Icons.Filled.Spa, title = "Descripción", content = species.description)

        // Instrucciones de Cuidado
        DisplayInfoCard(icon = Icons.Filled.Eco, title = "Cuidados Generales", content = species.careInstructions)

        // Necesidades de Luz
        DisplayInfoCard(icon = Icons.Filled.WbSunny, title = "Necesidades de Luz", content = species.sunlightNeeds)

        // Necesidades de Riego
        DisplayInfoCard(icon = Icons.Filled.Thermostat, title = "Necesidades de Riego", content = species.wateringNeeds)

        // Temporada de Floración
        DisplayInfoCard(icon = Icons.Filled.Forest, title = "Temporada de Floración", content = species.floweringSeason)

        // Tipo de Suelo
        DisplayInfoCard(icon = Icons.Filled.Terrain, title = "Tipo de Suelo", content = species.soilType)

        // Área Nativa
        DisplayInfoCard(icon = Icons.Filled.Public, title = "Área Nativa", content = species.nativeArea)
    }
}
/**
 * Composable helper para mostrar una tarjeta de información si el contenido no es nulo o vacío.
 */
@Composable
private fun DisplayInfoCard(icon: ImageVector, title: String, content: String?) {
    // Solo se muestra la tarjeta si el contenido existe y no está en blanco.
    if (!content.isNullOrBlank()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = content,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
@Composable
fun SpeciesDetailContentAntiguo(species: Species) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = species.commonName ?: species.scientificName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        if (species.commonName != null && species.commonName != species.scientificName) {
            Text( // Nombre científico como subtítulo si es diferente al común
                text = species.scientificName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Imagen Genérica de la Especie
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f) // Un poco más grande
                .aspectRatio(1f) // Cuadrada
                .clip(MaterialTheme.shapes.large) // Bordes más redondeados
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            if (species.genericImageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(model = species.genericImageUri.toUri()),
                    contentDescription = "Imagen de ${species.commonName ?: species.scientificName}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    Icons.Filled.Forest, // Icono placeholder
                    contentDescription = "Sin imagen de especie",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(40.dp), // Icono más grande
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Información detallada
        species.description?.let {
            if (it.isNotBlank()) SpeciesInfoCard(
                title = "Descripción",
                content = it
            )
        }
        species.wateringNeeds?.let {
            if (it.isNotBlank()) SpeciesInfoCard(
                title = "Necesidades de Riego",
                content = it
            )
        }
        species.careInstructions?.let {
            if (it.isNotBlank()) SpeciesInfoCard(
                title = "Instrucciones de Cuidado",
                content = it
            )
        }

        // Podrías añadir un botón para "Ver plantas de esta especie" o "Añadir planta de esta especie"
    }
}

@Composable
fun SpeciesInfoCard(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(content, style = MaterialTheme.typography.bodyLarge)
        }
    }
}


