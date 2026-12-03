package com.mastermartini.ui.suscripcion

import com.mastermartini.data.model.Plan
import com.mastermartini.data.model.Suscripcion

data class SuscripcionUiState(

    val isLoading: Boolean = true,

    val esInvitado: Boolean = false,

    val planes: List<Plan> = emptyList(),

    val suscripcion: Suscripcion? = null,

    val procesando: Boolean = false,

    val errorMessage: String? = null,

    val mensaje: String? = null,

) {
    val esPro: Boolean get() = suscripcion?.activa == true
}
