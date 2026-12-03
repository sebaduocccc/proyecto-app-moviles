package com.mastermartini.data.model

data class Receta(
    val id: Int = 0,
    val title: String,
    val author: String,
    val imageUri: String?,

    val tiempoMin: Int, /*Tiempo en minutos*/
    val ingredientes: List<String>,
    val pasos: List<Paso>, /*Pasos de la receta*/

    val videoUrl: String? = null,

    val esPro: Boolean = false,
)
