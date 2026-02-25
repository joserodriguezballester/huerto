package com.example.jardineria2025.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.jardineria2025.ui.viewmodel.AddEditSpeciesViewModel
import com.example.jardineria2025.utils.createImageUri // Asegúrate de que esta función exista

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSpeciesScreen(
    navController: NavController,
    speciesId: Int?,
    mainScaffoldPadding: PaddingValues,
    viewModel: AddEditSpeciesViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val isEditing = speciesId != null
    val screenTitle = if (isEditing) "Editar Especie" else "Añadir Nueva Especie"

    // Observar estados del ViewModel
    val commonName by viewModel.commonName.collectAsState()
    val scientificName by viewModel.scientificName.collectAsState()
    val description by viewModel.description.collectAsState()
    val genericImageUriString by viewModel.genericImageUri.collectAsState()
    val wateringNeeds by viewModel.wateringNeeds.collectAsState()
    val lightNeeds by viewModel.lightNeeds.collectAsState()
    val careInstructions by viewModel.careInstructions.collectAsState()
    // ... otros estados ...

    val isLoading by viewModel.isLoadingSpecies.collectAsState()
    val error by viewModel.error.collectAsState()

    val navigateBack by viewModel.navigateBack.collectAsState()
    if (navigateBack) {
        LaunchedEffect(Unit) {
            navController.popBackStack()
            viewModel.onNavigationDone()
        }
    }

    LaunchedEffect(speciesId) {
        if (isEditing) {
            viewModel.loadSpecies(speciesId!!)
        } else {
            viewModel.prepareNewSpecies()
        }
    }

    var currentImageUri: Uri? by remember(genericImageUriString) {
        mutableStateOf(genericImageUriString?.toUri())
    }

    // --- Image Pickers ---
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    val imagePickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let {
                currentImageUri = it
                viewModel.onGenericImageUriChange(it.toString())
            }
        }
    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && tempCameraUri != null) {
                currentImageUri = tempCameraUri
                viewModel.onGenericImageUriChange(tempCameraUri.toString())
            } else {
                tempCameraUri = null
            }
        }
    val requestCameraPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                createImageUri(context)?.let { newUri ->
                    tempCameraUri = newUri
                    cameraLauncher.launch(newUri)
                } ?: Toast.makeText(context, "No se pudo crear URI para imagen", Toast.LENGTH_SHORT)
                    .show()
            } else {
                Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
            }
        }


    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(mainScaffoldPadding)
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
                    IconButton(
                        onClick = { viewModel.saveSpecies() },
                        enabled = scientificName.isNotBlank() // Habilitar solo si el nombre científico no está vacío
                    ) {
                        Icon(Icons.Filled.Done, "Guardar Especie")
                    }
                },
                windowInsets = TopAppBarDefaults.windowInsets
            )
        }
    ) { innerPadding ->
        if (isLoading && isEditing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                error?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Previsualización de la imagen genérica
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    if (currentImageUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(model = currentImageUri),
                            contentDescription = "Imagen genérica de la especie",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text("Seleccionar imagen genérica", modifier = Modifier.padding(8.dp))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        imagePickerLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    }) {
                        Icon(Icons.Filled.PhotoLibrary, "Galería")
                        Spacer(Modifier.width(4.dp))
                        Text("Galería")
                    }
                    Button(onClick = {
                        when (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        )) {
                            PackageManager.PERMISSION_GRANTED -> {
                                createImageUri(context)?.let { newUri ->
                                    tempCameraUri = newUri
                                    cameraLauncher.launch(newUri)
                                } ?: Toast.makeText(
                                    context,
                                    "No se pudo crear URI",
                                    Toast.LENGTH_SHORT
                                ).show()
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
                    value = commonName,
                    onValueChange = { viewModel.onCommonNameChange(it) },
                    label = { Text("Nombre Común (Opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = scientificName,
                    onValueChange = { viewModel.onScientificNameChange(it) },
                    label = { Text("Nombre Científico*") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = scientificName.isBlank() && error != null // Ejemplo de error
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { viewModel.onDescriptionChange(it) },
                    label = { Text("Descripción (Opcional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp), // Para múltiples líneas
                    maxLines = 5
                )

                OutlinedTextField(
                    value = wateringNeeds,
                    onValueChange = { viewModel.onWateringNeedsChange(it) },
                    label = { Text("Necesidades de Riego (Opcional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp),
                    maxLines = 3
                )

                OutlinedTextField(
                    value = lightNeeds,
                    onValueChange = { viewModel.onLightNeedsChange(it) },
                    label = { Text("Necesidades de Luz (Opcional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp),
                    maxLines = 3
                )

                OutlinedTextField(
                    value = careInstructions,
                    onValueChange = { viewModel.onCareInstructionsChange(it) },
                    label = { Text("Instrucciones de Cuidado (Opcional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.dp),
                    maxLines = 5
                )
                // ... añadir más OutlinedTextField para otros campos ...
            }
        }
    }
}