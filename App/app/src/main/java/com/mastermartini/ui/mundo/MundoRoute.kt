package com.mastermartini.ui.mundo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MundoRoute(
    onRecetaClick: (String) -> Unit,
    modifier: Modifier = Modifier,

    viewModel: MundoViewModel = viewModel(factory = MundoViewModelFactory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MundoScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onRecetaClick = onRecetaClick,
        onRetry = viewModel::cargar,
        modifier = modifier,
    )
}
