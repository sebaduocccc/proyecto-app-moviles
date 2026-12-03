package com.mastermartini.data.repository

import com.mastermartini.data.model.Plan
import com.mastermartini.data.model.Suscripcion

interface SuscripcionRepository {

    suspend fun getPlanes(): List<Plan>

    suspend fun getSuscripcion(usuarioId: Int): Suscripcion?

    suspend fun esPro(usuarioId: Int): Boolean

    suspend fun suscribir(usuarioId: Int, plan: String): Suscripcion

    suspend fun cancelar(suscripcionId: Int): Suscripcion
}
