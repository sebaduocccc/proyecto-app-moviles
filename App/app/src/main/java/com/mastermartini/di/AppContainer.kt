package com.mastermartini.di

import android.content.Context
import com.mastermartini.BuildConfig
import com.mastermartini.data.remote.RetrofitClient
import com.mastermartini.data.remote.api.MealDbApi
import com.mastermartini.data.remote.api.ProductoApi
import com.mastermartini.data.remote.api.RecetaApi
import com.mastermartini.data.remote.api.SuscripcionApi
import com.mastermartini.data.remote.api.UsuarioApi
import com.mastermartini.data.repository.ArchivoRepository
import com.mastermartini.data.repository.ProductoRepository
import com.mastermartini.data.repository.RecetaMundoRepository
import com.mastermartini.data.repository.RecetaRepository
import com.mastermartini.data.repository.SuscripcionRepository
import com.mastermartini.data.repository.RemoteArchivoRepository
import com.mastermartini.data.repository.RemoteProductoRepository
import com.mastermartini.data.repository.RemoteRecetaMundoRepository
import com.mastermartini.data.repository.RemoteRecetaRepository
import com.mastermartini.data.repository.RemoteSuscripcionRepository
import com.mastermartini.data.repository.RemoteUsuarioRepository
import com.mastermartini.data.repository.UsuarioRepository

class AppContainer(context: Context) {

    val archivoRepository: ArchivoRepository = RemoteArchivoRepository(context, BuildConfig.ARCHIVOS_URL)

    private val usuariosRetrofit = RetrofitClient.crear(BuildConfig.USUARIOS_URL)
    private val catalogoRetrofit = RetrofitClient.crear(BuildConfig.CATALOGO_URL)
    private val suscripcionesRetrofit = RetrofitClient.crear(BuildConfig.SUSCRIPCIONES_URL)

    val usuarioRepository: UsuarioRepository =
        RemoteUsuarioRepository(context, usuariosRetrofit.create(UsuarioApi::class.java), archivoRepository)
    val recetaRepository: RecetaRepository =
        RemoteRecetaRepository(catalogoRetrofit.create(RecetaApi::class.java), archivoRepository)
    val productoRepository: ProductoRepository =
        RemoteProductoRepository(catalogoRetrofit.create(ProductoApi::class.java), archivoRepository)
    val suscripcionRepository: SuscripcionRepository =
        RemoteSuscripcionRepository(suscripcionesRetrofit.create(SuscripcionApi::class.java))

    // API externa (TheMealDB): no se mezcla con los microservicios propios.
    private val mealDbRetrofit = RetrofitClient.crear(MEALDB_URL)

    val recetaMundoRepository: RecetaMundoRepository =
        RemoteRecetaMundoRepository(mealDbRetrofit.create(MealDbApi::class.java))

    private companion object {
        const val MEALDB_URL = "https://www.themealdb.com/api/json/v1/1/"
    }
}
