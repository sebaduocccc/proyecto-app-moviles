package com.mastermartini.data.repository

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchivoRepositoryTest {

    private val archivos = mockk<ArchivoRepository>()

    @Test
    fun esArchivoLocal_soloParaArchivosDelTelefono() {
        assertTrue(esArchivoLocal("content://media/picker/1"))
        assertTrue(esArchivoLocal("file:///data/foto.jpg"))
        assertFalse(esArchivoLocal("http://bucket/foto.jpg"))
        assertFalse(esArchivoLocal("android.resource://com.mastermartini/drawable/donuts"))
    }

    @Test
    fun subirSiEsLocal_subeArchivosLocales() = runTest {
        coEvery { archivos.subir("content://foto", CARPETA_IMAGENES, any()) } returns "http://bucket/foto.jpg"

        assertEquals("http://bucket/foto.jpg", archivos.subirSiEsLocal("content://foto", CARPETA_IMAGENES))
    }

    @Test
    fun subirSiEsLocal_dejaIgualLasDireccionesRemotasYNull() = runTest {
        assertEquals("http://bucket/foto.jpg", archivos.subirSiEsLocal("http://bucket/foto.jpg", CARPETA_IMAGENES))
        assertNull(archivos.subirSiEsLocal(null, CARPETA_IMAGENES))
        coVerify(exactly = 0) { archivos.subir(any(), any(), any()) }
    }
}
