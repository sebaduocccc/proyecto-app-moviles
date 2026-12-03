package com.mastermartini.data.remote.dto

import com.mastermartini.data.model.RecetaMundo
import com.mastermartini.data.model.RecetaMundoDetalle

// TheMealDB responde { "meals": [ { "idMeal": "...", "strMeal": "...", ... } ] }
// y "meals" viene null cuando no hay resultados.
data class MealDbRespuestaDto(
    val meals: List<Map<String, String?>>?,
)

fun Map<String, String?>.aRecetaMundo() = RecetaMundo(
    id = this["idMeal"].orEmpty(),
    nombre = this["strMeal"].orEmpty(),
    imagenUrl = this["strMealThumb"],
    pais = this["strArea"],
)

// El detalle trae los ingredientes en campos separados: strIngredient1..20 y strMeasure1..20.
fun Map<String, String?>.aRecetaMundoDetalle() = RecetaMundoDetalle(
    id = this["idMeal"].orEmpty(),
    nombre = this["strMeal"].orEmpty(),
    imagenUrl = this["strMealThumb"],
    pais = this["strArea"],
    categoria = this["strCategory"],
    ingredientes = (1..20).mapNotNull { numero ->
        val ingrediente = this["strIngredient$numero"]?.trim()
        val medida = this["strMeasure$numero"]?.trim()
        when {
            ingrediente.isNullOrEmpty() -> null
            medida.isNullOrEmpty() -> ingrediente
            else -> "$medida $ingrediente"
        }
    },
    instrucciones = this["strInstructions"].orEmpty().trim(),
)
