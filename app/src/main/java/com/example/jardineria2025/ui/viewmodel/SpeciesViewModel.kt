package com.example.jardineria2025.ui.viewmodel // O tu paquete de viewmodels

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

data class SpeciesListUiState(
    val speciesList: List<Species> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SpeciesViewModel @Inject constructor(
    private val speciesRepository: ISpeciesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpeciesListUiState())
    val uiState: StateFlow<SpeciesListUiState> = _uiState.asStateFlow()

    init {
        loadAllSpecies()
    }

    fun loadAllSpecies() {
        _uiState.value = SpeciesListUiState(isLoading = true)
        viewModelScope.launch {
            speciesRepository.getAllSpecies() // Asume que devuelve Flow<List<Species>>
                .catch { e ->
                    _uiState.value = SpeciesListUiState(error = "Error cargando especies: ${e.message}")
                }
                .collect { species ->
                    _uiState.value = SpeciesListUiState(speciesList = species)
                }
        }
    }

    // Podrías añadir funciones para borrar o interactuar con especies si es necesario
}
