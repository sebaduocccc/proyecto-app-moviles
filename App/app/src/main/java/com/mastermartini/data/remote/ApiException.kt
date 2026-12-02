package com.mastermartini.data.remote

import com.google.gson.Gson
import com.mastermartini.data.remote.dto.ErrorResponseDto
import retrofit2.HttpException
import java.io.IOException

class ApiException(val codigo: Int, mensaje: String) : Exception(mensaje)

const val SIN_CONEXION = 0

suspend fun <T> llamarApi(bloque: suspend () -> T): T =
    try {
        bloque()
    } catch (e: HttpException) {
        throw ApiException(e.code(), leerMensaje(e))
    } catch (e: IOException) {
        throw ApiException(SIN_CONEXION, "No se pudo conectar con el servidor. Revisa tu conexión e inténtalo de nuevo.")
    }

fun Throwable.mensajeUsuario(porDefecto: String): String =
    (this as? ApiException)?.message ?: porDefecto

private fun leerMensaje(e: HttpException): String {
    val mensaje = try {
        val cuerpo = e.response()?.errorBody()?.string()
        Gson().fromJson(cuerpo, ErrorResponseDto::class.java)?.mensaje
    } catch (ignorada: Exception) {
        null
    }
    return mensaje ?: "Ocurrió un error en el servidor (${e.code()})"
}
