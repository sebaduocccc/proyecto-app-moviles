package com.mastermartini.data.model

data class Suscripcion(
    val id: Int,
    val usuarioId: Int,
    val plan: String,
    val precio: Int,
    val estado: String,
    val fechaInicio: String,
    val fechaFin: String,
    val activa: Boolean,
)
