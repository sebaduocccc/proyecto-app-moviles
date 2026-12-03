package com.mastermartini.ui.mundodetalle

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MundoDetalleRoute(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,

    viewModel: MundoDetalleViewModel = viewModel(factory = MundoDetalleViewModelFactory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MundoDetalleScreen(
        uiState = uiState,
        onClose = onClose,
        onRetry = viewModel::cargar,
        modifier = modifier,
    )
}
