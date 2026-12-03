package com.mastermartini.ui.profile

import com.mastermartini.data.model.Roles
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.SuscripcionRepository
import com.mastermartini.data.repository.UsuarioRepository
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<UsuarioRepository>()
    private val suscripciones = mockk<SuscripcionRepository>()
    private val viewModel = ProfileViewModel(repository, suscripciones)

    @Test
    fun invitado_muestraPerfilDeInvitado() {
        coEvery { repository.esInvitado() } returns true

        viewModel.cargarPerfil()

        assertTrue(viewModel.uiState.value.esInvitado)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun usuarioAdminPro_cargaSusDatos() {
        coEvery { repository.esInvitado() } returns false
        coEvery { repository.obtenerUsuarioActual() } returns Datos.usuario(id = 1, role = Roles.ADMIN)
        coEvery { suscripciones.esPro(1) } returns true

        viewModel.cargarPerfil()

        val estado = viewModel.uiState.value
        assertEquals("Ana", estado.name)
        assertEquals("anaperez", estado.username)
        assertTrue(estado.esAdmin)
        assertTrue(estado.esPro)
        assertNull(estado.imageUri)
    }

    @Test
    fun siFallaElServicioDeSuscripciones_igualCargaElPerfil() {
        coEvery { repository.esInvitado() } returns false
        coEvery { repository.obtenerUsuarioActual() } returns Datos.usuario()
        coEvery { suscripciones.esPro(any()) } throws ApiException(0, "Sin conexión")

        viewModel.cargarPerfil()

        assertEquals("Ana", viewModel.uiState.value.name)
        assertFalse(viewModel.uiState.value.esPro)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun sinUsuario_muestraError() {
        coEvery { repository.esInvitado() } returns false
        coEvery { repository.obtenerUsuarioActual() } returns null

        viewModel.cargarPerfil()

        assertEquals("No se encontró el usuario", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun errorDeConexion_muestraMensaje() {
        coEvery { repository.esInvitado() } returns false
        coEvery { repository.obtenerUsuarioActual() } throws ApiException(0, "Sin conexión")

        viewModel.cargarPerfil()

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun guardarPerfil_limpiaEspaciosYArroba() {
        coEvery { repository.actualizarPerfil("Ana", "Pérez", "nueva", null) } returns Datos.usuario()

        viewModel.guardarPerfil(" Ana ", " Pérez ", "@nueva", null)

        assertEquals("nueva", viewModel.uiState.value.username)
        assertFalse(viewModel.uiState.value.isSaving)
        coVerify { repository.actualizarPerfil("Ana", "Pérez", "nueva", null) }
    }

    @Test
    fun guardarPerfil_conError_muestraMensaje() {
        coEvery { repository.actualizarPerfil(any(), any(), any(), any()) } throws ApiException(409, "El usuario ya existe")

        viewModel.guardarPerfil("Ana", "Pérez", "otro", null)

        assertEquals("El usuario ya existe", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun cerrarSesion_reiniciaElEstado() {
        coJustRun { repository.cerrarSesion() }

        viewModel.cerrarSesion()

        coVerify { repository.cerrarSesion() }
        assertEquals(ProfileUiState(), viewModel.uiState.value)
    }
}
