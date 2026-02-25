package com.example.jardineria2025.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Forest // Icono para especies
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.jardineria2025.R // Para placeholders si es necesario
import com.example.jardineria2025.data.model.Species
import com.example.jardineria2025.ui.components.AppScreenScaffold
import com.example.jardineria2025.ui.components.EmptyState
import com.example.jardineria2025.ui.components.ErrorState
import com.example.jardineria2025.ui.components.LoadingState
import com.example.jardineria2025.ui.navigation.Screen // Asumiendo que tienes Screen.SpeciesDetailScreen
import com.example.jardineria2025.ui.viewmodel.SpeciesViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeciesListScreen(
    navController: NavController,
    mainScaffoldPadding: PaddingValues,
    speciesViewModel: SpeciesViewModel = hiltViewModel()
) {
    val uiState by speciesViewModel.uiState.collectAsState()
    AppScreenScaffold(
        title = "Catálogo de Especies",
        mainScaffoldPadding = mainScaffoldPadding,
        showNavigationIcon = false,
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate(Screen.AddEditSpeciesScreen.route) // Navega a la pantalla de añadir
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir Especie")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> LoadingState()
                uiState.error != null -> ErrorState(errorMessage = uiState.error!!)
                uiState.speciesList.isEmpty() -> EmptyState(message = "No hay especies catalogadas todavía.")
                else -> {
                    SpeciesListContent(
                        speciesList = uiState.speciesList,
                        onSpeciesClick = { species ->
                            navController.navigate("${Screen.SpeciesDetailScreen.route}/${species.id}")
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun SpeciesListContent(
    speciesList: List<Species>,
    onSpeciesClick: (Species) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.padding(horizontal = 8.dp)) {
        items(speciesList, key = { it.id }) { species ->
            SpeciesItem(
                species = species,
                onItemClick = { onSpeciesClick(species) }
            )
        }
    }
}

@Composable
fun SpeciesItem(
    species: Species,
    onItemClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onItemClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val imageUri = species.genericImageUri
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(MaterialTheme.shapes.small) // O CircleShape
                    .background(MaterialTheme.colorScheme.surfaceContainer)
            ) {
                if (imageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(model = imageUri.toUri()),
                        contentDescription = species.commonName
                            ?: species.scientificName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Filled.Forest, // Icono placeholder
                        contentDescription = "Sin imagen",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = species.commonName ?: species.scientificName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (species.commonName != null) { // Mostrar nombre científico si hay común
                    Text(
                        text = species.scientificName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            // Podrías añadir un Icono de Chevron o similar para indicar que es clickable
            // Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

