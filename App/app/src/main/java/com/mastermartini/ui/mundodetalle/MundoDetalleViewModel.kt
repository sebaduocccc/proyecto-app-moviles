package com.mastermartini.ui.mundodetalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mastermartini.data.remote.mensajeUsuario
import com.mastermartini.data.repository.RecetaMundoRepository
import com.mastermartini.ui.navigation.MundoDetalleDestination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MundoDetalleViewModel(
    savedStateHandle: SavedStateHandle,

    private val repository: RecetaMundoRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MundoDetalleUiState())

    val uiState: StateFlow<MundoDetalleUiState> = _uiState.asStateFlow()

    private val recetaId: String = checkNotNull(savedStateHandle[MundoDetalleDestination.ARG_ID])

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.value = MundoDetalleUiState(isLoading = true)
            _uiState.value = try {
                val receta = repository.getDetalle(recetaId)
                MundoDetalleUiState(
                    isLoading = false,
                    receta = receta,
                    errorMessage = if (receta == null) "Receta no encontrada" else null,
                )
            } catch (e: Exception) {
                MundoDetalleUiState(isLoading = false, errorMessage = e.mensajeUsuario("No se pudo cargar la receta"))
            }
        }
    }
}
