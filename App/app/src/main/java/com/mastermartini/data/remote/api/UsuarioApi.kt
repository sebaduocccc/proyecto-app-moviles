package com.mastermartini.data.remote.api

import com.mastermartini.data.remote.dto.DisponibilidadDto
import com.mastermartini.data.remote.dto.LoginRequestDto
import com.mastermartini.data.remote.dto.UsuarioRequestDto
import com.mastermartini.data.remote.dto.UsuarioResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface UsuarioApi {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): UsuarioResponseDto

    @GET("api/usuarios")
    suspend fun listar(): List<UsuarioResponseDto>

    @GET("api/usuarios/{id}")
    suspend fun obtener(@Path("id") id: Int): UsuarioResponseDto

    @GET("api/usuarios/disponibilidad")
    suspend fun disponibilidad(
        @Query("email") email: String? = null,
        @Query("username") username: String? = null,
        @Query("excluirId") excluirId: Int? = null,
    ): DisponibilidadDto

    @POST("api/usuarios")
    suspend fun crear(@Body request: UsuarioRequestDto): UsuarioResponseDto

    @PUT("api/usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body request: UsuarioRequestDto): UsuarioResponseDto

    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Int)
}
