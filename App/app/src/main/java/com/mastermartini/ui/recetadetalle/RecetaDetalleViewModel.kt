package com.mastermartini.ui.recetadetalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mastermartini.data.remote.mensajeUsuario
import com.mastermartini.data.repository.RecetaRepository
import com.mastermartini.ui.navigation.RecetaDetalleDestination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecetaDetalleViewModel(
    savedStateHandle: SavedStateHandle,

    private val repository: RecetaRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecetaDetalleUiState())

    val uiState: StateFlow<RecetaDetalleUiState> = _uiState.asStateFlow()

    private val recetaId: Int = checkNotNull(savedStateHandle[RecetaDetalleDestination.ARG_RECETA_ID])

    init {
        viewModelScope.launch {
            _uiState.value = try {
                RecetaDetalleUiState(isLoading = false, receta = repository.getReceta(recetaId))
            } catch (e: Exception) {
                RecetaDetalleUiState(isLoading = false, errorMessage = e.mensajeUsuario("No se pudo cargar la receta"))
            }
        }
    }
}