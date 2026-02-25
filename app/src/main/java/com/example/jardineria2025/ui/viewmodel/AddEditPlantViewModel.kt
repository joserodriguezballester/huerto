package com.example.jardineria2025.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jardineria2025.data.model.Plant
import com.example.jardineria2025.data.model.Pot
import com.example.jardineria2025.data.model.Species
import com.example.jardineria2025.data.repository.IPlantRepository
import com.example.jardineria2025.data.repository.IPotRepository
import com.example.jardineria2025.data.repository.ISpeciesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditPlantViewModel @Inject constructor(
    private val plantRepository: IPlantRepository,
    private val speciesRepository: ISpeciesRepository,
    private val potRepository: IPotRepository // Inyectar el repositorio de macetas
) : ViewModel() {

    // --- Estados para los campos del formulario ---
    private val _plantName = MutableStateFlow("")
    val plantName: StateFlow<String> = _plantName.asStateFlow()

    private val _selectedSpeciesId = MutableStateFlow<Int?>(null)
    val selectedSpeciesId: StateFlow<Int?> = _selectedSpeciesId.asStateFlow()

    private val _plantingDate = MutableStateFlow("")
    val plantingDate: StateFlow<String> = _plantingDate.asStateFlow()

    private val _mainImageUri = MutableStateFlow<String?>(null)
    val mainImageUri: StateFlow<String?> = _mainImageUri.asStateFlow()

    private val _selectedPotId = MutableStateFlow<Int?>(null)
    val selectedPotId: StateFlow<Int?> = _selectedPotId.asStateFlow()

    // --- Estado para la lista de especies disponibles ---
    private val _availableSpecies = MutableStateFlow<List<Species>>(emptyList())
    val availableSpecies: StateFlow<List<Species>> = _availableSpecies.asStateFlow()

    // --- Estado para la lista de macetas disponibles ---
    private val _availablePots = MutableStateFlow<List<Pot>>(emptyList()) // <<< AÑADIDO
    val availablePots: StateFlow<List<Pot>> = _availablePots.asStateFlow() // <<< AÑADIDO

    private val _isLoadingPlant = MutableStateFlow(false)
    val isLoadingPlant: StateFlow<Boolean> = _isLoadingPlant.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _navigateBack = MutableStateFlow(false)
    val navigateBack: StateFlow<Boolean> = _navigateBack.asStateFlow()

    private var currentPlantId: Int? = null

    init {
        loadAvailableSpecies()
        loadAvailablePots() // <<< LLAMAR A CARGAR MACETAS
    }

    private fun loadAvailableSpecies() {
        viewModelScope.launch {
            speciesRepository.getAllSpecies()
                .catch { e -> _error.value = "Error cargando especies: ${e.message}" }
                .collect { speciesList ->
                    _availableSpecies.value = speciesList
                }
        }
    }

    private fun loadAvailablePots() { // <<< NUEVA FUNCIÓN
        viewModelScope.launch {
            potRepository.getAllPots() // O un método similar que solo devuelva Pots si lo tienes
                .catch { e -> _error.value = "Error cargando macetas: ${e.message}" }
                .collect { potsList ->
                    _availablePots.value =
                        potsList // Asume que getAllPotsWithPlants devuelve List<Pot>
                }
        }
    }

    fun loadPlant(plantId: Int) {
        currentPlantId = plantId
        _isLoadingPlant.value = true
        _error.value = null // Limpiar errores previos
        viewModelScope.launch {
            plantRepository.getPlantById(plantId)
                .catch { e ->
                    _error.value = "Error cargando planta: ${e.message}"
                    _isLoadingPlant.value = false
                }
                .collect { plant ->
                    _isLoadingPlant.value = false
                    plant?.let {
                        _plantName.value = it.customName ?: ""
                        _selectedSpeciesId.value = it.species.id
                        _plantingDate.value = it.plantingDate ?: ""
                        _mainImageUri.value = it.mainImageUri
                        _selectedPotId.value = it.potId
                    } ?: run {
                        _error.value = "Planta no encontrada para editar."
                    }
                }
        }
    }

    fun prepareNewPlant() {
        currentPlantId = null
        _plantName.value = ""
        _selectedSpeciesId.value = null
        _plantingDate.value = "" // Considera poner la fecha actual por defecto aquí
        _mainImageUri.value = null
        _selectedPotId.value = null
        _error.value = null
    }

    // --- Funciones para actualizar los estados desde la UI ---
    fun onPlantNameChange(newName: String) {
        _plantName.value = newName
    }

    fun onSpeciesSelected(speciesId: Int?) {
        _selectedSpeciesId.value = speciesId
    } // Permitir null si se deselecciona

    fun onPlantingDateChange(newDate: String) {
        _plantingDate.value = newDate
    }

    fun onImageUriChange(newUri: String?) {
        _mainImageUri.value = newUri
    }

    fun onPotSelected(potId: Int?) {
        _selectedPotId.value = potId
    }


    fun savePlant() {
        val speciesIdVal = _selectedSpeciesId.value
        if (speciesIdVal == null) {
            _error.value = "Por favor, selecciona una especie para la planta."
            return
        }
        // Puedes añadir más validaciones aquí (ej. formato de fecha si es necesario)

        _error.value = null // Limpiar errores antes de intentar guardar

        // Encuentra el objeto Species completo para pasarlo al constructor de Plant
        // Esto es importante si tu modelo Plant espera el objeto Species completo y no solo el ID
        // al momento de la creación/actualización para lógicas internas o si el repositorio lo necesita.
        // Si tu repositorio solo necesita el speciesId, puedes simplificar esto.
        val selectedSpeciesObject = _availableSpecies.value.find { it.id == speciesIdVal }
        if (selectedSpeciesObject == null) {
            _error.value = "Especie seleccionada no válida. Por favor, recarga."
            return
        }
///////////////aquiiiiiiii ////////
        val plantToSave = Plant(
            id = currentPlantId ?: 0, // 0 para nueva planta si tu DAO usa 0 para autogenerar.
            // Si tu id es Long y autogenerado, y no quieres pasar 0,
            // podrías tener constructores separados o un método en el repo
            // que no tome el ID para la inserción.
            customName = _plantName.value.takeIf { it.isNotBlank() },
          //  speciesId = speciesIdVal, // ID de la especie
            species = selectedSpeciesObject, // Objeto Species completo
            plantingDate = _plantingDate.value.takeIf { it.isNotBlank() }!!,
            mainImageUri = _mainImageUri.value,
            potId = _selectedPotId.value!! // Puede ser null
        )

        viewModelScope.launch {
            try {
                if (currentPlantId == null) {
                    plantRepository.insertPlant(plantToSave)
                } else {
                    plantRepository.updatePlant(plantToSave)
                }
                _navigateBack.value = true
            } catch (e: Exception) {
                _error.value = "Error al guardar la planta: ${e.message}"
                // Log.e("AddEditPlantVM", "Error guardando planta", e) // Para depuración
            }
        }
    }

    fun onNavigationDone() {
        _navigateBack.value = false
        // También es un buen momento para limpiar el error si se mostró uno que no impidió la navegación
        // _error.value = null
    }
}