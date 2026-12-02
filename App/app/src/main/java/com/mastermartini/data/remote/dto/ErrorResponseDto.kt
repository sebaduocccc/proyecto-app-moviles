package com.mastermartini.data.remote.dto

data class ErrorResponseDto(
    val status: Int,
    val mensaje: String?,
    val errores: Map<String, String>?,
)
