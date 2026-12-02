package com.mastermartini.data.repository

import com.mastermartini.data.local.ImageStorage
import com.mastermartini.data.model.Producto
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.remote.api.ProductoApi
import com.mastermartini.data.remote.llamarApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow

class RemoteProductoRepository(
    private val api: ProductoApi,
    private val imageStorage: ImageStorage,
) : ProductoRepository {

    private val cache = MutableStateFlow<List<Producto>?>(null)

    override val productos: Flow<List<Producto>> = flow {
        refrescar()
        emitAll(cache.filterNotNull())
    }

    override suspend fun getProducto(id: Int): Producto? =
        try {
            llamarApi { api.obtener(id) }
        } catch (e: ApiException) {
            if (e.codigo == 404) null else throw e
        }

    override suspend fun crearProducto(producto: Producto): Producto {
        val nuevo = producto.copy(imageUri = imageStorage.importar(producto.imageUri))
        val creado = llamarApi { api.crear(nuevo) }
        refrescarSinFallar()
        return creado
    }

    override suspend fun actualizarProducto(producto: Producto) {
        val anterior = getProducto(producto.id)
        val nuevo = producto.copy(imageUri = imageStorage.importar(producto.imageUri))
        llamarApi { api.actualizar(producto.id, nuevo) }

        if (anterior != null && anterior.imageUri != nuevo.imageUri) {
            imageStorage.borrar(anterior.imageUri)
        }
        refrescarSinFallar()
    }

    override suspend fun eliminarProducto(producto: Producto) {
        llamarApi { api.eliminar(producto.id) }
        imageStorage.borrar(producto.imageUri)
        refrescarSinFallar()
    }

    private suspend fun refrescar() {
        cache.value = llamarApi { api.listar() }
    }

    private suspend fun refrescarSinFallar() {
        try {
            refrescar()
        } catch (e: ApiException) {
            return
        }
    }
}
