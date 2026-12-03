package com.mastermartini.ui.mundo

import com.mastermartini.data.model.RecetaMundo

data class MundoUiState(

    val isLoading: Boolean = true,

    val recetas: List<RecetaMundo> = emptyList(),

    val query: String = "",

    val errorMessage: String? = null,

)
