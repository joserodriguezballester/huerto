package com.example.jardineria2025.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jardineria2025.data.model.Plant
import com.example.jardineria2025.data.repository.IPlantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlantDetailUiState(
    val plant: Plant? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PlantDetailViewModel @Inject constructor(
    private val plantRepository: IPlantRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlantDetailUiState())
    val uiState: StateFlow<PlantDetailUiState> = _uiState.asStateFlow()

    fun loadPlantDetails(plantId: Int) {
        _uiState.value = PlantDetailUiState(isLoading = true)
        viewModelScope.launch {
            plantRepository.getPlantById(plantId) // Asume que esto devuelve Flow<Plant?>
                .catch { e ->
                    _uiState.value = PlantDetailUiState(error = "Error cargando detalles: ${e.message}")
                }
                .collect { plant ->
                    if (plant != null) {
                        _uiState.value = PlantDetailUiState(plant = plant)
                    } else {
                        _uiState.value = PlantDetailUiState(error = "Planta no encontrada")
                    }
                }
        }
    }
}
