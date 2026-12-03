package com.mastermartini.ui.admin

import androidx.lifecycle.SavedStateHandle
import com.mastermartini.data.model.Roles
import com.mastermartini.data.model.Usuario
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.UsuarioRepository
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import com.mastermartini.ui.navigation.AdminUsuarioFormDestination
import io.mockk.coEvery
import io.mockk.coJustRun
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

class AdminUsuarioFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<UsuarioRepository>()

    private fun crearViewModel(usuarioId: Int = AdminUsuarioFormDestination.NUEVO) = AdminUsuarioFormViewModel(
        SavedStateHandle(mapOf(AdminUsuarioFormDestination.ARG_USUARIO_ID to usuarioId)),
        repository,
    )

    private fun AdminUsuarioFormViewModel.llenar(password: String = "clave123") {
        onNombreChange("Ana")
        onApellidoChange("Pérez")
        onUsernameChange("anaperez")
        onEmailChange("ANA@mail.cl")
        onPasswordChange(password)
        onFechaNacimientoChange(LocalDate.of(1990, 3, 15))
    }

    private fun correoYUsuarioLibres() {
        coEvery { repository.emailEnUso(any(), any()) } returns false
        coEvery { repository.usernameEnUso(any(), any()) } returns false
    }

    @Test
    fun nuevo_formularioVacio_muestraErrores() {
        val viewModel = crearViewModel()

        viewModel.onGuardarClick()

        val estado = viewModel.uiState.value
        assertTrue(estado.esNuevo)
        assertNotNull(estado.nombreError)
        assertNotNull(estado.passwordError)
        assertNotNull(estado.fechaNacimientoError)
    }

    @Test
    fun nuevo_datosValidos_creaUsuarioConRol() {
        val creado = slot<Usuario>()
        correoYUsuarioLibres()
        coEvery { repository.crearUsuario(capture(creado)) } returns Datos.usuario()
        val viewModel = crearViewModel()
        viewModel.llenar()
        viewModel.onRolChange(Roles.ADMIN)

        viewModel.onGuardarClick()

        assertTrue(viewModel.uiState.value.guardado)
        assertEquals("ana@mail.cl", creado.captured.email)
        assertEquals(Roles.ADMIN, creado.captured.role)
        assertEquals("15/03/1990", creado.captured.fechaNacimiento)
    }

    @Test
    fun nuevo_correoOcupado_noGuarda() {
        coEvery { repository.emailEnUso(any(), null) } returns true
        coEvery { repository.usernameEnUso(any(), null) } returns false
        val viewModel = crearViewModel()
        viewModel.llenar()

        viewModel.onGuardarClick()

        assertEquals("Este correo ya está registrado", viewModel.uiState.value.emailError)
        assertFalse(viewModel.uiState.value.guardado)
    }

    @Test
    fun nuevo_errorDelServidor_muestraMensaje() {
        correoYUsuarioLibres()
        coEvery { repository.crearUsuario(any()) } throws ApiException(500, "Error del servidor")
        val viewModel = crearViewModel()
        viewModel.llenar()

        viewModel.onGuardarClick()

        assertEquals("Error del servidor", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isSaving)
    }

    @Test
    fun editar_cargaDatosYNoPermiteCambiarSuPropioRol() {
        coEvery { repository.obtenerPorId(1) } returns Datos.usuario(id = 1, role = Roles.ADMIN)
        coEvery { repository.obtenerUsuarioActual() } returns Datos.usuario(id = 1, role = Roles.ADMIN)

        val viewModel = crearViewModel(1)
        viewModel.onRolChange(Roles.USUARIO)

        val estado = viewModel.uiState.value
        assertFalse(estado.esNuevo)
        assertTrue(estado.esUsuarioActual)
        assertEquals("Ana", estado.nombre)
        assertEquals(LocalDate.of(1990, 3, 15), estado.fechaNacimiento)
        assertEquals(Roles.ADMIN, estado.rol)
    }

    @Test
    fun editar_sinCambiarContrasena_actualizaManteniendola() {
        val original = Datos.usuario(id = 2).copy(password = "")
        val actualizado = slot<Usuario>()
        coEvery { repository.obtenerPorId(2) } returns original
        coEvery { repository.obtenerUsuarioActual() } returns Datos.usuario(id = 1)
        coEvery { repository.emailEnUso(any(), 2) } returns false
        coEvery { repository.usernameEnUso(any(), 2) } returns false
        coJustRun { repository.actualizarUsuario(capture(actualizado)) }
        val viewModel = crearViewModel(2)
        viewModel.onNombreChange("Anita")

        viewModel.onGuardarClick()

        assertTrue(viewModel.uiState.value.guardado)
        assertEquals("Anita", actualizado.captured.nombre)
        assertEquals("", actualizado.captured.password)
        assertEquals(2, actualizado.captured.id)
    }

    @Test
    fun editar_usuarioInexistente() {
        coEvery { repository.obtenerPorId(9) } returns null
        coEvery { repository.obtenerUsuarioActual() } returns Datos.usuario()

        val viewModel = crearViewModel(9)

        assertEquals("No se encontró el usuario", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun editar_errorAlCargar() {
        coEvery { repository.obtenerPorId(9) } throws ApiException(0, "Sin conexión")

        val viewModel = crearViewModel(9)

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun editar_fechaConFormatoInvalido_quedaVacia() {
        coEvery { repository.obtenerPorId(2) } returns Datos.usuario(id = 2).copy(fechaNacimiento = "1990-03-15")
        coEvery { repository.obtenerUsuarioActual() } returns null

        val viewModel = crearViewModel(2)

        assertNull(viewModel.uiState.value.fechaNacimiento)
        assertFalse(viewModel.uiState.value.esUsuarioActual)
    }
}
