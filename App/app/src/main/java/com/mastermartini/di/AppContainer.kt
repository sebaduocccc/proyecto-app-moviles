package com.mastermartini.di

import android.content.Context
import com.mastermartini.BuildConfig
import com.mastermartini.data.local.ImageStorage
import com.mastermartini.data.remote.RetrofitClient
import com.mastermartini.data.remote.api.ProductoApi
import com.mastermartini.data.remote.api.RecetaApi
import com.mastermartini.data.remote.api.SuscripcionApi
import com.mastermartini.data.remote.api.UsuarioApi
import com.mastermartini.data.repository.ProductoRepository
import com.mastermartini.data.repository.RecetaRepository
import com.mastermartini.data.repository.SuscripcionRepository
import com.mastermartini.data.repository.RemoteProductoRepository
import com.mastermartini.data.repository.RemoteRecetaRepository
import com.mastermartini.data.repository.RemoteSuscripcionRepository
import com.mastermartini.data.repository.RemoteUsuarioRepository
import com.mastermartini.data.repository.UsuarioRepository

class AppContainer(context: Context) {

    private val imageStorage = ImageStorage(context)

    private val usuariosRetrofit = RetrofitClient.crear(BuildConfig.USUARIOS_URL)
    private val catalogoRetrofit = RetrofitClient.crear(BuildConfig.CATALOGO_URL)
    private val suscripcionesRetrofit = RetrofitClient.crear(BuildConfig.SUSCRIPCIONES_URL)

    val usuarioRepository: UsuarioRepository =
        RemoteUsuarioRepository(context, usuariosRetrofit.create(UsuarioApi::class.java), imageStorage)
    val recetaRepository: RecetaRepository =
        RemoteRecetaRepository(catalogoRetrofit.create(RecetaApi::class.java), imageStorage)
    val productoRepository: ProductoRepository =
        RemoteProductoRepository(catalogoRetrofit.create(ProductoApi::class.java), imageStorage)
    val suscripcionRepository: SuscripcionRepository =
        RemoteSuscripcionRepository(suscripcionesRetrofit.create(SuscripcionApi::class.java))
}
