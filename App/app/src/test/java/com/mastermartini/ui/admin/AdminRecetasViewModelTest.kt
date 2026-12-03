package com.mastermartini.ui.admin

import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.RecetaRepository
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

class AdminRecetasViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<RecetaRepository>()
    private val chocolate = Datos.receta(1, "Pastel Chocolate")
    private val donuts = Datos.receta(2, "Donuts")

    private fun crearViewModel(): AdminRecetasViewModel {
        every { repository.recetas } returns flowOf(listOf(chocolate, donuts))
        return AdminRecetasViewModel(repository)
    }

    @Test
    fun buscar_porTituloOAutor() {
        val viewModel = crearViewModel()

        viewModel.onQueryChange("donuts")
        assertEquals(listOf(2), viewModel.uiState.value.recetas.map { it.id })

        viewModel.onQueryChange("master")
        assertEquals(2, viewModel.uiState.value.recetas.size)

        viewModel.onQueryChange("")
        assertEquals(2, viewModel.uiState.value.recetas.size)
    }

    @Test
    fun eliminar_conConfirmacion() {
        val viewModel = crearViewModel()
        coJustRun { repository.eliminarReceta(donuts) }

        viewModel.onEliminarClick(donuts)
        viewModel.onConfirmarEliminar()

        coVerify { repository.eliminarReceta(donuts) }
        assertEquals("Receta \"Donuts\" eliminada", viewModel.uiState.value.mensaje)
    }

    @Test
    fun eliminarConError_muestraMensaje() {
        val viewModel = crearViewModel()
        coEvery { repository.eliminarReceta(any()) } throws ApiException(0, "Sin conexión")

        viewModel.onEliminarClick(donuts)
        viewModel.onConfirmarEliminar()

        assertEquals("Sin conexión", viewModel.uiState.value.mensaje)
    }

    @Test
    fun cancelar_noElimina() {
        val viewModel = crearViewModel()

        viewModel.onEliminarClick(donuts)
        viewModel.onCancelarEliminar()
        viewModel.onConfirmarEliminar()

        coVerify(exactly = 0) { repository.eliminarReceta(any()) }
    }

    @Test
    fun errorAlCargar_muestraMensaje() {
        every { repository.recetas } returns flow { throw ApiException(0, "Sin conexión") }

        val viewModel = AdminRecetasViewModel(repository)
        assertEquals("Sin conexión", viewModel.uiState.value.mensaje)

        viewModel.onMensajeMostrado()
        assertNull(viewModel.uiState.value.mensaje)
    }
}
