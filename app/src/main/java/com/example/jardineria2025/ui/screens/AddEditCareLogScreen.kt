package com.example.jardineria2025.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.jardineria2025.ui.components.AppScreenScaffold
import com.example.jardineria2025.ui.viewmodel.AddEditCareLogViewModel
import com.example.jardineria2025.utils.createImageUri
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCareLogScreen(
    navController: NavController,
    plantId: Int,
    careLogId: Int?,
    mainScaffoldPadding: PaddingValues,
    viewModel: AddEditCareLogViewModel = hiltViewModel()
) {
    Log.d(
        "AddEditCareLogScreen",
        "Componiendo pantalla - Plant ID: $plantId, CareLog ID: $careLogId"
    )
    val title = if (careLogId == -1) "Añadir Cuidado" else "Editar Cuidado"

    LaunchedEffect(careLogId) {
        if (careLogId != -1) {
            // Modo Editar: cargar los datos existentes
            viewModel.loadCareLog(careLogId!!)
        } else {
            // Modo Añadir: preparar un formulario nuevo
            viewModel.prepareNewCareLog(plantId)
        }
    }


    val context = LocalContext.current

    // Observar estados del ViewModel
    val careType by viewModel.careType.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val date by viewModel.date.collectAsState()
    val imageUriString by viewModel.imageUri.collectAsState()
    val error by viewModel.error.collectAsState()

    // Manejar navegación
    val navigateBack by viewModel.navigateBack.collectAsState()
    if (navigateBack) {
        LaunchedEffect(Unit) {
            navController.popBackStack()
            viewModel.onNavigationDone()
        }
    }

    var currentImageUri: Uri? by remember(imageUriString) {
        mutableStateOf(imageUriString?.toUri())
    }

    // --- Date Picker ---
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val newDate = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
            viewModel.onDateChange(sdf.format(newDate.time))
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // --- Image Pickers ---
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    val imagePickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let {
                currentImageUri = it
                viewModel.onImageUriChange(it.toString())
            }
        }
    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && tempCameraUri != null) {
                currentImageUri = tempCameraUri
                viewModel.onImageUriChange(tempCameraUri.toString())
            }
        }
    val requestCameraPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                createImageUri(context)?.let { newUri ->
                    tempCameraUri = newUri
                    cameraLauncher.launch(newUri)
                }
            }
        }

    val careTypes = listOf("Riego", "Poda", "Abonado", "Transplante", "Tratamiento", "Otro")
    var careTypeDropdownExpanded by remember { mutableStateOf(false) }

    AppScreenScaffold(
        title = title,
        mainScaffoldPadding = mainScaffoldPadding,
        showNavigationIcon = true,
        onNavigationIconClick = { navController.popBackStack() },
        topBarActions = {
            IconButton(
                onClick = { viewModel.saveCareLog(plantId, careLogId!!) },
                enabled = careType.isNotBlank()
            ) {
                Icon(Icons.Filled.Done, "Guardar Cuidado")
            }
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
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

            // --- Selector de Tipo de Cuidado ---
            ExposedDropdownMenuBox(
                expanded = careTypeDropdownExpanded,
                onExpandedChange = { careTypeDropdownExpanded = !careTypeDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = careType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de Cuidado*") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = careTypeDropdownExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    isError = careType.isBlank() && error != null
                )
                ExposedDropdownMenu(
                    expanded = careTypeDropdownExpanded,
                    onDismissRequest = { careTypeDropdownExpanded = false }
                ) {
                    careTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                viewModel.onCareTypeChange(type)
                                careTypeDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // --- Fecha ---
            OutlinedTextField(
                value = date,
                onValueChange = {},
                readOnly = true,
                label = { Text("Fecha") },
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

            // --- Notas ---
            OutlinedTextField(
                value = notes,
                onValueChange = viewModel::onNotesChange,
                label = { Text("Notas (Opcional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )

            // --- Imagen ---
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Color.LightGray, CircleShape)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (currentImageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(currentImageUri),
                        contentDescription = "Imagen del cuidado",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text("Añadir foto", modifier = Modifier.padding(8.dp))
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
                }
                Button(onClick = {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        createImageUri(context)?.let {
                            tempCameraUri = it
                            cameraLauncher.launch(it)
                        }
                    } else {
                        requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }) {
                    Icon(Icons.Filled.CameraAlt, "Cámara")
                }
            }
        }
    }
}