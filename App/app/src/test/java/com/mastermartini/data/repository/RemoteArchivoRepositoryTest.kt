package com.mastermartini.data.repository

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.webkit.MimeTypeMap
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.remote.SIN_CONEXION
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class RemoteArchivoRepositoryTest {

    // Servidor HTTP falso que hace de bucket S3.
    private val bucket = MockWebServer()

    private val uri = mockk<Uri>()
    private val resolver = mockk<ContentResolver>()
    private val context = mockk<Context> { every { contentResolver } returns resolver }
    private val contenido = ByteArray(1_000) { 7 }

    private lateinit var repository: RemoteArchivoRepository

    @Before
    fun preparar() {
        bucket.start()
        repository = RemoteArchivoRepository(context, bucket.url("/mastermartini/").toString())

        // Uri.parse y MimeTypeMap son clases de Android: en la prueba se simulan.
        mockkStatic(Uri::class, MimeTypeMap::class)
        every { Uri.parse("content://video") } returns uri
        val mimeTypes = mockk<MimeTypeMap> { every { getExtensionFromMimeType("video/mp4") } returns "mp4" }
        every { MimeTypeMap.getSingleton() } returns mimeTypes

        val cursor = mockk<Cursor>(relaxed = true) {
            every { moveToFirst() } returns true
            every { isNull(0) } returns false
            every { getLong(0) } returns contenido.size.toLong()
        }
        every { resolver.query(uri, any(), any(), any(), any()) } returns cursor
        every { resolver.getType(uri) } returns "video/mp4"
        every { resolver.openInputStream(uri) } answers { contenido.inputStream() }
    }

    @After
    fun limpiar() {
        bucket.shutdown()
        unmockkAll()
    }

    @Test
    fun tamano_leeElTamanoDelArchivo() = runTest {
        assertEquals(1_000L, repository.tamano("content://video"))
    }

    @Test
    fun tamano_desconocido_devuelveNull() = runTest {
        every { resolver.query(uri, any(), any(), any(), any()) } returns null

        assertNull(repository.tamano("content://video"))
    }

    @Test
    fun subir_haceUnPutAlBucketYDevuelveLaDireccion() = runTest {
        bucket.enqueue(MockResponse().setResponseCode(200))
        val progresos = mutableListOf<Float>()

        val url = repository.subir("content://video", CARPETA_VIDEOS) { progresos.add(it) }

        val pedido = bucket.takeRequest()
        assertEquals("PUT", pedido.method)
        assertEquals(1_000L, pedido.bodySize)
        assertEquals("video/mp4", pedido.getHeader("Content-Type"))
        assertTrue(pedido.path!!.startsWith("/mastermartini/videos/"))
        assertTrue(url.endsWith(".mp4"))
        assertEquals(bucket.url(pedido.path!!).toString(), url)
        assertEquals(1f, progresos.last())
    }

    @Test
    fun subir_rechazadoPorElBucket_informaElCodigo() = runTest {
        bucket.enqueue(MockResponse().setResponseCode(403))

        try {
            repository.subir("content://video", CARPETA_VIDEOS)
            fail("Se esperaba un error")
        } catch (e: ApiException) {
            assertEquals(403, e.codigo)
        }
    }

    @Test
    fun subir_sinConexion_avisaAlUsuario() = runTest {
        bucket.shutdown()

        try {
            repository.subir("content://video", CARPETA_VIDEOS)
            fail("Se esperaba un error")
        } catch (e: ApiException) {
            assertEquals(SIN_CONEXION, e.codigo)
        }
    }
}
