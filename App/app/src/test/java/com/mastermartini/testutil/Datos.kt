package com.mastermartini.testutil

import com.mastermartini.data.model.Paso
import com.mastermartini.data.model.Plan
import com.mastermartini.data.model.Producto
import com.mastermartini.data.model.Receta
import com.mastermartini.data.model.Roles
import com.mastermartini.data.model.Suscripcion
import com.mastermartini.data.model.Usuario
import com.mastermartini.data.remote.dto.UsuarioResponseDto

// Datos de ejemplo que comparten las pruebas.
object Datos {

    fun usuario(id: Int = 1, role: Roles = Roles.USUARIO, username: String = "anaperez") = Usuario(
        id = id,
        nombre = "Ana",
        apellido = "Pérez",
        username = username,
        email = "ana@mail.cl",
        password = "",
        fechaNacimiento = "15/03/1990",
        role = role,
    )

    fun usuarioDto(id: Int = 1) = UsuarioResponseDto(
        id = id,
        nombre = "Ana",
        apellido = "Pérez",
        username = "anaperez",
        email = "ana@mail.cl",
        fechaNacimiento = "15/03/1990",
        role = Roles.USUARIO,
        imageUri = null,
    )

    fun receta(
        id: Int = 1,
        title: String = "Pastel Chocolate",
        esPro: Boolean = false,
        imageUri: String? = null,
        videoUrl: String? = null,
    ) = Receta(
        id = id,
        title = title,
        author = "Master Martini",
        imageUri = imageUri,
        tiempoMin = 60,
        ingredientes = listOf("Huevos", "Harina"),
        pasos = listOf(Paso("Mezclar"), Paso("Hornear")),
        videoUrl = videoUrl,
        esPro = esPro,
    )

    fun producto(
        id: Int = 1,
        name: String = "Chocolate",
        recetaIds: List<Int> = emptyList(),
        imageUri: String? = null,
    ) = Producto(id = id, name = name, price = 1990, imageUri = imageUri, recetaIds = recetaIds)

    val planes = listOf(
        Plan("MENSUAL", "PRO Mensual", 3990, 1),
        Plan("ANUAL", "PRO Anual", 39990, 12),
    )

    fun suscripcion(id: Int = 1, usuarioId: Int = 1, activa: Boolean = true) = Suscripcion(
        id = id,
        usuarioId = usuarioId,
        plan = "MENSUAL",
        precio = 3990,
        estado = if (activa) "ACTIVA" else "CANCELADA",
        fechaInicio = "2026-12-01",
        fechaFin = "2027-01-01",
        activa = activa,
    )
}
