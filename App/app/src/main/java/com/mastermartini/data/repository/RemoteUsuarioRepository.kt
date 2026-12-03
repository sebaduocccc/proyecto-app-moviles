package com.mastermartini.data.repository

import android.content.Context
import androidx.core.content.edit
import com.mastermartini.data.model.Usuario
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.remote.api.UsuarioApi
import com.mastermartini.data.remote.dto.LoginRequestDto
import com.mastermartini.data.remote.dto.aModelo
import com.mastermartini.data.remote.dto.aRequest
import com.mastermartini.data.remote.llamarApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow

class RemoteUsuarioRepository(
    context: Context,
    private val api: UsuarioApi,
    private val archivos: ArchivoRepository,
) : UsuarioRepository {

    private val preferences = context.getSharedPreferences("sesion_usuario", Context.MODE_PRIVATE)

    private val cache = MutableStateFlow<List<Usuario>?>(null)

    override val usuarios: Flow<List<Usuario>> = flow {
        refrescar()
        emitAll(cache.filterNotNull())
    }

    override suspend fun login(email: String, password: String): Usuario? =
        try {
            val usuario = llamarApi { api.login(LoginRequestDto(email.trim(), password)) }.aModelo()
            guardarUsuarioActual(usuario.id)
            usuario
        } catch (e: ApiException) {
            if (e.codigo == 401) null else throw e
        }

    override suspend fun existeEmail(email: String): Boolean = emailEnUso(email)

    override suspend fun existeUsername(username: String): Boolean = usernameEnUso(username)

    override suspend fun registrar(usuario: Usuario): Usuario {
        val registrado = crearUsuario(usuario)
        guardarUsuarioActual(registrado.id)
        return registrado
    }

    override suspend fun guardarUsuarioActual(usuarioId: Int) {
        preferences.edit {
            putInt("usuario_id", usuarioId)
            remove("es_invitado")
        }
    }

    override suspend fun obtenerUsuarioActual(): Usuario? {
        val usuarioId = usuarioActualId() ?: return null
        return obtenerPorId(usuarioId)
    }

    override suspend fun usuarioActualId(): Int? =
        preferences.getInt("usuario_id", -1).takeIf { it != -1 }

    override suspend fun cerrarSesion() {
        preferences.edit {
            remove("usuario_id")
            remove("es_invitado")
        }
    }

    override suspend fun obtenerPorId(id: Int): Usuario? =
        try {
            llamarApi { api.obtener(id) }.aModelo()
        } catch (e: ApiException) {
            if (e.codigo == 404) null else throw e
        }

    override suspend fun emailEnUso(email: String, excluirId: Int?): Boolean =
        !llamarApi { api.disponibilidad(email = email.trim(), excluirId = excluirId) }.emailDisponible

    override suspend fun usernameEnUso(username: String, excluirId: Int?): Boolean =
        !llamarApi { api.disponibilidad(username = username.trim(), excluirId = excluirId) }.usernameDisponible

    override suspend fun crearUsuario(usuario: Usuario): Usuario {
        val nuevo = usuario.copy(imageUri = archivos.subirSiEsLocal(usuario.imageUri, CARPETA_IMAGENES))
        val creado = llamarApi { api.crear(nuevo.aRequest()) }.aModelo()
        refrescarSinFallar()
        return creado
    }

    override suspend fun actualizarUsuario(usuario: Usuario) {
        val nuevo = usuario.copy(imageUri = archivos.subirSiEsLocal(usuario.imageUri, CARPETA_IMAGENES))
        llamarApi { api.actualizar(usuario.id, nuevo.aRequest()) }
        refrescarSinFallar()
    }

    override suspend fun eliminarUsuario(usuario: Usuario) {
        llamarApi { api.eliminar(usuario.id) }
        refrescarSinFallar()
    }

    override suspend fun actualizarPerfil(
        nombre: String,
        apellido: String,
        username: String,
        imageUri: String?
    ): Usuario {
        val actual = obtenerUsuarioActual()
            ?: throw IllegalStateException("No hay un usuario autenticado")

        val actualizado = actual.copy(
            nombre = nombre.trim(),
            apellido = apellido.trim(),
            username = username.trim().removePrefix("@"),
            imageUri = archivos.subirSiEsLocal(imageUri, CARPETA_IMAGENES),
        )
        val guardado = llamarApi { api.actualizar(actual.id, actualizado.aRequest()) }.aModelo()
        refrescarSinFallar()
        return guardado
    }

    override suspend fun entrarComoInvitado() {
        preferences.edit {
            remove("usuario_id")
            putBoolean("es_invitado", true)
        }
    }

    override suspend fun esInvitado(): Boolean =
        preferences.getBoolean("es_invitado", false)

    private suspend fun refrescar() {
        cache.value = llamarApi { api.listar() }.map { it.aModelo() }
    }

    private suspend fun refrescarSinFallar() {
        try {
            refrescar()
        } catch (e: ApiException) {
            return
        }
    }
}
