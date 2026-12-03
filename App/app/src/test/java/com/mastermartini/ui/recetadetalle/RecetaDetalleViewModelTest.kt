package com.mastermartini.ui.recetadetalle

import androidx.lifecycle.SavedStateHandle
import com.mastermartini.data.model.Roles
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.RecetaRepository
import com.mastermartini.data.repository.SuscripcionRepository
import com.mastermartini.data.repository.UsuarioRepository
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import com.mastermartini.ui.navigation.RecetaDetalleDestination
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RecetaDetalleViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val recetaRepository = mockk<RecetaRepository>()
    private val usuarioRepository = mockk<UsuarioRepository>()
    private val suscripcionRepository = mockk<SuscripcionRepository>()

    private val viewModel = RecetaDetalleViewModel(
        SavedStateHandle(mapOf(RecetaDetalleDestination.ARG_RECETA_ID to 1)),
        recetaRepository,
        usuarioRepository,
        suscripcionRepository,
    )

    @Test
    fun recetaNormal_seMuestraCompletaSinRevisarSuscripcion() {
        coEvery { recetaRepository.getReceta(1) } returns Datos.receta(esPro = false)

        viewModel.cargar()

        assertFalse(viewModel.uiState.value.bloqueada)
        assertFalse(viewModel.uiState.value.isLoading)
        coVerify(exactly = 0) { suscripcionRepository.esPro(any()) }
    }

    @Test
    fun recetaPro_invitado_quedaBloqueada() {
        coEvery { recetaRepository.getReceta(1) } returns Datos.receta(esPro = true)
        coEvery { usuarioRepository.obtenerUsuarioActual() } returns null

        viewModel.cargar()

        assertTrue(viewModel.uiState.value.bloqueada)
    }

    @Test
    fun recetaPro_usuarioSinSuscripcion_quedaBloqueada() {
        coEvery { recetaRepository.getReceta(1) } returns Datos.receta(esPro = true)
        coEvery { usuarioRepository.obtenerUsuarioActual() } returns Datos.usuario(id = 3)
        coEvery { suscripcionRepository.esPro(3) } returns false

        viewModel.cargar()

        assertTrue(viewModel.uiState.value.bloqueada)
    }

    @Test
    fun recetaPro_usuarioPro_seMuestraCompleta() {
        coEvery { recetaRepository.getReceta(1) } returns Datos.receta(esPro = true)
        coEvery { usuarioRepository.obtenerUsuarioActual() } returns Datos.usuario(id = 2)
        coEvery { suscripcionRepository.esPro(2) } returns true

        viewModel.cargar()

        assertFalse(viewModel.uiState.value.bloqueada)
    }

    @Test
    fun recetaPro_admin_seMuestraCompletaSinSuscripcion() {
        coEvery { recetaRepository.getReceta(1) } returns Datos.receta(esPro = true)
        coEvery { usuarioRepository.obtenerUsuarioActual() } returns Datos.usuario(role = Roles.ADMIN)

        viewModel.cargar()

        assertFalse(viewModel.uiState.value.bloqueada)
        coVerify(exactly = 0) { suscripcionRepository.esPro(any()) }
    }

    @Test
    fun recetaInexistente() {
        coEvery { recetaRepository.getReceta(1) } returns null

        viewModel.cargar()

        assertNull(viewModel.uiState.value.receta)
        assertFalse(viewModel.uiState.value.bloqueada)
    }

    @Test
    fun errorDeConexion_muestraMensaje() {
        coEvery { recetaRepository.getReceta(1) } throws ApiException(0, "Sin conexión")

        viewModel.cargar()

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
    }
}
