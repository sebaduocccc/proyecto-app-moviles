package com.mastermartini.data.model

data class Producto (
    val id: Int = 0,
    val name: String,
    val price: Int,
    val imageUri: String?,

    val recetaIds: List<Int> = emptyList(),
)
