package com.mastermartini.ui.admin

import androidx.lifecycle.SavedStateHandle
import com.mastermartini.data.model.Producto
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.repository.ProductoRepository
import com.mastermartini.data.repository.RecetaRepository
import com.mastermartini.testutil.Datos
import com.mastermartini.testutil.MainDispatcherRule
import com.mastermartini.ui.navigation.AdminProductoFormDestination
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AdminProductoFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val productos = mockk<ProductoRepository>()
    private val recetas = mockk<RecetaRepository>()

    private val recetasDisponibles = listOf(Datos.receta(1), Datos.receta(2), Datos.receta(3))

    private fun crearViewModel(productoId: Int = AdminProductoFormDestination.NUEVO): AdminProductoFormViewModel {
        every { recetas.recetas } returns flowOf(recetasDisponibles)
        return AdminProductoFormViewModel(
            SavedStateHandle(mapOf(AdminProductoFormDestination.ARG_PRODUCTO_ID to productoId)),
            productos,
            recetas,
        )
    }

    @Test
    fun nuevo_cargaRecetasDisponibles() {
        val viewModel = crearViewModel()

        assertEquals(recetasDisponibles, viewModel.uiState.value.recetasDisponibles)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun nuevo_formularioVacio_muestraErrores() {
        val viewModel = crearViewModel()

        viewModel.onGuardarClick()

        assertNotNull(viewModel.uiState.value.nombreError)
        assertNotNull(viewModel.uiState.value.precioError)
        assertNotNull(viewModel.uiState.value.imagenError)
    }

    @Test
    fun nuevo_creaConLasRecetasMarcadasEnOrden() {
        val creado = slot<Producto>()
        coEvery { productos.crearProducto(capture(creado)) } returns Datos.producto()
        val viewModel = crearViewModel()
        viewModel.onNombreChange(" Cobertura ")
        viewModel.onPrecioChange("4990")
        viewModel.onImagenChange("content://imagen")
        viewModel.onToggleReceta(3)
        viewModel.onToggleReceta(1)
        viewModel.onToggleReceta(2)
        viewModel.onToggleReceta(2)

        viewModel.onGuardarClick()

        assertTrue(viewModel.uiState.value.guardado)
        assertEquals("Cobertura", creado.captured.name)
        assertEquals(4990, creado.captured.price)
        assertEquals(listOf(1, 3), creado.captured.recetaIds)
    }

    @Test
    fun editar_cargaYActualiza() {
        val original = Datos.producto(id = 5, name = "Chocolate", recetaIds = listOf(2), imageUri = "http://img")
        val actualizado = slot<Producto>()
        coEvery { productos.getProducto(5) } returns original
        coJustRun { productos.actualizarProducto(capture(actualizado)) }
        val viewModel = crearViewModel(5)
        assertEquals("Chocolate", viewModel.uiState.value.nombre)
        assertEquals(setOf(2), viewModel.uiState.value.recetaIdsSeleccionadas)

        viewModel.onPrecioChange("2500")
        viewModel.onGuardarClick()

        assertTrue(viewModel.uiState.value.guardado)
        assertEquals(5, actualizado.captured.id)
        assertEquals(2500, actualizado.captured.price)
    }

    @Test
    fun editar_productoInexistente() {
        coEvery { productos.getProducto(5) } returns null

        val viewModel = crearViewModel(5)

        assertEquals("No se encontró el producto", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun editar_errorAlCargar() {
        coEvery { productos.getProducto(5) } throws ApiException(0, "Sin conexión")

        val viewModel = crearViewModel(5)

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun errorAlCargarRecetas() {
        every { recetas.recetas } returns flow { throw ApiException(0, "Sin conexión") }

        val viewModel = AdminProductoFormViewModel(
            SavedStateHandle(mapOf(AdminProductoFormDestination.ARG_PRODUCTO_ID to AdminProductoFormDestination.NUEVO)),
            productos,
            recetas,
        )

        assertEquals("Sin conexión", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun errorAlGuardar_muestraMensaje() {
        coEvery { productos.crearProducto(any()) } throws ApiException(400, "Hay datos inválidos")
        val viewModel = crearViewModel()
        viewModel.onNombreChange("Cobertura")
        viewModel.onPrecioChange("4990")
        viewModel.onImagenChange("content://imagen")

        viewModel.onGuardarClick()

        assertEquals("Hay datos inválidos", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isSaving)
    }
}
