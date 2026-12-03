package com.mastermartini.data.remote

import android.content.ContentResolver
import android.net.Uri
import io.mockk.every
import io.mockk.mockk
import okhttp3.MediaType.Companion.toMediaType
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class ArchivoRequestBodyTest {

    private val uri = mockk<Uri>()
    private val resolver = mockk<ContentResolver>()

    @Test
    fun enviaElArchivoCompletoYAvisaElProgreso() {
        val contenido = ByteArray(200_000) { it.toByte() }
        every { resolver.openInputStream(uri) } returns contenido.inputStream()
        val progresos = mutableListOf<Float>()
        val cuerpo = ArchivoRequestBody(resolver, uri, "video/mp4".toMediaType(), contenido.size.toLong()) {
            progresos.add(it)
        }
        val destino = Buffer()

        cuerpo.writeTo(destino)

        assertEquals(contenido.size.toLong(), destino.size)
        assertEquals("video/mp4", cuerpo.contentType().toString())
        assertEquals(contenido.size.toLong(), cuerpo.contentLength())
        assertEquals(1f, progresos.last())
        assertEquals(progresos.sorted(), progresos)
    }

    @Test
    fun sinTamanoConocido_noAvisaProgreso() {
        every { resolver.openInputStream(uri) } returns ByteArray(10).inputStream()
        val progresos = mutableListOf<Float>()
        val cuerpo = ArchivoRequestBody(resolver, uri, null, -1) { progresos.add(it) }

        cuerpo.writeTo(Buffer())

        assertEquals(emptyList<Float>(), progresos)
    }

    @Test(expected = IOException::class)
    fun archivoQueNoSePuedeAbrir_falla() {
        every { resolver.openInputStream(uri) } returns null

        ArchivoRequestBody(resolver, uri, null, -1) {}.writeTo(Buffer())
    }
}
