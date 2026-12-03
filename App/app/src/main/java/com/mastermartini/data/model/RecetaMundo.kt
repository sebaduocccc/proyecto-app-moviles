package com.mastermartini.data.model

data class RecetaMundo(
    val id: String,
    val nombre: String,
    val imagenUrl: String?,
    val pais: String?,
)

data class RecetaMundoDetalle(
    val id: String,
    val nombre: String,
    val imagenUrl: String?,
    val pais: String?,
    val categoria: String?,
    val ingredientes: List<String>,
    val instrucciones: String,
)
