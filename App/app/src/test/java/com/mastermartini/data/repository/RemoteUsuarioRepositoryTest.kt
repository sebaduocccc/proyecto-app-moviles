package com.mastermartini.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.remote.api.UsuarioApi
import com.mastermartini.data.remote.dto.DisponibilidadDto
import com.mastermartini.data.remote.dto.LoginRequestDto
import com.mastermartini.data.remote.dto.UsuarioRequestDto
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.errorHttp
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteUsuarioRepositoryTest {

    private val api = mockk<UsuarioApi>()
    private val archivos = mockk<ArchivoRepository>()

    // La sesión se guarda en SharedPreferences; en la prueba se reemplaza por un mock.
    private val editor = mockk<SharedPreferences.Editor>(relaxed = true)
    private val preferencias = mockk<SharedPreferences> {
        every { edit() } returns editor
        every { getInt("usuario_id", -1) } returns -1
        every { getBoolean("es_invitado", false) } returns false
    }
    private val context = mockk<Context> {
        every { getSharedPreferences("sesion_usuario", any()) } returns preferencias
    }

    private val repository = RemoteUsuarioRepository(context, api, archivos)

    private fun conSesion(usuarioId: Int) {
        every { preferencias.getInt("usuario_id", -1) } returns usuarioId
    }

    @Test
    fun login_correcto_guardaLaSesion() = runTest {
        coEvery { api.login(LoginRequestDto("ana@mail.cl", "clave123")) } returns Datos.usuarioDto(id = 4)

        val usuario = repository.login(" ana@mail.cl ", "clave123")

        assertEquals(4, usuario?.id)
        verify { editor.putInt("usuario_id", 4) }
        verify { editor.remove("es_invitado") }
    }

    @Test
    fun login_incorrecto_401_devuelveNull() = runTest {
        coEvery { api.login(any()) } throws errorHttp(401, "Correo o contraseña incorrectos")

        assertNull(repository.login("ana@mail.cl", "otra"))
    }

    @Test(expected = ApiException::class)
    fun login_errorDelServidor_seInforma() = runTest {
        coEvery { api.login(any()) } throws errorHttp(500)

        repository.login("ana@mail.cl", "clave123")
    }

    @Test
    fun sinSesion_noHayUsuarioActual() = runTest {
        assertNull(repository.usuarioActualId())
        assertNull(repository.obtenerUsuarioActual())
        coVerify(exactly = 0) { api.obtener(any()) }
    }

    @Test
    fun conSesion_obtieneElUsuarioActual() = runTest {
        conSesion(4)
        coEvery { api.obtener(4) } returns Datos.usuarioDto(id = 4)

        assertEquals(4, repository.usuarioActualId())
        assertEquals(4, repository.obtenerUsuarioActual()?.id)
    }

    @Test
    fun obtenerPorId_404_devuelveNull() = runTest {
        coEvery { api.obtener(9) } throws errorHttp(404, "No existe")

        assertNull(repository.obtenerPorId(9))
    }

    @Test
    fun disponibilidadDeCorreoYUsuario() = runTest {
        coEvery { api.disponibilidad(email = "ana@mail.cl", excluirId = null) } returns DisponibilidadDto(false, true)
        coEvery { api.disponibilidad(username = "anaperez", excluirId = 2) } returns DisponibilidadDto(true, true)

        assertTrue(repository.existeEmail(" ana@mail.cl "))
        assertFalse(repository.usernameEnUso("anaperez", 2))
    }

    @Test
    fun existeUsername() = runTest {
        coEvery { api.disponibilidad(username = "anaperez", excluirId = null) } returns DisponibilidadDto(true, false)

        assertTrue(repository.existeUsername("anaperez"))
    }

    @Test
    fun registrar_creaSubeLaFotoYGuardaLaSesion() = runTest {
        val enviado = slot<UsuarioRequestDto>()
        coEvery { archivos.subir("content://foto", CARPETA_IMAGENES, any()) } returns "http://bucket/foto.jpg"
        coEvery { api.crear(capture(enviado)) } returns Datos.usuarioDto(id = 7)
        coEvery { api.listar() } returns listOf(Datos.usuarioDto(id = 7))

        val registrado = repository.registrar(Datos.usuario().copy(password = "clave123", imageUri = "content://foto"))

        assertEquals(7, registrado.id)
        assertEquals("http://bucket/foto.jpg", enviado.captured.imageUri)
        verify { editor.putInt("usuario_id", 7) }
    }

    @Test
    fun actualizarYEliminarUsuario() = runTest {
        val usuario = Datos.usuario(id = 3)
        coEvery { api.actualizar(3, any()) } returns Datos.usuarioDto(id = 3)
        coJustRun { api.eliminar(3) }
        coEvery { api.listar() } throws errorHttp(500)

        repository.actualizarUsuario(usuario)
        repository.eliminarUsuario(usuario)

        coVerify { api.actualizar(3, any()) }
        coVerify { api.eliminar(3) }
    }

    @Test
    fun usuarios_cargaLaLista() = runTest {
        coEvery { api.listar() } returns listOf(Datos.usuarioDto(1), Datos.usuarioDto(2))

        assertEquals(listOf(1, 2), repository.usuarios.first().map { it.id })
    }

    @Test
    fun actualizarPerfil_limpiaLosDatosDelUsuarioActual() = runTest {
        val enviado = slot<UsuarioRequestDto>()
        conSesion(4)
        coEvery { api.obtener(4) } returns Datos.usuarioDto(id = 4)
        coEvery { api.actualizar(4, capture(enviado)) } returns Datos.usuarioDto(id = 4)
        coEvery { api.listar() } returns emptyList()

        repository.actualizarPerfil(" Anita ", " Pérez ", "@anita", null)

        assertEquals("Anita", enviado.captured.nombre)
        assertEquals("anita", enviado.captured.username)
        assertNull(enviado.captured.password)
    }

    @Test(expected = IllegalStateException::class)
    fun actualizarPerfil_sinSesion_falla() = runTest {
        repository.actualizarPerfil("Ana", "Pérez", "ana", null)
    }

    @Test
    fun invitadoYCerrarSesion() = runTest {
        every { preferencias.getBoolean("es_invitado", false) } returns true

        repository.entrarComoInvitado()
        assertTrue(repository.esInvitado())
        repository.cerrarSesion()

        verify { editor.putBoolean("es_invitado", true) }
        verify(atLeast = 2) { editor.remove("usuario_id") }
    }
}
