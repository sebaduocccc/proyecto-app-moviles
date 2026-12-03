package com.mastermartini.ui.suscripcion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SuscripcionRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,

    viewModel: SuscripcionViewModel = viewModel(factory = SuscripcionViewModelFactory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SuscripcionScreen(
        uiState = uiState,
        onSuscribir = viewModel::suscribir,
        onCancelar = viewModel::cancelar,
        onReintentar = viewModel::cargar,
        onMensajeMostrado = viewModel::onMensajeMostrado,
        onBack = onBack,
        modifier = modifier,
    )
}
