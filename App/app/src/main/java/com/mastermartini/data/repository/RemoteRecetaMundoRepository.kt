package com.mastermartini.data.repository

import com.mastermartini.data.model.RecetaMundo
import com.mastermartini.data.model.RecetaMundoDetalle
import com.mastermartini.data.remote.api.MealDbApi
import com.mastermartini.data.remote.dto.aRecetaMundo
import com.mastermartini.data.remote.dto.aRecetaMundoDetalle
import com.mastermartini.data.remote.llamarApi

class RemoteRecetaMundoRepository(
    private val api: MealDbApi,
) : RecetaMundoRepository {

    override suspend fun getPostres(): List<RecetaMundo> =
        llamarApi { api.porCategoria(CATEGORIA_POSTRES) }
            .meals.orEmpty()
            .map { it.aRecetaMundo() }

    override suspend fun getDetalle(id: String): RecetaMundoDetalle? =
        llamarApi { api.detalle(id) }
            .meals?.firstOrNull()
            ?.aRecetaMundoDetalle()

    private companion object {
        const val CATEGORIA_POSTRES = "Dessert"
    }
}
