package com.mastermartini.ui.admin

import androidx.lifecycle.SavedStateHandle
import com.mastermartini.data.model.Paso
import com.mastermartini.data.model.Receta
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.ArchivoRepository
import com.mastermartini.data.repository.CARPETA_VIDEOS
import com.mastermartini.data.repository.RecetaRepository
import com.mastermartini.data.repository.TAMANO_MAXIMO_VIDEO
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import com.mastermartini.ui.navigation.AdminRecetaFormDestination
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AdminRecetaFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val recetas = mockk<RecetaRepository>()
    private val archivos = mockk<ArchivoRepository>()

    private fun crearViewModel(recetaId: Int = AdminRecetaFormDestination.NUEVO) = AdminRecetaFormViewModel(
        SavedStateHandle(mapOf(AdminRecetaFormDestination.ARG_RECETA_ID to recetaId)),
        recetas,
        archivos,
    )

    private fun AdminRecetaFormViewModel.llenar() {
        onTituloChange("Brownie")
        onTiempoChange("40")
        onImagenChange("content://portada")
        onIngredienteChange(0, " Chocolate ")
        onAgregarIngrediente()
        onIngredienteChange(1, "   ")
        onPasoTextoChange(0, " Mezclar ")
    }

    @Test
    fun formularioVacio_muestraErrores() {
        val viewModel = crearViewModel()

        viewModel.onGuardarClick()

        val estado = viewModel.uiState.value
        assertNotNull(estado.tituloError)
        assertNotNull(estado.tiempoError)
        assertNotNull(estado.imagenError)
        assertNotNull(estado.ingredientesError)
        assertNotNull(estado.pasosError)
    }

    @Test
    fun nueva_sinVideo_creaRecetaProLimpiandoListas() {
        val creada = slot<Receta>()
        coEvery { recetas.crearReceta(capture(creada)) } returns Datos.receta()
        val viewModel = crearViewModel()
        viewModel.llenar()
        viewModel.onEsProChange(true)

        viewModel.onGuardarClick()

        assertTrue(viewModel.uiState.value.guardado)
        assertEquals("Brownie", creada.captured.title)
        assertEquals(listOf("Chocolate"), creada.captured.ingredientes)
        assertEquals(listOf(Paso("Mezclar")), creada.captured.pasos)
        assertTrue(creada.captured.esPro)
        assertNull(creada.captured.videoUrl)
    }

    @Test
    fun video_masDe1GB_seRechaza() {
        coEvery { archivos.tamano("content://video") } returns TAMANO_MAXIMO_VIDEO + 1
        val viewModel = crearViewModel()

        viewModel.onVideoSeleccionado("content://video")

        assertEquals("El video no puede pesar más de 1 GB", viewModel.uiState.value.videoError)
        assertNull(viewModel.uiState.value.videoUri)
    }

    @Test
    fun nueva_conVideo_loSubeMostrandoProgresoYGuardaLaUrl() {
        val creada = slot<Receta>()
        val viewModel = crearViewModel()
        var progresoDuranteLaSubida: Float? = null
        coEvery { archivos.tamano("content://video") } returns 500L
        coEvery { archivos.subir("content://video", CARPETA_VIDEOS, any()) } answers {
            thirdArg<(Float) -> Unit>().invoke(0.5f)
            progresoDuranteLaSubida = viewModel.uiState.value.progresoVideo
            "http://bucket/videos/1.mp4"
        }
        coEvery { recetas.crearReceta(capture(creada)) } returns Datos.receta()
        viewModel.llenar()
        viewModel.onVideoSeleccionado("content://video")
        assertEquals(500L, viewModel.uiState.value.videoTamano)

        viewModel.onGuardarClick()

        assertEquals(0.5f, progresoDuranteLaSubida)
        assertEquals("http://bucket/videos/1.mp4", creada.captured.videoUrl)
        assertNull(viewModel.uiState.value.progresoVideo)
        assertTrue(viewModel.uiState.value.guardado)
    }

    @Test
    fun errorAlSubirVideo_noGuardaLaReceta() {
        coEvery { archivos.tamano(any()) } returns null
        coEvery { archivos.subir(any(), any(), any()) } throws ApiException(0, "No se pudo subir el archivo")
        val viewModel = crearViewModel()
        viewModel.llenar()
        viewModel.onVideoSeleccionado("content://video")

        viewModel.onGuardarClick()

        assertEquals("No se pudo subir el archivo", viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.progresoVideo)
        coVerify(exactly = 0) { recetas.crearReceta(any()) }
    }

    @Test
    fun quitarVideo() {
        coEvery { archivos.tamano(any()) } throws IllegalStateException()
        val viewModel = crearViewModel()
        viewModel.onVideoSeleccionado("content://video")
        assertEquals("content://video", viewModel.uiState.value.videoUri)

        viewModel.onQuitarVideo()

        assertNull(viewModel.uiState.value.videoUri)
    }

    @Test
    fun editar_cargaYActualizaManteniendoVideoSubido() {
        val original = Datos.receta(id = 4, esPro = true, imageUri = "http://img", videoUrl = "http://bucket/v.mp4")
        val actualizada = slot<Receta>()
        coEvery { recetas.getReceta(4) } returns original
        coJustRun { recetas.actualizarReceta(capture(actualizada)) }
        val viewModel = crearViewModel(4)
        assertEquals("Pastel Chocolate", viewModel.uiState.value.titulo)
        assertTrue(viewModel.uiState.value.esPro)

        viewModel.onTituloChange("Pastel de Chocolate")
        viewModel.onGuardarClick()

        assertEquals(4, actualizada.captured.id)
        assertEquals("Pastel de Chocolate", actualizada.captured.title)
        assertEquals("http://bucket/v.mp4", actualizada.captured.videoUrl)
        coVerify(exactly = 0) { archivos.subir(any(), any(), any()) }
    }

    @Test
    fun editar_recetaInexistente() {
        coEvery { recetas.getReceta(4) } returns null

        val viewModel = crearViewModel(4)

        assertEquals("No se encontró la receta", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun editar_errorAlCargar() {
        coEvery { recetas.getReceta(4) } throws ApiException(0, "Sin conexión")

        val viewModel = crearViewModel(4)

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun agregarYQuitarIngredientesYPasos() {
        val viewModel = crearViewModel()

        viewModel.onAgregarIngrediente()
        viewModel.onEliminarIngrediente(0)
        viewModel.onAgregarPaso()
        viewModel.onPasoImagenChange(1, "content://foto")
        viewModel.onEliminarPaso(0)

        assertEquals(1, viewModel.uiState.value.ingredientes.size)
        assertEquals(listOf(Paso("", "content://foto")), viewModel.uiState.value.pasos)
    }
}
