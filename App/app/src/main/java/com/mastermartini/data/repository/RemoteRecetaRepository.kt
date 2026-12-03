package com.mastermartini.data.repository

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
    private val archivos: ArchivoRepository,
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
        val nueva = prepararImagenes(receta)
        llamarApi { api.actualizar(receta.id, nueva) }
        refrescarSinFallar()
    }

    override suspend fun eliminarReceta(receta: Receta) {
        llamarApi { api.eliminar(receta.id) }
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
        imageUri = archivos.subirSiEsLocal(receta.imageUri, CARPETA_IMAGENES),
        pasos = receta.pasos.map { it.copy(imageUri = archivos.subirSiEsLocal(it.imageUri, CARPETA_IMAGENES)) }
    )
}
