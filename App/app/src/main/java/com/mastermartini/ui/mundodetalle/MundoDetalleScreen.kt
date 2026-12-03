package com.mastermartini.ui.mundodetalle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mastermartini.components.ErrorConReintento
import com.mastermartini.data.model.RecetaMundoDetalle
import com.mastermartini.ui.theme.Background
import com.mastermartini.ui.theme.MasterMartiniTheme
import com.mastermartini.ui.theme.RecetaTextSoft

@Composable
fun MundoDetalleScreen(
    uiState: MundoDetalleUiState,
    onClose: () -> Unit,
    onRetry: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val receta = uiState.receta

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        when {
            uiState.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

            receta == null -> ErrorConReintento(
                mensaje = uiState.errorMessage ?: "Receta no encontrada",
                onRetry = onRetry,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            )

            else -> Contenido(receta)
        }

        IconButton(
            onClick = onClose,
            shape = RoundedCornerShape(8.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = Color(0xFFEDEDED).copy(alpha = 0.9f),
                contentColor = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Cerrar", modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
private fun Contenido(receta: RecetaMundoDetalle) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        AsyncImage(
            model = receta.imagenUrl,
            contentDescription = receta.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
        )

        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(15.dp)
            ) {
                Text(
                    text = receta.nombre,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = listOfNotNull(receta.pais, receta.categoria).joinToString(" · "),
                    color = Color.Gray
                )
                Titulo("Ingredientes")
                receta.ingredientes.forEach { ingrediente ->
                    Text("• $ingrediente", color = RecetaTextSoft)
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Titulo("Preparación")
            Text(receta.instrucciones, color = MaterialTheme.colorScheme.onBackground)
            Text(
                text = "Fuente: TheMealDB",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun Titulo(texto: String) {
    Text(
        text = texto,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Preview(showBackground = true)
@Composable
fun MundoDetallePreview() {
    MasterMartiniTheme {
        MundoDetalleScreen(
            uiState = MundoDetalleUiState(
                isLoading = false,
                receta = RecetaMundoDetalle(
                    id = "1",
                    nombre = "Alfajores",
                    imagenUrl = null,
                    pais = "Argentina",
                    categoria = "Dessert",
                    ingredientes = listOf("200g Cornflour", "100g Butter", "1 tin Dulce de leche"),
                    instrucciones = "Mix the cornflour and butter...",
                ),
            ),
            onClose = {},
        )
    }
}
