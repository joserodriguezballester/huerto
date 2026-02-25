package com.example.jardineria2025.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.icu.util.Calendar
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.jardineria2025.ui.viewmodel.PlantViewModel
import com.example.jardineria2025.utils.createImageUri
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.material.icons.filled.PhotoLibrary // Específicamente para PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.geometry.isEmpty
import androidx.compose.ui.semantics.error
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jardineria2025.ui.viewmodel.AddEditPlantViewModel

//import androidx.preference.forEach

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPlantScreen(
    navController: NavController,
    plantId: Int?,
    mainScaffoldPadding: PaddingValues,
   viewModel: AddEditPlantViewModel = hiltViewModel() // Puedes obtenerlo aquí o pasarlo
) {
    val context = LocalContext.current
    val isEditing = plantId != null
    val screenTitle = if (isEditing) "Editar Planta" else "Añadir Nueva Planta"

    // Observar estados del ViewModel
    val plantName by viewModel.plantName.collectAsState()
    val plantingDate by viewModel.plantingDate.collectAsState()
    val imageUriString by viewModel.mainImageUri.collectAsState() // URI como String desde el ViewModel
    val selectedSpeciesId by viewModel.selectedSpeciesId.collectAsState()
    val availableSpecies by viewModel.availableSpecies.collectAsState()
    val selectedPotId by  viewModel.selectedPotId.collectAsState()
    val availablePots by  viewModel.availablePots.collectAsState() // Asume que lo añades al ViewModel

    val isLoadingPlant by  viewModel.isLoadingPlant.collectAsState()
    val error by  viewModel.error.collectAsState()

    // Manejar la navegación después de guardar
    val navigateBack by  viewModel.navigateBack.collectAsState()
    if (navigateBack) {
        LaunchedEffect(Unit) {
            navController.popBackStack()
             viewModel.onNavigationDone()
        }
    }

    // Cargar datos si estamos editando, o preparar para nuevo
    LaunchedEffect(plantId) {
        if (isEditing) {
             viewModel.loadPlant(plantId!!)
        } else {
             viewModel.prepareNewPlant()
        }
    }

    // Convertir imageUriString (String?) a Uri? para el Image Composable y pickers
    var currentImageUri: Uri? by remember(imageUriString) {
        mutableStateOf(imageUriString?.toUri())
    }

    // --- Date Picker Dialog ---
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val newDateCalendar = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
             viewModel.onPlantingDateChange(sdf.format(newDateCalendar.time))
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // --- Image Pickers ---
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            currentImageUri = it
             viewModel.onImageUriChange(it.toString())
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && tempCameraUri != null) {
            currentImageUri = tempCameraUri
             viewModel.onImageUriChange(tempCameraUri.toString())
        } else {
            tempCameraUri = null
        }
    }
    val requestCameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            createImageUri(context)?.let { newUri ->
                tempCameraUri = newUri
                cameraLauncher.launch(newUri)
            } ?: Toast.makeText(context, "No se pudo crear URI para imagen", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    // Estados para controlar la expansión de los Dropdowns
    var speciesDropdownExpanded by remember { mutableStateOf(false) }
    var potDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(mainScaffoldPadding) // Importante para edge-to-edge
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Atrás")
                    }
                },
                actions = {
                    IconButton(onClick = {
                         viewModel.savePlant() // Llamar a guardar en el ViewModel
                    },
                        enabled = selectedSpeciesId != null // Habilitar solo si se seleccionó especie (o más validaciones)
                    ) {
                        Icon(Icons.Filled.Done, "Guardar Planta")
                    }
                },
                windowInsets = TopAppBarDefaults.windowInsets // Para edge-to-edge
            )
        }
    ) { paddingValues ->
        if (isLoadingPlant && isEditing) { // Mostrar loading solo al cargar para editar
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()) // Hacer toda la columna desplazable
                    .padding(paddingValues) // Padding del Scaffold (TopAppBar)
                    .padding(16.dp), // Padding para el contenido del formulario
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Mensaje de error global
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 8.dp))
                }

                // Previsualización de la imagen
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    if (currentImageUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(model = currentImageUri),
                            contentDescription = "Imagen de la planta",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text("Seleccionar imagen", modifier = Modifier.padding(8.dp))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { imagePickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Icon(Icons.Filled.PhotoLibrary, "Galería")
                        Spacer(Modifier.width(4.dp))
                        Text("Galería")
                    }
                    Button(onClick = {
                        when (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)) {
                            PackageManager.PERMISSION_GRANTED -> {
                                createImageUri(context)?.let { newUri ->
                                    tempCameraUri = newUri
                                    cameraLauncher.launch(newUri)
                                } ?: Toast.makeText(context, "No se pudo crear URI", Toast.LENGTH_SHORT).show()
                            }
                            else -> requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }) {
                        Icon(Icons.Filled.CameraAlt, "Cámara")
                        Spacer(Modifier.width(4.dp))
                        Text("Cámara")
                    }
                }

                OutlinedTextField(
                    value = plantName,
                    onValueChange = {  viewModel.onPlantNameChange(it) },
                    label = { Text("Nombre personalizado (Opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // --- Selector de Especie ---
                ExposedDropdownMenuBox(
                    expanded = speciesDropdownExpanded,
                    onExpandedChange = { speciesDropdownExpanded = !speciesDropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField( // Usar OutlinedTextField para consistencia
                        value = availableSpecies.find { it.id == selectedSpeciesId }?.let { "${it.commonName ?: ""} (${it.scientificName})" } ?: "Seleccionar especie*",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Especie*") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = speciesDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        isError = selectedSpeciesId == null && error != null // Ejemplo de error si no se selecciona
                    )
                    ExposedDropdownMenu(
                        expanded = speciesDropdownExpanded,
                        onDismissRequest = { speciesDropdownExpanded = false }
                    ) {
                        if (availableSpecies.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Cargando especies...") },
                                onClick = { },
                                enabled = false
                            )
                        }
                        availableSpecies.forEach { species ->
                            DropdownMenuItem(
                                text = { Text("${species.commonName ?: species.scientificName.take(30)} (${species.scientificName.take(30)})") },
                                onClick = {
                                     viewModel.onSpeciesSelected(species.id)
                                    speciesDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = plantingDate,
                    onValueChange = { /* El ViewModel se encarga */ },
                    label = { Text("Fecha de plantación (dd-MM-yyyy)") },
                    readOnly = true,
                    trailingIcon = {
                        Icon(
                            Icons.Filled.DateRange, "Seleccionar fecha",
                            modifier = Modifier.clickable { datePickerDialog.show() }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() }
                )

                // --- Selector de Maceta (Opcional) ---
                Text("Asignar a maceta (Opcional):", style = MaterialTheme.typography.titleSmall, modifier = Modifier.fillMaxWidth())
                ExposedDropdownMenuBox(
                    expanded = potDropdownExpanded,
                    onExpandedChange = { potDropdownExpanded = !potDropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = availablePots.find { it.id == selectedPotId }?.name ?: "Ninguna / Sin asignar",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Maceta") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = potDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = potDropdownExpanded,
                        onDismissRequest = { potDropdownExpanded = false }
                    ) {
                        // Opción para "Ninguna"
                        DropdownMenuItem(
                            text = { Text("Ninguna / Sin asignar") },
                            onClick = {
                                 viewModel.onPotSelected(null) // Pasar null para deseleccionar
                                potDropdownExpanded = false
                            }
                        )
                        if (availablePots.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No hay macetas disponibles") },
                                onClick = { },
                                enabled = false
                            )
                        }
                        availablePots.forEach { pot ->
                            DropdownMenuItem(
                                text = { Text(pot.name) },
                                onClick = {
                                     viewModel.onPotSelected(pot.id)
                                    potDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
                // El botón de guardar ahora está en la TopAppBar como un action.
                // Si prefieres un botón grande al final, puedes añadirlo aquí también.
            }
        }
    }
}