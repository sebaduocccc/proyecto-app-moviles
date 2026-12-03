package com.mastermartini.ui.home

import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.RecetaRepository
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<RecetaRepository>()

    private val recetas = listOf(Datos.receta(1, "Pastel Chocolate"), Datos.receta(2, "Donuts"))

    @Test
    fun alIniciar_cargaLasRecetas() {
        every { repository.recetas } returns flowOf(recetas)

        val viewModel = HomeViewModel(repository)

        assertEquals(recetas, viewModel.uiState.value.recetas)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun buscar_filtraPorTituloSinImportarMayusculas() {
        every { repository.recetas } returns flowOf(recetas)
        val viewModel = HomeViewModel(repository)

        viewModel.onQueryChange("donu")

        assertEquals(listOf("Donuts"), viewModel.uiState.value.recetas.map { it.title })
    }

    @Test
    fun errorAlCargar_muestraMensajeYReintentarFunciona() {
        every { repository.recetas } returns flow { throw ApiException(0, "Sin conexión") }
        val viewModel = HomeViewModel(repository)
        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)

        every { repository.recetas } returns flowOf(recetas)
        viewModel.cargar()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(2, viewModel.uiState.value.recetas.size)
    }

    @Test
    fun seleccionarCategoria() {
        every { repository.recetas } returns flowOf(recetas)
        val viewModel = HomeViewModel(repository)

        viewModel.onCategorySelected("Popular")

        assertEquals("Popular", viewModel.uiState.value.selectedCategory)
    }
}
