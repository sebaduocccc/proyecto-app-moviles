package com.mastermartini.data.repository

import com.mastermartini.data.local.ImageStorage
import com.mastermartini.data.model.Receta
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.remote.api.RecetaApi
import com.mastermartini.data.remote.llamarApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow

class RemoteRecetaRepository(
    private val api: RecetaApi,
    private val imageStorage: ImageStorage,
) : RecetaRepository {

    private val cache = MutableStateFlow<List<Receta>?>(null)

    override val recetas: Flow<List<Receta>> = flow {
        refrescar()
        emitAll(cache.filterNotNull())
    }

    override suspend fun getReceta(id: Int): Receta? =
        try {
            llamarApi { api.obtener(id) }
        } catch (e: ApiException) {
            if (e.codigo == 404) null else throw e
        }

    override suspend fun getRecetas(ids: List<Int>): List<Receta> {
        if (ids.isEmpty()) return emptyList()
        val encontradas = llamarApi { api.listar(ids.joinToString(",")) }
        return ids.mapNotNull { id -> encontradas.find { it.id == id } }
    }

    override suspend fun crearReceta(receta: Receta): Receta {
        val creada = llamarApi { api.crear(prepararImagenes(receta)) }
        refrescarSinFallar()
        return creada
    }

    override suspend fun actualizarReceta(receta: Receta) {
        val anterior = getReceta(receta.id)
        val nueva = prepararImagenes(receta)
        llamarApi { api.actualizar(receta.id, nueva) }

        if (anterior != null) {
            val siguenEnUso = imagenesDe(nueva).toSet()
            imagenesDe(anterior)
                .filter { it !in siguenEnUso }
                .forEach { imageStorage.borrar(it) }
        }
        refrescarSinFallar()
    }

    override suspend fun eliminarReceta(receta: Receta) {
        llamarApi { api.eliminar(receta.id) }
        imagenesDe(receta).forEach { imageStorage.borrar(it) }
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

    private suspend fun prepararImagenes(receta: Receta): Receta = receta.copy(
        imageUri = imageStorage.importar(receta.imageUri),
        pasos = receta.pasos.map { it.copy(imageUri = imageStorage.importar(it.imageUri)) }
    )

    private fun imagenesDe(receta: Receta): List<String> =
        listOfNotNull(receta.imageUri) + receta.pasos.mapNotNull { it.imageUri }
}
