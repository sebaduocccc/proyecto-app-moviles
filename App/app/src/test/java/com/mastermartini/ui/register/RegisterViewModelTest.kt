package com.mastermartini.ui.register

import com.mastermartini.data.model.Usuario
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.UsuarioRepository
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<UsuarioRepository>()
    private val viewModel = RegisterViewModel(repository)

    private fun llenarFormulario() {
        viewModel.onNombreChange("Ana")
        viewModel.onApellidoChange("Pérez")
        viewModel.onUsernameChange("anaperez")
        viewModel.onEmailChange(" Ana@Mail.cl ")
        viewModel.onPasswordChange("clave123")
        viewModel.onFechaNacimientoChange(LocalDate.of(1990, 3, 15))
    }

    @Test
    fun formularioVacio_muestraUnErrorPorCampo() {
        viewModel.onRegisterClick()

        val estado = viewModel.uiState.value
        assertNotNull(estado.nombreError)
        assertNotNull(estado.apellidoError)
        assertNotNull(estado.usernameError)
        assertNotNull(estado.emailError)
        assertNotNull(estado.passwordError)
        assertNotNull(estado.fechaNacimientoError)
        coVerify(exactly = 0) { repository.registrar(any()) }
    }

    @Test
    fun datosValidos_registraConCorreoEnMinusculasYFechaFormateada() {
        val enviado = slot<Usuario>()
        coEvery { repository.existeEmail(any()) } returns false
        coEvery { repository.existeUsername(any()) } returns false
        coEvery { repository.registrar(capture(enviado)) } returns Datos.usuario()
        llenarFormulario()

        viewModel.onRegisterClick()

        assertTrue(viewModel.uiState.value.registroExitoso)
        assertEquals("ana@mail.cl", enviado.captured.email)
        assertEquals("15/03/1990", enviado.captured.fechaNacimiento)
    }

    @Test
    fun correoYUsuarioOcupados_muestraErroresSinRegistrar() {
        coEvery { repository.existeEmail(any()) } returns true
        coEvery { repository.existeUsername(any()) } returns true
        llenarFormulario()

        viewModel.onRegisterClick()

        val estado = viewModel.uiState.value
        assertEquals("Este correo ya está registrado", estado.emailError)
        assertEquals("Este usuario ya existe", estado.usernameError)
        assertFalse(estado.registroExitoso)
        coVerify(exactly = 0) { repository.registrar(any()) }
    }

    @Test
    fun errorDelServidor_muestraMensaje() {
        coEvery { repository.existeEmail(any()) } throws ApiException(500, "Error del servidor")
        llenarFormulario()

        viewModel.onRegisterClick()

        assertEquals("Error del servidor", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun onRegisterHandled_reiniciaElFormulario() {
        llenarFormulario()

        viewModel.onRegisterHandled()

        assertEquals(RegisterUiState(), viewModel.uiState.value)
        assertNull(viewModel.uiState.value.fechaNacimiento)
    }
}
