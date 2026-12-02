package com.mastermartini.data.remote.api

import com.mastermartini.data.model.Producto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProductoApi {

    @GET("api/productos")
    suspend fun listar(): List<Producto>

    @GET("api/productos/{id}")
    suspend fun obtener(@Path("id") id: Int): Producto

    @POST("api/productos")
    suspend fun crear(@Body producto: Producto): Producto

    @PUT("api/productos/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body producto: Producto): Producto

    @DELETE("api/productos/{id}")
    suspend fun eliminar(@Path("id") id: Int)
}
