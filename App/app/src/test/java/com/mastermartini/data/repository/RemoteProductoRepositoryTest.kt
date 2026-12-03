package com.mastermartini.data.repository

import com.mastermartini.data.model.Producto
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.remote.api.ProductoApi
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
import org.junit.Test
import java.io.IOException

class RemoteProductoRepositoryTest {

    private val api = mockk<ProductoApi>()
    private val archivos = mockk<ArchivoRepository>()
    private val repository = RemoteProductoRepository(api, archivos)

    @Test
    fun productos_cargaLaListaDelServidor() = runTest {
        val lista = listOf(Datos.producto(1), Datos.producto(2))
        coEvery { api.listar() } returns lista

        assertEquals(lista, repository.productos.first())
    }

    @Test
    fun getProducto_404_devuelveNull() = runTest {
        coEvery { api.obtener(9) } throws errorHttp(404, "No existe")

        assertNull(repository.getProducto(9))
    }

    @Test(expected = ApiException::class)
    fun getProducto_errorDelServidor_seInforma() = runTest {
        coEvery { api.obtener(1) } throws errorHttp(500)

        repository.getProducto(1)
    }

    @Test
    fun crearProducto_subeLaImagenLocal() = runTest {
        val enviado = slot<Producto>()
        val producto = Datos.producto(imageUri = "content://foto")
        coEvery { archivos.subir("content://foto", CARPETA_IMAGENES, any()) } returns "http://bucket/foto.jpg"
        coEvery { api.crear(capture(enviado)) } returns producto
        coEvery { api.listar() } returns listOf(producto)

        repository.crearProducto(producto)

        assertEquals("http://bucket/foto.jpg", enviado.captured.imageUri)
    }

    @Test
    fun actualizar_conImagenYaSubida_noVuelveASubirla() = runTest {
        val producto = Datos.producto(id = 3, imageUri = "http://bucket/foto.jpg")
        coEvery { api.actualizar(3, producto) } returns producto
        coEvery { api.listar() } throws IOException()

        repository.actualizarProducto(producto)

        coVerify { api.actualizar(3, producto) }
        coVerify(exactly = 0) { archivos.subir(any(), any(), any()) }
    }

    @Test
    fun eliminarProducto() = runTest {
        val producto = Datos.producto(id = 3)
        coJustRun { api.eliminar(3) }
        coEvery { api.listar() } returns emptyList()

        repository.eliminarProducto(producto)

        coVerify { api.eliminar(3) }
    }
}
