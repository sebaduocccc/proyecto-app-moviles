package com.mastermartini.ui.admin

import com.mastermartini.data.model.Usuario
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.UsuarioRepository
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

class AdminUsuariosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<UsuarioRepository>()

    private val admin = Datos.usuario(id = 1, username = "admin")
    private val vicente = Datos.usuario(id = 2, username = "vixo01").copy(nombre = "Vicente", email = "vicente@gmail.com")

    private fun crearViewModel(usuarios: List<Usuario> = listOf(admin, vicente)): AdminUsuariosViewModel {
        coEvery { repository.obtenerUsuarioActual() } returns admin
        every { repository.usuarios } returns flowOf(usuarios)
        return AdminUsuariosViewModel(repository)
    }

    @Test
    fun alIniciar_cargaUsuariosYSesion() {
        val viewModel = crearViewModel()

        assertEquals(2, viewModel.uiState.value.usuarios.size)
        assertEquals(1, viewModel.uiState.value.usuarioActualId)
    }

    @Test
    fun buscar_porNombreUsuarioOCorreo() {
        val viewModel = crearViewModel()

        viewModel.onQueryChange("vicente")
        assertEquals(listOf(2), viewModel.uiState.value.usuarios.map { it.id })

        viewModel.onQueryChange("ADMIN")
        assertEquals(listOf(1), viewModel.uiState.value.usuarios.map { it.id })

        viewModel.onQueryChange("gmail.com")
        assertEquals(listOf(2), viewModel.uiState.value.usuarios.map { it.id })

        viewModel.onQueryChange("  ")
        assertEquals(2, viewModel.uiState.value.usuarios.size)
    }

    @Test
    fun noPuedeEliminarSuPropiaCuenta() {
        val viewModel = crearViewModel()

        viewModel.onEliminarClick(admin)

        assertNull(viewModel.uiState.value.usuarioAEliminar)
        assertEquals("No puedes eliminar tu propia cuenta", viewModel.uiState.value.mensaje)
    }

    @Test
    fun eliminarOtroUsuario_pideConfirmacionYElimina() {
        val viewModel = crearViewModel()
        coJustRun { repository.eliminarUsuario(vicente) }

        viewModel.onEliminarClick(vicente)
        assertEquals(vicente, viewModel.uiState.value.usuarioAEliminar)

        viewModel.onConfirmarEliminar()

        coVerify { repository.eliminarUsuario(vicente) }
        assertNull(viewModel.uiState.value.usuarioAEliminar)
        assertEquals("Usuario @vixo01 eliminado", viewModel.uiState.value.mensaje)
    }

    @Test
    fun eliminarConError_muestraMensaje() {
        val viewModel = crearViewModel()
        coEvery { repository.eliminarUsuario(any()) } throws ApiException(404, "No existe el usuario")

        viewModel.onEliminarClick(vicente)
        viewModel.onConfirmarEliminar()

        assertEquals("No existe el usuario", viewModel.uiState.value.mensaje)
    }

    @Test
    fun cancelarEliminar_yConfirmarSinSeleccion_noEliminaNada() {
        val viewModel = crearViewModel()

        viewModel.onEliminarClick(vicente)
        viewModel.onCancelarEliminar()
        viewModel.onConfirmarEliminar()

        assertNull(viewModel.uiState.value.usuarioAEliminar)
        coVerify(exactly = 0) { repository.eliminarUsuario(any()) }
    }

    @Test
    fun errores_alCargar_seMuestranYSeLimpian() {
        coEvery { repository.obtenerUsuarioActual() } throws ApiException(0, "Sin sesión")
        every { repository.usuarios } returns flow { throw ApiException(0, "Sin conexión") }

        val viewModel = AdminUsuariosViewModel(repository)
        assertEquals("Sin conexión", viewModel.uiState.value.mensaje)

        viewModel.onMensajeMostrado()
        assertNull(viewModel.uiState.value.mensaje)
    }
}
