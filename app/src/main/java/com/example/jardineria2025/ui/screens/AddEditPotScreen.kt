package com.example.jardineria2025.ui.screens

import android.Manifest
import android.icu.util.Calendar
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.widget.DatePicker
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.os.ConfigurationCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.jardineria2025.data.model.Pot
import com.example.jardineria2025.ui.viewmodel.PotViewModel
import com.example.jardineria2025.utils.createImageUri
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPotScreen(
    navController: NavController,
    potId: Int?, // Nullable, si es null es para añadir, sino para editar
    mainScaffoldPadding: PaddingValues,
    potViewModel: PotViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by potViewModel.uiState.collectAsState()

    var potName by rememberSaveable { mutableStateOf("") }
    var potLocation by rememberSaveable { mutableStateOf("") }
    var potStartDate by rememberSaveable { mutableStateOf("") }
    var potImageUri by rememberSaveable { mutableStateOf<Uri?>(null) } // <<<--- NUEVO ESTADO PARA EL URI

    val isEditing = potId != -1
    Log.i("AddEditPotScreen", "isEditing: $isEditing, potId: $potId")
    val screenTitle = if (isEditing) "Editar Maceta" else "Añadir Nueva Maceta"

    // --- Image Pickers y Permisos (similar a AddPlantScreen) ---
    var tempCameraUriForPot by remember { mutableStateOf<Uri?>(null) } // Específico para esta pantalla

    val imagePickerLauncherForPot = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> potImageUri = uri }
    )

    val cameraLauncherForPot = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            if (success && tempCameraUriForPot != null) {
                potImageUri = tempCameraUriForPot
            } else {
                tempCameraUriForPot = null // Limpiar si falla o se cancela
            }
        }
    )

    val requestCameraPermissionLauncherForPot =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            val newUri = createImageUri(context) // Usa tu función de utilidad
            if (newUri != null) {
                tempCameraUriForPot = newUri
                cameraLauncherForPot.launch(newUri)
            } else {
                Toast.makeText(context, "Error al crear archivo de imagen", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }
    // --- Fin de Image Pickers y Permisos ---

    LaunchedEffect(key1 = potId) {
        if (isEditing) {
      //      potViewModel.loadPotById(potId)
        } else {
    //        potViewModel.clearSelectedPot() // Limpiar si es para añadir nuevo
            // Opcional: resetear campos
            potName = ""
            potLocation = ""
            potStartDate = ""
            potImageUri = null
        }
    }


    // Cuando selectedPot cambie (después de cargar para editar), actualiza los estados locales
    LaunchedEffect(key1 = uiState.selectedPot) {
        uiState.selectedPot?.let { potToEdit ->
            if (isEditing && potToEdit.id == potId) {
                potName = potToEdit.name
                potLocation = potToEdit.location ?: ""
                potStartDate = potToEdit.startDate ?: ""
                potImageUri = potToEdit.imageUri?.let { Uri.parse(it) } // <<<--- CARGAR URI EXISTENTE
            }
        }
    }


    // DatePickerDialog para potStartDate
    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDayOfMonth: Int ->
            val currentLocaleFromConfig =
                ConfigurationCompat.getLocales(context.resources.configuration)[0]
            val localeForFormatter = currentLocaleFromConfig ?: Locale.US
            val sdf = SimpleDateFormat("dd-MM-yyyy", localeForFormatter)
            val newCalendar = Calendar.getInstance()
            newCalendar.set(selectedYear, selectedMonth, selectedDayOfMonth)
            potStartDate = sdf.format(newCalendar.time)
        }, year, month, day
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Previsualización y Selección de Imagen ---
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Color.LightGray)
                    .clickable {
                        // Podrías abrir un diálogo aquí para elegir Galería/Cámara
                        // o directamente la galería por defecto.
                        imagePickerLauncherForPot.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (potImageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(model = potImageUri),
                        contentDescription = "Imagen de la maceta",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = "Seleccionar imagen", modifier = Modifier.size(48.dp))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    imagePickerLauncherForPot.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = "Galería")
                    Spacer(Modifier.width(4.dp))
                    Text("Galería")
                }
                Button(onClick = {
                    when (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)) {
                        PackageManager.PERMISSION_GRANTED -> {
                            val newUri = createImageUri(context)
                            if (newUri != null) {
                                tempCameraUriForPot = newUri
                                cameraLauncherForPot.launch(newUri)
                            } else {
                                Toast.makeText(context, "Error al crear archivo", Toast.LENGTH_SHORT).show()
                            }
                        }
                        else -> requestCameraPermissionLauncherForPot.launch(Manifest.permission.CAMERA)
                    }
                }) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = "Cámara")
                    Spacer(Modifier.width(4.dp))
                    Text("Cámara")
                }
            }
            // --- Fin de Previsualización y Selección de Imagen ---


            OutlinedTextField(
                value = potName,
                onValueChange = { potName = it },
                label = { Text("Nombre de la Maceta (*)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = potLocation,
                onValueChange = { potLocation = it },
                label = { Text("Ubicación (opcional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = potStartDate,
                onValueChange = {},
                label = { Text("Fecha de Inicio (opcional)") },
                readOnly = true,
                trailingIcon = {
                    Icon(
                        Icons.Filled.DateRange,
                        contentDescription = "Seleccionar fecha",
                        modifier = Modifier.clickable { datePickerDialog.show() }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { datePickerDialog.show() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (potName.isNotBlank()) {
                        val imageUriString = potImageUri?.toString() // Convertir URI a String para guardar

                        if (isEditing && potId != null) {
//                            potViewModel.updatePot(
//                                Pot( // Pasamos el objeto Pot completo
//                                    id = potId,
//                                    name = potName,
//                                    location = potLocation.ifBlank { null },
//                                    startDate = potStartDate.ifBlank { null },
//                                    imageUri = imageUriString // <<<--- PASAR URI
//                                )
//                            )
                        } else {
                            potViewModel.addPot(
                                name = potName,
                                location = potLocation.ifBlank { null },
                                startDate = potStartDate.ifBlank { null },
                                imageUri = imageUriString // <<<--- PASAR URI
                            )
                        }
                        navController.popBackStack()
                    } else {
                        Toast.makeText(context, "El nombre de la maceta es obligatorio", Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = potName.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditing) "Guardar Cambios" else "Añadir Maceta")
            }

            uiState.error?.let { error ->
                Text(
                    "Error: $error",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
                LaunchedEffect(error) { // Mostrar Toast y limpiar error
                    Toast.makeText(context, error, Toast.LENGTH_LONG).show()
              //      potViewModel.clearError()
                }
            }
        }
    }
}