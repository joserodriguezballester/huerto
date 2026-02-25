package com.example.jardineria2025.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jardineria2025.data.model.Plant
import com.example.jardineria2025.data.model.Pot
import com.example.jardineria2025.data.model.toDomainModel
import com.example.jardineria2025.data.repository.IPlantRepository
import com.example.jardineria2025.data.repository.IPotRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PotUiState(
    val pots: List<Pot> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedPot: Pot? = null // Para editar o ver detalles
)

@HiltViewModel
class PotViewModel @Inject constructor(
    private val potRepository: IPotRepository,
    private val plantRepository: IPlantRepository

) : ViewModel() {

    private val _uiState = MutableStateFlow(PotUiState())
    val uiState: StateFlow<PotUiState> = _uiState.asStateFlow()

    init {
        loadPotsWithPlants()
        //   loadPots()
    }

    fun loadPots() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            potRepository.getAllPots()
                .catch { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
                .collect { pots ->
                    _uiState.value = _uiState.value.copy(isLoading = false, pots = pots)
                }
        }
    }

    fun addPot(
        name: String,
        location: String?,
        startDate: String?,
        imageUri: String?
    ) {
        if (name.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "El nombre de la maceta es obligatorio.")
            return
        }
        viewModelScope.launch {
            try {
                val newPot = Pot(
                    name = name,
                    location = location,
                    startDate = startDate,
                    imageUri = imageUri
                )
                potRepository.insertPot(newPot)
                // Opcional: Recargar la lista o asumir que el Flow se actualiza
                // loadPots() // Podría no ser necesario si el Flow de getAllPots se actualiza automáticamente
                _uiState.value = _uiState.value.copy(error = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Error al añadir maceta: ${e.message}")
            }
        }
    }

    private fun loadPotsWithPlants() {
        viewModelScope.launch {
            // Obtener el flujo de todas las macetas (mapeadas a Pot, con plants vacía inicialmente)
            val potsFlow = potRepository.getAllPots() // Asume que esto devuelve Flow<List<Pot>>
            // Obtener el flujo de todas las plantas (mapeadas a Plant, con su Species)
            val plantsFlow =
                plantRepository.getAllPlants() // Asume que esto devuelve Flow<List<Plant>>

            // Combinar los dos flujos
            potsFlow.combine(plantsFlow) { potsFromRepo, allPlantsWithSpecies ->
                Log.d(
                    "PotViewModel",
                    "Combine - Pots received: ${potsFromRepo.size}, Plants received: ${allPlantsWithSpecies.size}"
                )
                // Para cada maceta, encontrar sus plantas
                val populatedPots = potsFromRepo.map { pot ->
                    val plantsForThisPot = allPlantsWithSpecies.filter { plant ->
                        plant.potId == pot.id
                    }
                    Log.d(
                        "PotViewModel",
                        "Pot ID ${pot.id} (${pot.name}) - Found ${plantsForThisPot.size} plants."
                    )
                    // Crear una nueva instancia de Pot con la lista de plantas actualizada
                    pot.copy(plants = plantsForThisPot)
                }
                Log.d("PotViewModel", "Combine - Resulting populatedPots: ${populatedPots.size}")
                populatedPots // Esta es la List<Pot> que se emitirá al .collect
            }
                .catch { e ->
                    Log.e("PotViewModel", "Error loading pots with plants: ${e.message}", e)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Error desconocido"
                    )
                }
                .collect { finalPotsListWithPlants ->
                    Log.d(
                        "PotViewModel",
                        "Collect - Final list with plants size: ${finalPotsListWithPlants.size}"
                    )
                    if (finalPotsListWithPlants.isNotEmpty()) {
                        finalPotsListWithPlants.forEach { pot ->
                            Log.d(
                                "PotViewModel",
                                "Pot: ${pot.name}, Plant count: ${pot.plants.size}"
                            )
                            pot.plants.forEach { plant ->
                                Log.d(
                                    "PotViewModel",
                                    "  -> Plant: ${plant.customName ?: plant.species.commonName}"
                                )
                            }
                        }
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        pots = finalPotsListWithPlants,
                        error = null
                    )
                }
        }

        fun updatePot(pot: Pot) {
            if (pot.name.isBlank()) {
                _uiState.value =
                    _uiState.value.copy(error = "El nombre de la maceta es obligatorio.")
                return
            }
            viewModelScope.launch {
                try {
                    potRepository.updatePot(pot)
                    _uiState.value = _uiState.value.copy(error = null)
                } catch (e: Exception) {
                    _uiState.value =
                        _uiState.value.copy(error = "Error al actualizar maceta: ${e.message}")
                }
            }
        }

        fun deletePot(pot: Pot) {
            viewModelScope.launch {
                try {
                    potRepository.deletePot(pot)
                    _uiState.value = _uiState.value.copy(error = null)
                } catch (e: Exception) {
                    _uiState.value =
                        _uiState.value.copy(error = "Error al eliminar maceta: ${e.message}")
                }
            }
        }

        fun loadPotById(potId: Int) {
            viewModelScope.launch {
                _uiState.value =
                    _uiState.value.copy(isLoading = true, error = null, selectedPot = null)
                potRepository.getPotById(potId)
                    .catch { e ->
                        _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                    }
                    .collect { pot ->
                        _uiState.value = _uiState.value.copy(isLoading = false, selectedPot = pot)
                    }
            }
        }

        fun clearError() {
            _uiState.value = _uiState.value.copy(error = null)
        }

        fun clearSelectedPot() {
            _uiState.value = _uiState.value.copy(selectedPot = null)
        }
    }


}