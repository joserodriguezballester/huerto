package com.example.jardineria2025.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jardineria2025.data.model.CareLog
import com.example.jardineria2025.data.repository.ICareLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AddEditCareLogViewModel @Inject constructor(
    private val repository: ICareLogRepository
) : ViewModel() {

    private val _careType = MutableStateFlow("")
    val careType: StateFlow<String> = _careType.asStateFlow()

    private val _notes = MutableStateFlow("")
    val notes: StateFlow<String> = _notes.asStateFlow()

    private val _imageUri = MutableStateFlow<String?>(null)
    val imageUri: StateFlow<String?> = _imageUri.asStateFlow()

    private val _date = MutableStateFlow("")
    val date: StateFlow<String> = _date.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _navigateBack = MutableStateFlow(false)
    val navigateBack: StateFlow<Boolean> = _navigateBack.asStateFlow()

    // --- NUEVA FUNCIÓN PARA CARGAR ---
    fun loadCareLog(careLogId: Int) {
        viewModelScope.launch {
            repository.getCareLogById(careLogId)?.let { log ->
                _careType.value = log.careType
                _notes.value = log.notes ?: ""
                _date.value = log.date
                _imageUri.value = log.imageUri
            }
        }
    }

    // Lógica para preparar un nuevo registro
    fun prepareNewCareLog(plantId: Int) {
        // Poner la fecha actual por defecto en el formato que usamos
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        _date.value = sdf.format(Date())
        _careType.value = ""
        _notes.value = ""
        _imageUri.value = null
        _error.value = null
    }

    fun saveCareLog(plantId: Int, careLogId: Int) { // Recibe el careLogId
        if (_careType.value.isBlank()) {
            _error.value = "El tipo de cuidado es obligatorio."
            return
        }
        _error.value = null

        val logToSave = CareLog(
            // Si estamos editando, usamos el careLogId. Si no, 0 para que Room lo genere.
            id = if (careLogId != -1) careLogId else 0,
            plantId = plantId,
            careType = _careType.value,
            notes = _notes.value.takeIf { it.isNotBlank() },
            date = _date.value,
            imageUri = _imageUri.value
        )

        viewModelScope.launch {
            try {
                if (logToSave.id == 0) {
                    repository.insertCareLog(logToSave) // Insertar nuevo
                } else {
                    repository.updateCareLog(logToSave) // Actualizar existente
                }
                _navigateBack.value = true
            } catch (e: Exception) {
                _error.value = "Error al guardar el registro: ${e.message}"
            }
        }
    }

    // Funciones para actualizar el estado desde la UI
    fun onCareTypeChange(type: String) {
        _careType.value = type
    }

    fun onNotesChange(newNotes: String) {
        _notes.value = newNotes
    }

    fun onImageUriChange(uri: String?) {
        _imageUri.value = uri
    }

    fun onDateChange(newDate: String) {
        _date.value = newDate
    }

    fun saveCareLog(plantId: Int) {
        if (_careType.value.isBlank()) {
            _error.value = "El tipo de cuidado es obligatorio."
            return
        }
        _error.value = null

        val newCareLog = CareLog(
            id = 0, // Room generará el ID
            plantId = plantId,
            careType = _careType.value,
            notes = _notes.value.takeIf { it.isNotBlank() },
            date = _date.value,
            imageUri = _imageUri.value
        )

        viewModelScope.launch {
            try {
                repository.insertCareLog(newCareLog)
                _navigateBack.value = true
            } catch (e: Exception) {
                _error.value = "Error al guardar el registro: ${e.message}"
            }
        }
    }

    fun onNavigationDone() {
        _navigateBack.value = false
    }
}
