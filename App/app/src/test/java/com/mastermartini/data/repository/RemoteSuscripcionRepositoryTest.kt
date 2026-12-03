package com.mastermartini.data.repository

import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.remote.api.SuscripcionApi
import com.mastermartini.data.remote.dto.SuscripcionRequestDto
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.errorHttp
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteSuscripcionRepositoryTest {

    private val api = mockk<SuscripcionApi>()
    private val repository = RemoteSuscripcionRepository(api)

    @Test
    fun getPlanes() = runTest {
        coEvery { api.planes() } returns Datos.planes

        assertEquals(Datos.planes, repository.getPlanes())
    }

    @Test
    fun usuarioSinSuscripcion_404_noEsPro() = runTest {
        coEvery { api.obtenerPorUsuario(3) } throws errorHttp(404, "El usuario 3 no tiene suscripción")

        assertNull(repository.getSuscripcion(3))
        assertFalse(repository.esPro(3))
    }

    @Test
    fun suscripcionActiva_esPro_cancelada_no() = runTest {
        coEvery { api.obtenerPorUsuario(2) } returns Datos.suscripcion(usuarioId = 2, activa = true)
        assertTrue(repository.esPro(2))

        coEvery { api.obtenerPorUsuario(2) } returns Datos.suscripcion(usuarioId = 2, activa = false)
        assertFalse(repository.esPro(2))
    }

    @Test(expected = ApiException::class)
    fun otrosErrores_seInforman() = runTest {
        coEvery { api.obtenerPorUsuario(any()) } throws errorHttp(500)

        repository.getSuscripcion(1)
    }

    @Test
    fun suscribirYCancelar() = runTest {
        coEvery { api.suscribir(SuscripcionRequestDto(1, "ANUAL")) } returns Datos.suscripcion(id = 9)
        coEvery { api.cancelar(9) } returns Datos.suscripcion(id = 9, activa = false)

        assertEquals(9, repository.suscribir(1, "ANUAL").id)
        assertFalse(repository.cancelar(9).activa)
    }
}
