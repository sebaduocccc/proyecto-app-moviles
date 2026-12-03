package com.mastermartini.ui.mundodetalle

import com.mastermartini.data.model.RecetaMundoDetalle

data class MundoDetalleUiState(

    val isLoading: Boolean = true,

    val receta: RecetaMundoDetalle? = null,

    val errorMessage: String? = null,

)
