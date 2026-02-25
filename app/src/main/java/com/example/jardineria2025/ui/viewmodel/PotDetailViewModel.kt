package com.example.jardineria2025.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jardineria2025.data.model.Pot
import com.example.jardineria2025.data.repository.IPotRepository
import com.example.jardineria2025.data.repository.IPlantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PotDetailUiState(
    val pot: Pot? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PotDetailViewModel @Inject constructor(
    private val potRepository: IPotRepository,
    private val plantRepository: IPlantRepository // Para obtener las plantas de esta maceta
) : ViewModel() {

    private val _potDetailState = MutableStateFlow(PotDetailUiState())
    val potDetailState: StateFlow<PotDetailUiState> = _potDetailState.asStateFlow()

    fun loadPotDetails(potId: Int) {
        _potDetailState.value = PotDetailUiState(isLoading = true)
        viewModelScope.launch {
            // Flujo para la maceta específica
            val potFlow = potRepository.getPotById(potId) // Asume que devuelve Flow<Pot?>
            // Flujo para las plantas de esa maceta
            val plantsInPotFlow =
                plantRepository.getPlantsForPot(potId) // Asume que devuelve Flow<List<Plant>>

            // Combinar ambos flujos
            potFlow.combine(plantsInPotFlow) { pot, plants ->
                pot?.copy(plants = plants) // Si la maceta existe, actualiza su lista de plantas
            }
                .catch { e ->
                    _potDetailState.value =
                        PotDetailUiState(error = "Error al cargar detalles: ${e.message}")
                }
                .collect { potWithPlants ->
                    if (potWithPlants != null) {
                        _potDetailState.value = PotDetailUiState(pot = potWithPlants)
                    } else {
                        _potDetailState.value = PotDetailUiState(error = "Maceta no encontrada")
                    }
                }
        }
    }
}