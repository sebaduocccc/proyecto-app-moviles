package com.mastermartini.data.repository

import com.mastermartini.data.model.Plan
import com.mastermartini.data.model.Suscripcion
import com.mastermartini.data.remote.ApiException
import com.mastermartini.data.remote.api.SuscripcionApi
import com.mastermartini.data.remote.dto.SuscripcionRequestDto
import com.mastermartini.data.remote.llamarApi

class RemoteSuscripcionRepository(
    private val api: SuscripcionApi,
) : SuscripcionRepository {

    override suspend fun getPlanes(): List<Plan> =
        llamarApi { api.planes() }

    override suspend fun getSuscripcion(usuarioId: Int): Suscripcion? =
        try {
            llamarApi { api.obtenerPorUsuario(usuarioId) }
        } catch (e: ApiException) {
            if (e.codigo == 404) null else throw e
        }

    override suspend fun esPro(usuarioId: Int): Boolean =
        getSuscripcion(usuarioId)?.activa == true

    override suspend fun suscribir(usuarioId: Int, plan: String): Suscripcion =
        llamarApi { api.suscribir(SuscripcionRequestDto(usuarioId, plan)) }

    override suspend fun cancelar(suscripcionId: Int): Suscripcion =
        llamarApi { api.cancelar(suscripcionId) }
}
