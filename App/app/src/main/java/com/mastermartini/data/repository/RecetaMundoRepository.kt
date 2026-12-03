package com.mastermartini.data.repository

import com.mastermartini.data.model.RecetaMundo
import com.mastermartini.data.model.RecetaMundoDetalle

interface RecetaMundoRepository {

    suspend fun getPostres(): List<RecetaMundo>

    suspend fun getDetalle(id: String): RecetaMundoDetalle?
}
