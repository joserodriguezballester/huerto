package com.example.jardineria2025.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter

import com.example.jardineria2025.data.model.Plant
import com.example.jardineria2025.R
import androidx.core.net.toUri

@Composable
fun PlantList(
    plants: List<Plant>,
    onDeletePlant: (Plant) -> Unit,
    onPlantClick: (Plant)->Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(
            plants,
            key = { plant -> plant.id }) { plant -> // Usar 'key' es bueno para el rendimiento
            PlantItem(
                plant = plant,
                onDeleteClicked = { onDeletePlant(plant) },
                onPlantClick = { onPlantClick(plant) }
            )
        }
    }
}

@Composable
fun PlantItem(
    plant: Plant,
    onDeleteClicked: () -> Unit,
    onPlantClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onPlantClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                val painter = if (plant.mainImageUri != null) {
                    rememberAsyncImagePainter(model = plant.mainImageUri.toUri())
                } else {
                    // Un painter placeholder si no hay imagen
                    rememberAsyncImagePainter(model = R.drawable.ic_launcher_background)
                }
                Image(
                    painter = painter,
                    contentDescription = plant.species.toString(),
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape), // Ejemplo
                    contentScale = ContentScale.Crop
                )

                Column {
                    plant.customName?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "Plantada: ${plant.plantingDate}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            IconButton(onClick = onDeleteClicked) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar planta")
            }
        }
    }
}
