package com.mastermartini.ui.recetadetalle

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mastermartini.MasterMartiniApp

val RecetaDetalleViewModelFactory: ViewModelProvider.Factory = viewModelFactory {

    initializer {
        val app = this[APPLICATION_KEY] as MasterMartiniApp

        RecetaDetalleViewModel(
            savedStateHandle = createSavedStateHandle(),
            repository = app.container.recetaRepository,
            usuarioRepository = app.container.usuarioRepository,
            suscripcionRepository = app.container.suscripcionRepository,
        )
    }
}
