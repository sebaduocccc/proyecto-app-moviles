package com.mastermartini.data.remote

import com.mastermartini.testutil.errorHttp
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class ApiExceptionTest {

    private suspend fun capturar(bloque: suspend () -> Unit): ApiException =
        try {
            llamarApi { bloque() }
            fail("Se esperaba una ApiException")
            throw IllegalStateException()
        } catch (e: ApiException) {
            e
        }

    @Test
    fun respuestaCorrecta_seDevuelveTalCual() = runTest {
        assertEquals("ok", llamarApi { "ok" })
    }

    @Test
    fun errorHttp_usaElMensajeDelMicroservicio() = runTest {
        val error = capturar { throw errorHttp(409, "El correo ya está en uso") }

        assertEquals(409, error.codigo)
        assertEquals("El correo ya está en uso", error.message)
    }

    @Test
    fun errorHttpSinJson_usaMensajeGenerico() = runTest {
        val error = capturar { throw errorHttp(500) }

        assertEquals(500, error.codigo)
        assertEquals("Ocurrió un error en el servidor (500)", error.message)
    }

    @Test
    fun sinConexion_avisaAlUsuario() = runTest {
        val error = capturar { throw IOException("timeout") }

        assertEquals(SIN_CONEXION, error.codigo)
        assertEquals("No se pudo conectar con el servidor. Revisa tu conexión e inténtalo de nuevo.", error.message)
    }

    @Test
    fun mensajeUsuario_soloMuestraMensajesDeLaApi() {
        assertEquals("Mensaje de la API", ApiException(400, "Mensaje de la API").mensajeUsuario("Por defecto"))
        assertEquals("Por defecto", IllegalStateException("detalle interno").mensajeUsuario("Por defecto"))
    }
}
