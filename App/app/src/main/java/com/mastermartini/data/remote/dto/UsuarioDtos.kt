package com.mastermartini.data.remote.dto

import com.mastermartini.data.model.Roles
import com.mastermartini.data.model.Usuario

data class UsuarioResponseDto(
    val id: Int,
    val nombre: String,
    val apellido: String,
    val username: String,
    val email: String,
    val fechaNacimiento: String,
    val role: Roles,
    val imageUri: String?,
)

data class UsuarioRequestDto(
    val nombre: String,
    val apellido: String,
    val username: String,
    val email: String,
    val password: String?,
    val fechaNacimiento: String,
    val role: Roles,
    val imageUri: String?,
)

data class LoginRequestDto(
    val email: String,
    val password: String,
)

data class DisponibilidadDto(
    val emailDisponible: Boolean,
    val usernameDisponible: Boolean,
)

fun UsuarioResponseDto.aModelo(): Usuario = Usuario(
    id = id,
    nombre = nombre,
    apellido = apellido,
    username = username,
    email = email,
    password = "",
    fechaNacimiento = fechaNacimiento,
    role = role,
    imageUri = imageUri,
)

fun Usuario.aRequest(): UsuarioRequestDto = UsuarioRequestDto(
    nombre = nombre,
    apellido = apellido,
    username = username,
    email = email,
    password = password.ifBlank { null },
    fechaNacimiento = fechaNacimiento,
    role = role,
    imageUri = imageUri,
)
