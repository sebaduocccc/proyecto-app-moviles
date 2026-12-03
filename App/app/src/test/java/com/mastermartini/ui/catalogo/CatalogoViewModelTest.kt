package com.mastermartini.ui.catalogo

import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.ProductoRepository
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class CatalogoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<ProductoRepository>()

    private val productos = listOf(Datos.producto(1, "Chocolate amargo"), Datos.producto(2, "Cobertura"))

    @Test
    fun alIniciar_cargaLosProductos() {
        every { repository.productos } returns flowOf(productos)

        val viewModel = CatalogoViewModel(repository)

        assertEquals(productos, viewModel.uiState.value.productos)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun buscar_filtraPorNombre() {
        every { repository.productos } returns flowOf(productos)
        val viewModel = CatalogoViewModel(repository)

        viewModel.onQueryChange("CHOCO")

        assertEquals(listOf(1), viewModel.uiState.value.productos.map { it.id })
    }

    @Test
    fun errorAlCargar_muestraMensaje() {
        every { repository.productos } returns flow { throw ApiException(0, "Sin conexión") }

        val viewModel = CatalogoViewModel(repository)

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
