package com.mastermartini.ui.admin

import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.ProductoRepository
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AdminProductosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<ProductoRepository>()
    private val chocolate = Datos.producto(1, "Chocolate")
    private val cobertura = Datos.producto(2, "Cobertura")

    private fun crearViewModel(): AdminProductosViewModel {
        every { repository.productos } returns flowOf(listOf(chocolate, cobertura))
        return AdminProductosViewModel(repository)
    }

    @Test
    fun buscar_porNombre() {
        val viewModel = crearViewModel()

        viewModel.onQueryChange("cober")
        assertEquals(listOf(2), viewModel.uiState.value.productos.map { it.id })

        viewModel.onQueryChange(" ")
        assertEquals(2, viewModel.uiState.value.productos.size)
    }

    @Test
    fun eliminar_conConfirmacion() {
        val viewModel = crearViewModel()
        coJustRun { repository.eliminarProducto(cobertura) }

        viewModel.onEliminarClick(cobertura)
        viewModel.onConfirmarEliminar()

        coVerify { repository.eliminarProducto(cobertura) }
        assertEquals("Producto \"Cobertura\" eliminado", viewModel.uiState.value.mensaje)
    }

    @Test
    fun eliminarConError_muestraMensaje() {
        val viewModel = crearViewModel()
        coEvery { repository.eliminarProducto(any()) } throws ApiException(0, "Sin conexión")

        viewModel.onEliminarClick(cobertura)
        viewModel.onConfirmarEliminar()

        assertEquals("Sin conexión", viewModel.uiState.value.mensaje)
    }

    @Test
    fun cancelar_noElimina() {
        val viewModel = crearViewModel()

        viewModel.onEliminarClick(cobertura)
        viewModel.onCancelarEliminar()
        viewModel.onConfirmarEliminar()

        coVerify(exactly = 0) { repository.eliminarProducto(any()) }
    }

    @Test
    fun errorAlCargar_muestraMensaje() {
        every { repository.productos } returns flow { throw ApiException(0, "Sin conexión") }

        val viewModel = AdminProductosViewModel(repository)
        assertEquals("Sin conexión", viewModel.uiState.value.mensaje)

        viewModel.onMensajeMostrado()
        assertNull(viewModel.uiState.value.mensaje)
    }
}
