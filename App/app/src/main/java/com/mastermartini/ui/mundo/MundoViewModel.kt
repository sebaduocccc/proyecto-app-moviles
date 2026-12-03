package com.mastermartini.ui.mundo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mastermartini.data.model.RecetaMundo
import com.mastermartini.data.remote.mensajeUsuario
import com.mastermartini.data.repository.RecetaMundoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MundoViewModel(
    private val repository: RecetaMundoRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MundoUiState())

    val uiState: StateFlow<MundoUiState> = _uiState.asStateFlow()

    private var todas: List<RecetaMundo> = emptyList()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                todas = repository.getPostres()
                _uiState.update { it.copy(isLoading = false, recetas = filtrar(todas, it.query)) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.mensajeUsuario("No se pudieron cargar las recetas del mundo"))
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query, recetas = filtrar(todas, query)) }
    }

    private fun filtrar(recetas: List<RecetaMundo>, query: String): List<RecetaMundo> =
        recetas.filter {
            it.nombre.contains(query, ignoreCase = true) || it.pais.orEmpty().contains(query, ignoreCase = true)
        }
}
