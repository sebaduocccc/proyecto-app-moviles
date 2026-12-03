package com.mastermartini.ui.suscripcion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mastermartini.data.remote.mensajeUsuario
import com.mastermartini.data.repository.SuscripcionRepository
import com.mastermartini.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SuscripcionViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val repository: SuscripcionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SuscripcionUiState())

    val uiState: StateFlow<SuscripcionUiState> = _uiState.asStateFlow()

    private var usuarioId: Int? = null

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val id = usuarioRepository.usuarioActualId()
            if (id == null) {
                _uiState.value = SuscripcionUiState(isLoading = false, esInvitado = true)
                return@launch
            }
            usuarioId = id

            try {
                val planes = repository.getPlanes()
                val suscripcion = repository.getSuscripcion(id)
                _uiState.update { it.copy(isLoading = false, planes = planes, suscripcion = suscripcion) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.mensajeUsuario("No se pudieron cargar los planes"))
                }
            }
        }
    }

    fun suscribir(plan: String) {
        val id = usuarioId ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(procesando = true, errorMessage = null) }
            try {
                val suscripcion = repository.suscribir(id, plan)
                _uiState.update { it.copy(procesando = false, suscripcion = suscripcion, mensaje = "¡Ya eres PRO!") }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(procesando = false, errorMessage = e.mensajeUsuario("No se pudo completar la suscripción"))
                }
            }
        }
    }

    fun cancelar() {
        val suscripcion = _uiState.value.suscripcion ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(procesando = true, errorMessage = null) }
            try {
                val cancelada = repository.cancelar(suscripcion.id)
                _uiState.update {
                    it.copy(procesando = false, suscripcion = cancelada, mensaje = "Tu suscripción fue cancelada")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(procesando = false, errorMessage = e.mensajeUsuario("No se pudo cancelar la suscripción"))
                }
            }
        }
    }

    fun onMensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
