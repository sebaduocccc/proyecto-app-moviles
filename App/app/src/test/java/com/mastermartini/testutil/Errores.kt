package com.mastermartini.testutil

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

// Crea el mismo error que lanza Retrofit cuando el microservicio responde con un código de error.
fun errorHttp(codigo: Int, mensaje: String? = null): HttpException {
    val cuerpo = if (mensaje != null) """{"status":$codigo,"mensaje":"$mensaje","errores":{}}""" else "error"
    return HttpException(Response.error<Any>(codigo, cuerpo.toResponseBody("application/json".toMediaType())))
}
