package com.mastermartini.validation

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class FormValidatorTest {

    private val hoy = LocalDate.of(2026, 10, 27)

    @Test
    fun emailValido() {
        assertNull(FormValidator.validarEmail("admin@mastermartini.cl"))
    }

    @Test
    fun emailInvalido() {
        assertNotNull(FormValidator.validarEmail(""))
        assertNotNull(FormValidator.validarEmail("admin@"))
        assertNotNull(FormValidator.validarEmail("admin.cl"))
    }

    @Test
    fun nombreSoloLetras() {
        assertNull(FormValidator.validarNombre("José", "nombre"))
        assertNotNull(FormValidator.validarNombre("J0se", "nombre"))
        assertNotNull(FormValidator.validarNombre("J", "nombre"))
    }

    @Test
    fun username() {
        assertNull(FormValidator.validarUsername("vixo_01"))
        assertNotNull(FormValidator.validarUsername("ab"))
        assertNotNull(FormValidator.validarUsername("con espacio"))
    }

    @Test
    fun passwordRegistro() {
        assertNull(FormValidator.validarPasswordRegistro("clave123"))
        assertNotNull(FormValidator.validarPasswordRegistro("abc12"))
        assertNotNull(FormValidator.validarPasswordRegistro("solotexto"))
        assertNotNull(FormValidator.validarPasswordRegistro("12345678"))
    }

    @Test
    fun fechaNacimiento() {
        assertNotNull(FormValidator.validarFechaNacimiento(null, hoy))
        assertNotNull(FormValidator.validarFechaNacimiento(hoy.plusDays(1), hoy))
        assertNotNull(FormValidator.validarFechaNacimiento(hoy.minusYears(12), hoy))
        assertNull(FormValidator.validarFechaNacimiento(hoy.minusYears(13), hoy))
    }

    @Test
    fun passwordLogin() {
        assertNotNull(FormValidator.validarPasswordLogin(""))
        assertNull(FormValidator.validarPasswordLogin("x"))
    }

    @Test
    fun tituloReceta() {
        assertNotNull(FormValidator.validarTituloReceta(" "))
        assertNotNull(FormValidator.validarTituloReceta("ab"))
        assertNotNull(FormValidator.validarTituloReceta("a".repeat(61)))
        assertNull(FormValidator.validarTituloReceta("Brownie"))
    }

    @Test
    fun tiempoMin() {
        assertNotNull(FormValidator.validarTiempoMin(""))
        assertNotNull(FormValidator.validarTiempoMin("diez"))
        assertNotNull(FormValidator.validarTiempoMin("0"))
        assertNotNull(FormValidator.validarTiempoMin("1441"))
        assertNull(FormValidator.validarTiempoMin("45"))
    }

    @Test
    fun imagenObligatoria() {
        assertNotNull(FormValidator.validarImagen(null))
        assertNull(FormValidator.validarImagen("content://foto"))
    }

    @Test
    fun tamanoVideo() {
        val unGb = 1024L * 1024 * 1024
        assertNull(FormValidator.validarTamanoVideo(null, unGb))
        assertNull(FormValidator.validarTamanoVideo(unGb, unGb))
        assertNotNull(FormValidator.validarTamanoVideo(unGb + 1, unGb))
    }

    @Test
    fun ingredientesYPasos() {
        assertNotNull(FormValidator.validarIngredientes(emptyList()))
        assertNull(FormValidator.validarIngredientes(listOf("Huevos")))
        assertNotNull(FormValidator.validarPasos(emptyList<String>()))
        assertNull(FormValidator.validarPasos(listOf("Mezclar")))
    }

    @Test
    fun precio() {
        assertNotNull(FormValidator.validarPrecio(""))
        assertNotNull(FormValidator.validarPrecio("12.5"))
        assertNotNull(FormValidator.validarPrecio("-1"))
        assertNotNull(FormValidator.validarPrecio("10000001"))
        assertNull(FormValidator.validarPrecio("4990"))
    }

    @Test
    fun nombreProducto() {
        assertNotNull(FormValidator.validarNombreProducto(""))
        assertNotNull(FormValidator.validarNombreProducto("a"))
        assertNotNull(FormValidator.validarNombreProducto("a".repeat(41)))
        assertNull(FormValidator.validarNombreProducto("Cobertura"))
    }
}
