package com.mastermartini.ui.mundo

import com.mastermartini.data.model.RecetaMundo
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.RecetaMundoRepository
import com.mastermartini.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class MundoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<RecetaMundoRepository>()

    private val postres = listOf(
        RecetaMundo("1", "Alfajores", "https://img/1.jpg", "Argentina"),
        RecetaMundo("2", "Apple Frangipan Tart", "https://img/2.jpg", "British"),
        RecetaMundo("3", "Brownies", null, null),
    )

    @Test
    fun alIniciar_cargaLosPostres() {
        coEvery { repository.getPostres() } returns postres

        val viewModel = MundoViewModel(repository)

        assertEquals(postres, viewModel.uiState.value.recetas)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun buscar_porNombreOPais() {
        coEvery { repository.getPostres() } returns postres
        val viewModel = MundoViewModel(repository)

        viewModel.onQueryChange("argentina")
        assertEquals(listOf("1"), viewModel.uiState.value.recetas.map { it.id })

        viewModel.onQueryChange("brown")
        assertEquals(listOf("3"), viewModel.uiState.value.recetas.map { it.id })
    }

    @Test
    fun errorAlCargar_muestraMensajeYReintentarFunciona() {
        coEvery { repository.getPostres() } throws ApiException(0, "Sin conexión")
        val viewModel = MundoViewModel(repository)
        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)

        coEvery { repository.getPostres() } returns postres
        viewModel.cargar()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(3, viewModel.uiState.value.recetas.size)
    }
}
