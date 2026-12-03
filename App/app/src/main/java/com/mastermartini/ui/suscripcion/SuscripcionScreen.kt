package com.mastermartini.ui.suscripcion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mastermartini.components.ErrorConReintento
import com.mastermartini.components.FormErrorBanner
import com.mastermartini.components.LoadingButton
import com.mastermartini.components.ProBadge
import com.mastermartini.data.model.Plan
import com.mastermartini.data.model.Suscripcion
import com.mastermartini.ui.theme.Gold
import com.mastermartini.ui.theme.MasterMartiniTheme
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuscripcionScreen(
    uiState: SuscripcionUiState,

    onSuscribir: (String) -> Unit,
    onCancelar: () -> Unit,
    onReintentar: () -> Unit,
    onMensajeMostrado: () -> Unit,
    onBack: () -> Unit,

    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            onMensajeMostrado()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Master Martini PRO") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Encabezado()

            when {
                uiState.esInvitado -> AvisoInvitado()

                uiState.planes.isEmpty() && uiState.errorMessage != null ->
                    ErrorConReintento(mensaje = uiState.errorMessage, onRetry = onReintentar)

                uiState.esPro && uiState.suscripcion != null -> {
                    FormErrorBanner(message = uiState.errorMessage)
                    SuscripcionActiva(
                        suscripcion = uiState.suscripcion,
                        nombrePlan = uiState.planes.find { it.plan == uiState.suscripcion.plan }?.nombre
                            ?: uiState.suscripcion.plan,
                        procesando = uiState.procesando,
                        onCancelar = onCancelar,
                    )
                }

                else -> {
                    FormErrorBanner(message = uiState.errorMessage)
                    uiState.planes.forEach { plan ->
                        PlanCard(
                            plan = plan,
                            procesando = uiState.procesando,
                            onSuscribir = { onSuscribir(plan.plan) },
                        )
                    }
                    Text(
                        text = "Pago simulado: no se realiza ningún cobro real.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun Encabezado() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = Gold,
            modifier = Modifier.size(64.dp)
        )
        Text(
            text = "Desbloquea las recetas exclusivas de Master Martini",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        listOf(
            "Acceso a todas las recetas PRO",
            "Ingredientes, pasos y videos completos",
            "Cancela cuando quieras",
        ).forEach { beneficio ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(beneficio, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun AvisoInvitado() {
    TarjetaPro {
        Text(
            text = "Inicia sesión con tu cuenta para suscribirte a Master Martini PRO.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun PlanCard(plan: Plan, procesando: Boolean, onSuscribir: () -> Unit) {
    TarjetaPro {
        Text(plan.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            text = "${formatearPrecio(plan.precio)} / ${periodo(plan.meses)}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        LoadingButton(text = "Suscribirme", isLoading = procesando, onClick = onSuscribir)
    }
}

@Composable
private fun SuscripcionActiva(
    suscripcion: Suscripcion,
    nombrePlan: String,
    procesando: Boolean,
    onCancelar: () -> Unit,
) {
    var confirmarCancelacion by remember { mutableStateOf(false) }

    TarjetaPro {
        ProBadge()
        Text("¡Eres PRO!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Plan: $nombrePlan", style = MaterialTheme.typography.bodyLarge)
        Text(
            text = "Activa hasta el ${formatearFecha(suscripcion.fechaFin)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedButton(
            onClick = { confirmarCancelacion = true },
            enabled = !procesando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar suscripción")
        }
    }

    if (confirmarCancelacion) {
        AlertDialog(
            onDismissRequest = { confirmarCancelacion = false },
            title = { Text("Cancelar suscripción") },
            text = { Text("Perderás el acceso a las recetas PRO de inmediato. ¿Quieres continuar?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarCancelacion = false
                    onCancelar()
                }) {
                    Text("Sí, cancelar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCancelacion = false }) {
                    Text("Volver")
                }
            }
        )
    }
}

@Composable
private fun TarjetaPro(contenido: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            contenido()
        }
    }
}

private fun formatearPrecio(precio: Int): String =
    "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(precio)

private fun periodo(meses: Int): String = when (meses) {
    1 -> "mes"
    12 -> "año"
    else -> "$meses meses"
}

private fun formatearFecha(fecha: String): String =
    try {
        LocalDate.parse(fecha).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    } catch (e: Exception) {
        fecha
    }

private val planesDeEjemplo = listOf(
    Plan("MENSUAL", "PRO Mensual", 3990, 1),
    Plan("ANUAL", "PRO Anual", 39990, 12),
)

@Preview(showBackground = true)
@Composable
fun SuscripcionPlanesPreview() {
    MasterMartiniTheme {
        SuscripcionScreen(
            uiState = SuscripcionUiState(isLoading = false, planes = planesDeEjemplo),
            onSuscribir = {},
            onCancelar = {},
            onReintentar = {},
            onMensajeMostrado = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SuscripcionActivaPreview() {
    MasterMartiniTheme {
        SuscripcionScreen(
            uiState = SuscripcionUiState(
                isLoading = false,
                planes = planesDeEjemplo,
                suscripcion = Suscripcion(1, 2, "ANUAL", 39990, "ACTIVA", "2026-12-02", "2027-12-02", true),
            ),
            onSuscribir = {},
            onCancelar = {},
            onReintentar = {},
            onMensajeMostrado = {},
            onBack = {},
        )
    }
}
