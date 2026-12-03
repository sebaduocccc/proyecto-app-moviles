package com.mastermartini.ui.suscripcion

import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.SuscripcionRepository
import com.mastermartini.data.repository.UsuarioRepository
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SuscripcionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val usuarios = mockk<UsuarioRepository>()
    private val repository = mockk<SuscripcionRepository>()

    private fun crearViewModelConUsuario(suscripcion: com.mastermartini.data.model.Suscripcion? = null): SuscripcionViewModel {
        coEvery { usuarios.usuarioActualId() } returns 1
        coEvery { repository.getPlanes() } returns Datos.planes
        coEvery { repository.getSuscripcion(1) } returns suscripcion
        return SuscripcionViewModel(usuarios, repository)
    }

    @Test
    fun invitado_noCargaPlanes() {
        coEvery { usuarios.usuarioActualId() } returns null

        val viewModel = SuscripcionViewModel(usuarios, repository)

        assertTrue(viewModel.uiState.value.esInvitado)
        coVerify(exactly = 0) { repository.getPlanes() }
    }

    @Test
    fun usuarioSinSuscripcion_veLosPlanes() {
        val viewModel = crearViewModelConUsuario()

        val estado = viewModel.uiState.value
        assertEquals(Datos.planes, estado.planes)
        assertFalse(estado.esPro)
        assertFalse(estado.isLoading)
    }

    @Test
    fun usuarioPro_veSuSuscripcion() {
        val viewModel = crearViewModelConUsuario(Datos.suscripcion(activa = true))

        assertTrue(viewModel.uiState.value.esPro)
    }

    @Test
    fun errorAlCargar_muestraMensaje() {
        coEvery { usuarios.usuarioActualId() } returns 1
        coEvery { repository.getPlanes() } throws ApiException(0, "Sin conexión")

        val viewModel = SuscripcionViewModel(usuarios, repository)

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun suscribirse_loHacePro() {
        val viewModel = crearViewModelConUsuario()
        coEvery { repository.suscribir(1, "ANUAL") } returns Datos.suscripcion(activa = true)

        viewModel.suscribir("ANUAL")

        assertTrue(viewModel.uiState.value.esPro)
        assertEquals("¡Ya eres PRO!", viewModel.uiState.value.mensaje)
        assertFalse(viewModel.uiState.value.procesando)
    }

    @Test
    fun suscribirse_yaEraPro_muestraError() {
        val viewModel = crearViewModelConUsuario()
        coEvery { repository.suscribir(any(), any()) } throws ApiException(409, "El usuario ya tiene una suscripción PRO activa")

        viewModel.suscribir("MENSUAL")

        assertEquals("El usuario ya tiene una suscripción PRO activa", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.esPro)
    }

    @Test
    fun suscribirse_siendoInvitado_noHaceNada() {
        coEvery { usuarios.usuarioActualId() } returns null
        val viewModel = SuscripcionViewModel(usuarios, repository)

        viewModel.suscribir("MENSUAL")

        coVerify(exactly = 0) { repository.suscribir(any(), any()) }
    }

    @Test
    fun cancelar_quitaElPro() {
        val viewModel = crearViewModelConUsuario(Datos.suscripcion(id = 7, activa = true))
        coEvery { repository.cancelar(7) } returns Datos.suscripcion(id = 7, activa = false)

        viewModel.cancelar()

        assertFalse(viewModel.uiState.value.esPro)
        assertEquals("Tu suscripción fue cancelada", viewModel.uiState.value.mensaje)
    }

    @Test
    fun cancelar_conError_muestraMensaje() {
        val viewModel = crearViewModelConUsuario(Datos.suscripcion(id = 7, activa = true))
        coEvery { repository.cancelar(7) } throws ApiException(0, "Sin conexión")

        viewModel.cancelar()

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.esPro)
    }

    @Test
    fun cancelar_sinSuscripcion_noHaceNada() {
        val viewModel = crearViewModelConUsuario()

        viewModel.cancelar()

        coVerify(exactly = 0) { repository.cancelar(any()) }
    }

    @Test
    fun mensajeMostrado_seLimpia() {
        val viewModel = crearViewModelConUsuario()
        coEvery { repository.suscribir(any(), any()) } returns Datos.suscripcion()
        viewModel.suscribir("MENSUAL")

        viewModel.onMensajeMostrado()

        assertNull(viewModel.uiState.value.mensaje)
    }
}
