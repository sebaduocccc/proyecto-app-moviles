package com.mastermartini.data.model

data class Usuario(
    val id: Int = 0,
    val nombre: String,
    val apellido: String,
    val username: String,
    val email: String,
    val password: String,
    val fechaNacimiento: String,
    val role: Roles = Roles.USUARIO,
    val imageUri: String? = null
)
