package com.mastermartini.data.remote

import com.mastermartini.data.remote.dto.aModelo
import com.mastermartini.data.remote.dto.aRecetaMundo
import com.mastermartini.data.remote.dto.aRecetaMundoDetalle
import com.mastermartini.data.remote.dto.aRequest
import com.mastermartini.testutil.Datos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DtosTest {

    @Test
    fun usuarioDesdeElServidor_noTraeContrasena() {
        val usuario = Datos.usuarioDto(id = 4).aModelo()

        assertEquals(4, usuario.id)
        assertEquals("anaperez", usuario.username)
        assertEquals("", usuario.password)
    }

    @Test
    fun usuarioHaciaElServidor_contrasenaVaciaSeEnviaComoNull() {
        assertNull(Datos.usuario().copy(password = "").aRequest().password)
        assertEquals("clave123", Datos.usuario().copy(password = "clave123").aRequest().password)
    }

    @Test
    fun recetaMundo_desdeTheMealDb() {
        val meal = mapOf(
            "idMeal" to "53138",
            "strMeal" to "Alfajores",
            "strMealThumb" to "https://img/alfajores.jpg",
            "strArea" to "Argentina",
        )

        val receta = meal.aRecetaMundo()

        assertEquals("53138", receta.id)
        assertEquals("Alfajores", receta.nombre)
        assertEquals("https://img/alfajores.jpg", receta.imagenUrl)
        assertEquals("Argentina", receta.pais)
    }

    @Test
    fun detalleMundo_juntaIngredientesConSusMedidas() {
        val meal = mapOf(
            "idMeal" to "1",
            "strMeal" to "Brownies",
            "strCategory" to "Dessert",
            "strInstructions" to "  Bake it.  ",
            "strIngredient1" to "Flour",
            "strMeasure1" to "2 cups",
            "strIngredient2" to "Salt",
            "strMeasure2" to " ",
            "strIngredient3" to "",
            "strMeasure3" to "1 tsp",
            "strIngredient4" to null,
        )

        val detalle = meal.aRecetaMundoDetalle()

        assertEquals(listOf("2 cups Flour", "Salt"), detalle.ingredientes)
        assertEquals("Bake it.", detalle.instrucciones)
        assertEquals("Dessert", detalle.categoria)
        assertNull(detalle.pais)
    }
}
