package com.mastermartini.data.repository

import com.mastermartini.data.model.Paso
import com.mastermartini.data.model.Receta
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.remote.api.RecetaApi
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.errorHttp
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class RemoteRecetaRepositoryTest {

    private val api = mockk<RecetaApi>()
    private val archivos = mockk<ArchivoRepository>()
    private val repository = RemoteRecetaRepository(api, archivos)

    @Test
    fun recetas_cargaLaListaDelServidor() = runTest {
        val lista = listOf(Datos.receta(1), Datos.receta(2))
        coEvery { api.listar() } returns lista

        assertEquals(lista, repository.recetas.first())
    }

    @Test
    fun getReceta_404_devuelveNull() = runTest {
        coEvery { api.obtener(9) } throws errorHttp(404, "No existe la receta con id 9")

        assertNull(repository.getReceta(9))
    }

    @Test(expected = ApiException::class)
    fun getReceta_sinConexion_lanzaError() = runTest {
        coEvery { api.obtener(1) } throws IOException()

        repository.getReceta(1)
    }

    @Test
    fun getRecetas_respetaElOrdenPedido() = runTest {
        coEvery { api.listar("3,1") } returns listOf(Datos.receta(1), Datos.receta(3))

        assertEquals(listOf(3, 1), repository.getRecetas(listOf(3, 1)).map { it.id })
    }

    @Test
    fun getRecetas_sinIds_noLlamaAlServidor() = runTest {
        assertTrue(repository.getRecetas(emptyList()).isEmpty())
        coVerify(exactly = 0) { api.listar(any()) }
    }

    @Test
    fun crearReceta_subeLasImagenesLocalesAntesDeGuardar() = runTest {
        val enviada = slot<Receta>()
        val receta = Datos.receta(imageUri = "content://portada").copy(
            pasos = listOf(Paso("Mezclar", "content://paso"), Paso("Hornear", "http://ya-subida"))
        )
        coEvery { archivos.subir("content://portada", CARPETA_IMAGENES, any()) } returns "http://bucket/portada.jpg"
        coEvery { archivos.subir("content://paso", CARPETA_IMAGENES, any()) } returns "http://bucket/paso.jpg"
        coEvery { api.crear(capture(enviada)) } returns receta
        coEvery { api.listar() } returns listOf(receta)

        repository.crearReceta(receta)

        assertEquals("http://bucket/portada.jpg", enviada.captured.imageUri)
        assertEquals(listOf("http://bucket/paso.jpg", "http://ya-subida"), enviada.captured.pasos.map { it.imageUri })
    }

    @Test
    fun actualizarYEliminar_aunqueFalleRefrescarLaLista() = runTest {
        val receta = Datos.receta(4)
        coEvery { api.actualizar(4, receta) } returns receta
        coJustRun { api.eliminar(4) }
        coEvery { api.listar() } throws IOException()

        repository.actualizarReceta(receta)
        repository.eliminarReceta(receta)

        coVerify { api.actualizar(4, receta) }
        coVerify { api.eliminar(4) }
    }
}
