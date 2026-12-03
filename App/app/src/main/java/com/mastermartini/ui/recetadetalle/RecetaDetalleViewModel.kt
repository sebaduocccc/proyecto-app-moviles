package com.mastermartini.ui.recetadetalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mastermartini.data.model.Receta
import com.mastermartini.data.model.Roles
import com.mastermartini.data.remote.mensajeUsuario
import com.mastermartini.data.repository.RecetaRepository
import com.mastermartini.data.repository.SuscripcionRepository
import com.mastermartini.data.repository.UsuarioRepository
import com.mastermartini.ui.navigation.RecetaDetalleDestination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecetaDetalleViewModel(
    savedStateHandle: SavedStateHandle,

    private val repository: RecetaRepository,
    private val usuarioRepository: UsuarioRepository,
    private val suscripcionRepository: SuscripcionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecetaDetalleUiState())

    val uiState: StateFlow<RecetaDetalleUiState> = _uiState.asStateFlow()

    private val recetaId: Int = checkNotNull(savedStateHandle[RecetaDetalleDestination.ARG_RECETA_ID])

    fun cargar() {
        viewModelScope.launch {
            _uiState.value = try {
                val receta = repository.getReceta(recetaId)
                RecetaDetalleUiState(
                    isLoading = false,
                    receta = receta,
                    bloqueada = receta != null && !puedeVer(receta),
                )
            } catch (e: Exception) {
                RecetaDetalleUiState(isLoading = false, errorMessage = e.mensajeUsuario("No se pudo cargar la receta"))
            }
        }
    }

    private suspend fun puedeVer(receta: Receta): Boolean {
        if (!receta.esPro) return true
        val usuario = usuarioRepository.obtenerUsuarioActual() ?: return false
        return usuario.role == Roles.ADMIN || suscripcionRepository.esPro(usuario.id)
    }
}
