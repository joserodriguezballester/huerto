package com.example.jardineria2025.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jardineria2025.data.model.CareLog
import com.example.jardineria2025.data.model.Plant
import com.example.jardineria2025.data.repository.ICareLogRepository
import com.example.jardineria2025.data.repository.IPlantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CareLogUiState(
    val plant: Plant? = null,
    val careLogs: List<CareLog> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CareLogViewModel @Inject constructor(
    private val careLogRepository: ICareLogRepository,
    private val plantRepository: IPlantRepository // Para obtener el nombre de la planta
) : ViewModel() {

    private val _uiState = MutableStateFlow(CareLogUiState())
    val uiState: StateFlow<CareLogUiState> = _uiState.asStateFlow()

    fun loadCareLogsForPlant(plantId: Int) {
        _uiState.value = CareLogUiState(isLoading = true)
        viewModelScope.launch {
            // Cargar los detalles de la planta para tener su nombre
            plantRepository.getPlantById(plantId)
                .catch { e ->
                    _uiState.value =
                        _uiState.value.copy(error = "Error cargando planta: ${e.message}")
                }
                .collect { plant ->
                    _uiState.value = _uiState.value.copy(plant = plant)
                }
        }

        viewModelScope.launch {
            // Cargar los registros de cuidado
            careLogRepository.getCareLogsForPlant(plantId)
                .catch { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Error cargando cuidados: ${e.message}"
                    )
                }
                .collect { logs ->
                    _uiState.value = _uiState.value.copy(isLoading = false, careLogs = logs)
                }
        }
    }

    // Aquí iría la lógica para añadir, editar o borrar un CareLog
    fun deleteCareLog(careLog: CareLog) {
        viewModelScope.launch {
            try {
                careLogRepository.deleteCareLog(careLog)
            } catch (e: Exception) {
                _uiState.value =
                    _uiState.value.copy(error = "Error al borrar el registro: ${e.message}")
            }
        }
    }
}