package com.mastermartini.ui.login

import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.remote.SIN_CONEXION
import com.mastermartini.data.repository.UsuarioRepository
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<UsuarioRepository>()
    private val viewModel = LoginViewModel(repository)

    private fun escribirCredenciales(email: String = "ana@mail.cl", password: String = "clave123") {
        viewModel.onEmailChange(email)
        viewModel.onPasswordChange(password)
    }

    @Test
    fun camposVacios_muestraErroresSinLlamarAlServidor() {
        viewModel.onLoginClick()

        val estado = viewModel.uiState.value
        assertNotNull(estado.emailError)
        assertNotNull(estado.passwordError)
        assertEquals(1, estado.intentosFallidos)
        coVerify(exactly = 0) { repository.login(any(), any()) }
    }

    @Test
    fun loginCorrecto_marcaExitoYGuardaUsuario() {
        val usuario = Datos.usuario()
        coEvery { repository.login("ana@mail.cl", "clave123") } returns usuario
        escribirCredenciales()

        viewModel.onLoginClick()

        val estado = viewModel.uiState.value
        assertTrue(estado.loginExitoso)
        assertEquals(usuario, estado.usuarioLogueado)
        assertFalse(estado.isLoading)
    }

    @Test
    fun credencialesIncorrectas_muestraMensajeYSumaIntento() {
        coEvery { repository.login(any(), any()) } returns null
        escribirCredenciales(password = "otra")

        viewModel.onLoginClick()

        val estado = viewModel.uiState.value
        assertFalse(estado.loginExitoso)
        assertEquals("Correo o contraseña incorrectos", estado.errorMessage)
        assertEquals(1, estado.intentosFallidos)
    }

    @Test
    fun sinConexion_muestraMensajeDelServidor() {
        coEvery { repository.login(any(), any()) } throws ApiException(SIN_CONEXION, "Sin conexión")
        escribirCredenciales()

        viewModel.onLoginClick()

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun escribir_limpiaLosErrores() {
        viewModel.onLoginClick()

        escribirCredenciales()

        assertNull(viewModel.uiState.value.emailError)
        assertNull(viewModel.uiState.value.passwordError)
    }

    @Test
    fun entrarComoInvitado() {
        coJustRun { repository.entrarComoInvitado() }

        viewModel.onInvitadoClick()

        assertTrue(viewModel.uiState.value.invitadoExitoso)
        coVerify { repository.entrarComoInvitado() }
    }

    @Test
    fun onLoginHandled_reiniciaElFormulario() {
        escribirCredenciales()

        viewModel.onLoginHandled()

        assertEquals(LoginUiState(), viewModel.uiState.value)
    }
}
