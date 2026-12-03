package com.mastermartini.data.repository

import com.mastermartini.data.remote.api.MealDbApi
import com.mastermartini.data.remote.dto.MealDbRespuestaDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteRecetaMundoRepositoryTest {

    private val api = mockk<MealDbApi>()
    private val repository = RemoteRecetaMundoRepository(api)

    @Test
    fun getPostres_pideLaCategoriaDessert() = runTest {
        coEvery { api.porCategoria("Dessert") } returns MealDbRespuestaDto(
            listOf(mapOf("idMeal" to "1", "strMeal" to "Alfajores"))
        )

        val postres = repository.getPostres()

        assertEquals(listOf("Alfajores"), postres.map { it.nombre })
    }

    @Test
    fun getPostres_sinResultados_devuelveListaVacia() = runTest {
        coEvery { api.porCategoria(any()) } returns MealDbRespuestaDto(null)

        assertTrue(repository.getPostres().isEmpty())
    }

    @Test
    fun getDetalle() = runTest {
        coEvery { api.detalle("1") } returns MealDbRespuestaDto(
            listOf(mapOf("idMeal" to "1", "strMeal" to "Alfajores", "strIngredient1" to "Butter"))
        )

        assertEquals(listOf("Butter"), repository.getDetalle("1")?.ingredientes)
    }

    @Test
    fun getDetalle_inexistente_devuelveNull() = runTest {
        coEvery { api.detalle("999") } returns MealDbRespuestaDto(null)

        assertNull(repository.getDetalle("999"))
    }
}
