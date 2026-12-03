package com.mastermartini.data.remote.api

import com.mastermartini.data.model.Plan
import com.mastermartini.data.model.Suscripcion
import com.mastermartini.data.remote.dto.SuscripcionRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface SuscripcionApi {

    @GET("api/planes")
    suspend fun planes(): List<Plan>

    @GET("api/suscripciones/usuario/{usuarioId}")
    suspend fun obtenerPorUsuario(@Path("usuarioId") usuarioId: Int): Suscripcion

    @POST("api/suscripciones")
    suspend fun suscribir(@Body request: SuscripcionRequestDto): Suscripcion

    @PUT("api/suscripciones/{id}/cancelar")
    suspend fun cancelar(@Path("id") id: Int): Suscripcion
}
