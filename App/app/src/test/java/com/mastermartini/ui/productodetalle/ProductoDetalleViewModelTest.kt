package com.mastermartini.ui.productodetalle

import androidx.lifecycle.SavedStateHandle
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.ProductoRepository
import com.mastermartini.data.repository.RecetaRepository
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import com.mastermartini.ui.navigation.ProductoDetalleDestination
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProductoDetalleViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val productoRepository = mockk<ProductoRepository>()
    private val recetaRepository = mockk<RecetaRepository>()

    private fun crearViewModel() = ProductoDetalleViewModel(
        SavedStateHandle(mapOf(ProductoDetalleDestination.ARG_PRODUCTO_ID to 1)),
        productoRepository,
        recetaRepository,
    )

    @Test
    fun cargaElProductoYSusRecetas() {
        val producto = Datos.producto(recetaIds = listOf(1, 2))
        val recetas = listOf(Datos.receta(1), Datos.receta(2))
        coEvery { productoRepository.getProducto(1) } returns producto
        coEvery { recetaRepository.getRecetas(listOf(1, 2)) } returns recetas

        val viewModel = crearViewModel()

        assertEquals(producto, viewModel.uiState.value.producto)
        assertEquals(recetas, viewModel.uiState.value.recetas)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun productoInexistente_noTieneRecetas() {
        coEvery { productoRepository.getProducto(1) } returns null
        coEvery { recetaRepository.getRecetas(emptyList()) } returns emptyList()

        val viewModel = crearViewModel()

        assertNull(viewModel.uiState.value.producto)
        assertTrue(viewModel.uiState.value.recetas.isEmpty())
    }

    @Test
    fun errorDeConexion_muestraMensaje() {
        coEvery { productoRepository.getProducto(1) } throws ApiException(0, "Sin conexión")

        val viewModel = crearViewModel()

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
    }
}
