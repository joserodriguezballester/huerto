package com.example.jardineria2025.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jardineria2025.data.model.Plant
import com.example.jardineria2025.data.model.Species
import com.example.jardineria2025.data.repository.IPlantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

// Definir un estado para la UI de la lista de plantas
data class PlantListUiState(
    val plants: List<Plant> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PlantViewModel @Inject constructor(
    private val plantRepository: IPlantRepository // Hilt inyectará el PlantRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlantListUiState(isLoading = true))
    val uiState: StateFlow<PlantListUiState> = _uiState.asStateFlow()
    private val TAG = "PlantViewModel"

    init {

            loadPlants() // Luego carga las plantas como antes

    }
    fun loadPlants() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            plantRepository.getAllPlants()
                .catch { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
                .collect { plants ->
                    _uiState.value = PlantListUiState(plants = plants, isLoading = false)
                }
        }
    }

    fun addPlant(
        speciesId: Int,             // <<<--- CAMBIO: Ahora es el ID de la especie
        customName: String?,
        potId: Int,
        plantingDate: String,
        imageUriString: String?,
        // Opcional: Podrías pasar el objeto Species completo si ya lo tienes en la UI
        // selectedSpecies: Species
    ) {
        // Validaciones
        if (speciesId <= 0 || plantingDate.isBlank() /* || potId <= 0 */) {
            _uiState.value = _uiState.value.copy(error = "La especie, la fecha y la maceta son requeridos.")
            return
        }

        viewModelScope.launch {
            try {
                // Para construir el objeto Plant (UI) que espera un objeto Species,
                // necesitarías obtener el objeto Species desde el speciesId.
                // Esto es si tu modelo Plant (UI) tiene `species: Species` y no solo `speciesId`.

                // Opción 1: Si Plant (UI) tiene `species: Species` y necesitas cargarla aquí.
                // Esta opción requiere inyectar y usar ISpeciesRepository.
                // Es menos ideal hacer una llamada de red/BD aquí si puedes evitarlo.
                /*
                val speciesObject: Species? = speciesRepository.getSpeciesById(speciesId).firstOrNull() // CUIDADO: .firstOrNull() puede ser bloqueante si el Flow no emite inmediatamente
                if (speciesObject == null) {
                    _uiState.value = _uiState.value.copy(error = "Especie no encontrada.")
                    return@launch
                }
                val newPlant = Plant(
                    id = 0, // El ID se autogenerará en la base de datos
                    species = speciesObject, // <<<--- Objeto Species completo
                    customName = customName,
                    potId = potId,
                    plantingDate = plantingDate,
                    mainImageUri = imageUriString
                )
                */

                // Opción 2: Si el modelo Plant (UI) solo necesita speciesId temporalmente para la inserción,
                // y el PlantRepository se encarga de que al leer, se popule el objeto Species.
                // O, si la UI (`AddPlantScreen`) ya tiene el objeto `Species` completo
                // y se lo pasa al ViewModel. Este es el escenario más limpio.

                // Asumamos que AddPlantScreen ya obtuvo el objeto `Species` y lo pasa,
                // o que el modelo Plant (UI) puede ser construido temporalmente solo con la información
                // necesaria para `Plant.toEntity()`.
                // Si `Plant.toEntity()` solo necesita `species.id`, entonces construir un
                // objeto `Species` "parcial" aquí es suficiente.

                // Escenario más probable y recomendado:
                // AddPlantScreen ya tiene el objeto Species seleccionado por el usuario.
                // Pasa ese objeto Species directamente a esta función addPlant, o al menos
                // la información necesaria para construirlo aquí si tu modelo Plant (UI) lo requiere.

                // Para este ejemplo, asumiré que tu `Plant.toEntity()` es inteligente y solo necesita
                // el `species.id` que puede obtener de un objeto `Species` que tenga al menos el `id`.
                // Si tu modelo `Plant` (UI) es: data class Plant(val id: Int, val species: Species, ...)
                // entonces necesitas el objeto `Species` completo.

                // Si `AddPlantScreen` te pasa el objeto `Species` completo (ej. `selectedSpecies: Species`):
                // val newPlant = Plant(
                //     id = 0,
                //     species = selectedSpecies, // Usas el objeto Species completo pasado desde la UI
                //     customName = customName,
                //     potId = potId,
                //     plantingDate = plantingDate,
                //     mainImageUri = imageUriString
                // )

                // Si SOLO tienes speciesId y necesitas construir el Plant (UI) que requiere un objeto Species:
                // Esta es la parte más delicada. ¿Cómo obtienes el objeto Species completo?
                // Idealmente, la pantalla que llama a addPlant ya tiene este objeto.
                // Si NO es así, tendrías que cargarlo aquí.
                // Por simplicidad, y para evitar una llamada extra al repo de especies aquí,
                // ajustaremos el modelo Plant (UI) o la forma en que se construye para la inserción.

                // Solución pragmática si Plant (UI) espera `species: Species`:
                // La pantalla `AddPlantScreen` debería obtener el objeto `Species` completo cuando el usuario lo selecciona
                // y pasarlo a esta función `addPlant`.
                // Cambiamos la firma de `addPlant` para aceptar `selectedSpecies: Species`
                // en lugar de `speciesId: Int`.

                // ---> VAMOS A ASUMIR QUE AddPlantScreen ya te da el objeto Species <---
                // Si ese no es el caso, la lógica de la UI para obtenerlo es crucial.
                // Por ahora, para que el ViewModel funcione, si `Plant` (UI) necesita `Species` (UI),
                // y solo tienes `speciesId` aquí, tendrías que cargarlo o recibirlo.

                // Para que el código actual funcione sin cambiar mucho la firma,
                // y asumiendo que `Plant.toEntity()` puede funcionar si el objeto `Species`
                // dentro de `Plant` (UI) solo tiene el `id` poblado:
                val dummySpeciesForEntityMapping = Species(
                    id = speciesId,
                    scientificName = "",
                    commonName = null,
                    description = null,
                    careInstructions = null,
                    sunlightNeeds = null,
                    wateringNeeds = null,
                    floweringSeason = null,
                    soilType = null,
                    nativeArea = null,
                    genericImageUri = null
                )

                val newPlant = Plant(
                    id = 0, // El ID se autogenerará en la base de datos
                    species = dummySpeciesForEntityMapping, // Solo necesitamos el ID para el .toEntity()
                    customName = customName,
                    potId = potId,
                    plantingDate = plantingDate,
                    mainImageUri = imageUriString
                )
                // Recuerda que Plant.toEntity() usa newPlant.species.id, así que esto funciona.

                plantRepository.insertPlant(newPlant)
                // Considera recargar la lista de plantas o manejar el estado de la UI
                // _uiState.value = _uiState.value.copy(isLoading = false, error = null) // o alguna confirmación
                // loadPlants() // Si quieres que la lista se refresque inmediatamente
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Error al guardar la planta: ${e.message}")
            }
        }
    }




    fun deletePlant(plant: Plant) {
        viewModelScope.launch {
            try {
                plantRepository.deletePlant(plant)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Error al eliminar planta: ${e.message}")
            }
        }
    }

    // Puedes añadir más funciones para update, delete, etc.
}
