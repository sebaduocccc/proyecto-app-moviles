package com.mastermartini.data.remote.api

import com.mastermartini.data.model.Receta
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface RecetaApi {

    @GET("api/recetas")
    suspend fun listar(@Query("ids") ids: String? = null): List<Receta>

    @GET("api/recetas/{id}")
    suspend fun obtener(@Path("id") id: Int): Receta

    @POST("api/recetas")
    suspend fun crear(@Body receta: Receta): Receta

    @PUT("api/recetas/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body receta: Receta): Receta

    @DELETE("api/recetas/{id}")
    suspend fun eliminar(@Path("id") id: Int)
}
