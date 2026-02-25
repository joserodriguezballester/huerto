package com.example.jardineria2025.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jardineria2025.data.model.Species
import com.example.jardineria2025.data.repository.ISpeciesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditSpeciesViewModel @Inject constructor(
    private val speciesRepository: ISpeciesRepository
) : ViewModel() {

    // --- Estados para los campos del formulario ---
    private val _commonName = MutableStateFlow("")
    val commonName: StateFlow<String> = _commonName.asStateFlow()

    private val _scientificName = MutableStateFlow("")
    val scientificName: StateFlow<String> = _scientificName.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _genericImageUri = MutableStateFlow<String?>(null)
    val genericImageUri: StateFlow<String?> = _genericImageUri.asStateFlow()

    private val _wateringNeeds = MutableStateFlow("")
    val wateringNeeds: StateFlow<String> = _wateringNeeds.asStateFlow()

    private val _lightNeeds = MutableStateFlow("")
    val lightNeeds: StateFlow<String> = _lightNeeds.asStateFlow()

    private val _careInstructions = MutableStateFlow("")
    val careInstructions: StateFlow<String> = _careInstructions.asStateFlow()
    // ... otros campos que tenga tu modelo Species ...


    private val _isLoadingSpecies = MutableStateFlow(false)
    val isLoadingSpecies: StateFlow<Boolean> = _isLoadingSpecies.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _navigateBack = MutableStateFlow(false)
    val navigateBack: StateFlow<Boolean> = _navigateBack.asStateFlow()

    private var currentSpeciesId: Int? = null

    fun loadSpecies(speciesId: Int) {
        currentSpeciesId = speciesId
        _isLoadingSpecies.value = true
        _error.value = null
        viewModelScope.launch {
            speciesRepository.getSpeciesById(speciesId)
                .catch { e ->
                    _error.value = "Error cargando especie: ${e.message}"
                    _isLoadingSpecies.value = false
                }
                .collect { species ->
                    _isLoadingSpecies.value = false
                    species?.let {
                        _commonName.value = it.commonName ?: ""
                        _scientificName.value = it.scientificName
                        _description.value = it.description ?: ""
                        _genericImageUri.value = it.genericImageUri
                        _wateringNeeds.value = it.wateringNeeds ?: ""
                        //    _lightNeeds.value = it.lightNeeds ?: ""
                        _careInstructions.value = it.careInstructions ?: ""
                        // ... poblar otros campos ...
                    } ?: run {
                        _error.value = "Especie no encontrada para editar."
                    }
                }
        }
    }

    fun prepareNewSpecies() {
        currentSpeciesId = null
        _commonName.value = ""
        _scientificName.value = ""
        _description.value = ""
        _genericImageUri.value = null
        _wateringNeeds.value = ""
        _lightNeeds.value = ""
        _careInstructions.value = ""
        // ... resetear otros campos ...
        _error.value = null
    }

    // --- Funciones para actualizar los estados desde la UI ---
    fun onCommonNameChange(name: String) {
        _commonName.value = name
    }

    fun onScientificNameChange(name: String) {
        _scientificName.value = name
    }

    fun onDescriptionChange(desc: String) {
        _description.value = desc
    }

    fun onGenericImageUriChange(uri: String?) {
        _genericImageUri.value = uri
    }

    fun onWateringNeedsChange(needs: String) {
        _wateringNeeds.value = needs
    }

    fun onLightNeedsChange(needs: String) {
        _lightNeeds.value = needs
    }

    fun onCareInstructionsChange(instructions: String) {
        _careInstructions.value = instructions
    }
    // ... otros onChanged ...

    fun saveSpecies() {
        if (_scientificName.value.isBlank()) {
            _error.value = "El nombre científico es obligatorio."
            return
        }
        // Puedes añadir más validaciones aquí

        _error.value = null

        val speciesToSave = Species(
            id = currentSpeciesId ?: 0, // Asume que 0 indica nueva especie para el DAO
            scientificName = _scientificName.value,
            commonName = _commonName.value.takeIf { it.isNotBlank() },
            description = _description.value.takeIf { it.isNotBlank() },
            careInstructions = _careInstructions.value.takeIf { it.isNotBlank() },
            sunlightNeeds = _lightNeeds.value.takeIf { it.isNotBlank() },
            wateringNeeds = _wateringNeeds.value.takeIf { it.isNotBlank() },
            floweringSeason = null,
            soilType = null,
            nativeArea = null,
            genericImageUri = _genericImageUri.value,
            // ... otros campos ...
        )

        viewModelScope.launch {
            try {
                if (currentSpeciesId == null) {
                    speciesRepository.addSpecies(speciesToSave) // Asume que tienes este método
                } else {
                    speciesRepository.updateSpecies(speciesToSave) // Asume que tienes este método
                }
                _navigateBack.value = true
            } catch (e: Exception) {
                _error.value = "Error al guardar la especie: ${e.message}"
            }
        }
    }

    fun onNavigationDone() {
        _navigateBack.value = false
    }
}