package com.mastermartini.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mastermartini.data.model.Receta
import com.mastermartini.data.remote.mensajeUsuario
import com.mastermartini.data.repository.RecetaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel (
    private val repository: RecetaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())

    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var allRecetas: List<Receta> = emptyList()

    private var cargaJob: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        cargaJob?.cancel()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        cargaJob = viewModelScope.launch {
            repository.recetas
                .catch { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.mensajeUsuario("No se pudieron cargar las recetas"))
                    }
                }
                .collect { recetas ->
                    allRecetas = recetas

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            recetas = filterRecetas(allRecetas, it.query),
                        )
                    }
                }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update {
            it.copy(
                query = newQuery,
                recetas = filterRecetas(allRecetas, newQuery),
            )
        }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    private fun filterRecetas(recetas: List<Receta>, query: String): List<Receta> {
        return recetas.filter { it.title.contains(query, ignoreCase = true) }
    }

}