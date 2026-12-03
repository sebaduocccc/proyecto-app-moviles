package com.mastermartini.data.remote.api

import com.mastermartini.data.remote.dto.MealDbRespuestaDto
import retrofit2.http.GET
import retrofit2.http.Query

interface MealDbApi {

    @GET("filter.php")
    suspend fun porCategoria(@Query("c") categoria: String): MealDbRespuestaDto

    @GET("lookup.php")
    suspend fun detalle(@Query("i") id: String): MealDbRespuestaDto
}
