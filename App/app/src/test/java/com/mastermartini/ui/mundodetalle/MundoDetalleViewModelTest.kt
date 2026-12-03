package com.mastermartini.ui.mundodetalle

import androidx.lifecycle.SavedStateHandle
import com.mastermartini.data.model.RecetaMundoDetalle
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.RecetaMundoRepository
import com.mastermartini.testutil.MainDispatcherRule
import com.mastermartini.ui.navigation.MundoDetalleDestination
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class MundoDetalleViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<RecetaMundoRepository>()

    private fun crearViewModel() = MundoDetalleViewModel(
        SavedStateHandle(mapOf(MundoDetalleDestination.ARG_ID to "52893")),
        repository,
    )

    @Test
    fun cargaElDetalle() {
        val detalle = RecetaMundoDetalle("52893", "Apple Crumble", null, "British", "Dessert", listOf("1 Apple"), "Bake")
        coEvery { repository.getDetalle("52893") } returns detalle

        val viewModel = crearViewModel()

        assertEquals(detalle, viewModel.uiState.value.receta)
        assertNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun recetaInexistente_muestraNoEncontrada() {
        coEvery { repository.getDetalle(any()) } returns null

        val viewModel = crearViewModel()

        assertEquals("Receta no encontrada", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun errorDeConexion_muestraMensaje() {
        coEvery { repository.getDetalle(any()) } throws ApiException(0, "Sin conexión")

        val viewModel = crearViewModel()

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
    }
}
