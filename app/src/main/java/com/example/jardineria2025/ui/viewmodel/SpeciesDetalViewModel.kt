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

data class SpeciesDetailUiState(
    val species: Species? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SpeciesDetailViewModel @Inject constructor(
    private val speciesRepository: ISpeciesRepository // Ya deberías tener esto bindeado en tu RepositoryModule
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpeciesDetailUiState())
    val uiState: StateFlow<SpeciesDetailUiState> = _uiState.asStateFlow()

    fun loadSpeciesDetails(speciesId: Int) {
        _uiState.value = SpeciesDetailUiState(isLoading = true)
        viewModelScope.launch {
            speciesRepository.getSpeciesById(speciesId) // Asume que ISpeciesRepository tiene getSpeciesById
                .catch { e ->
                    _uiState.value = SpeciesDetailUiState(error = "Error cargando detalles de la especie: ${e.message}")
                }
                .collect { species ->
                    if (species != null) {
                        _uiState.value = SpeciesDetailUiState(species = species)
                    } else {
                        _uiState.value = SpeciesDetailUiState(error = "Especie no encontrada")
                    }
                }
        }
    }
}
