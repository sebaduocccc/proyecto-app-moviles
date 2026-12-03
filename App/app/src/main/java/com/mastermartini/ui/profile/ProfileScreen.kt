package com.mastermartini.ui.profile

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Star
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mastermartini.R
import com.mastermartini.ui.theme.Gold
import com.mastermartini.ui.theme.MasterMartiniTheme
import com.mastermartini.ui.theme.SoftBlack
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.mastermartini.components.ProBadge
import com.mastermartini.components.ProfileImage

import com.mastermartini.ui.navigation.AppScreens


@Composable
fun ProfileScreen(
    navController: NavController,
    name: String,
    lastName: String,
    username: String,
    imageUri: Uri? = null,
    esAdmin: Boolean = false,
    esInvitado: Boolean = false,
    esPro: Boolean = false,
    onAdminClick: () -> Unit = {},
    onSuscripcionClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        ProfileContent(
            name = name,
            lastName = lastName,
            username = username,
            imageUri = imageUri,
            esAdmin = esAdmin,
            esInvitado = esInvitado,
            esPro = esPro,
            onAdminClick = onAdminClick,
            onSuscripcionClick = onSuscripcionClick,
            navController = navController,
            onLogoutClick = onLogoutClick,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun ProfileContent(
    navController: NavController,
    modifier: Modifier = Modifier,
    name: String,
    lastName: String,
    username: String,
    imageUri: Uri? = null,
    esAdmin: Boolean = false,
    esInvitado: Boolean = false,
    esPro: Boolean = false,
    onAdminClick: () -> Unit = {},
    onSuscripcionClick: () -> Unit = {},
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = "Logo de Master Martini",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(56.dp)
                .align(Alignment.CenterHorizontally)
        )

        Text(
            text = "Mi perfil",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (esInvitado) {
                    Text(
                        text = "Has iniciado sesión como invitado",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Inicia sesión o crea una cuenta para poder editar tu perfil.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onLogoutClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Volver a inicio de sesión")
                    }
                } else {
                    ProfileImage(imageUri = imageUri)

                    Text(
                        text = "$name $lastName",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "@$username",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (esPro) {
                        ProBadge()
                    }

                    Button(
                        onClick = {
                            navController.navigate(AppScreens.editProfileScreen.route)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Editar perfil")
                    }

                    Button(
                        onClick = onSuscripcionClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = SoftBlack
                        )
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (esPro) "Mi suscripción PRO" else "Hazte PRO")
                    }

                    if (esAdmin) {
                        Button(
                            onClick = onAdminClick,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SoftBlack,
                                contentColor = Gold
                            )
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Panel de administración")
                        }
                    }

                    OutlinedButton(
                        onClick = onLogoutClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cerrar sesión")
                    }
                }
            }
        }

        Text(
            text = "Últimas recetas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        RecetaCard()
    }
}
@Composable
fun RecetaCard() {

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Column {
            Image(
                painter = painterResource(R.drawable.pastelchocolate),
                contentDescription = "Pastel Chocolate",
                contentScale = ContentScale.Crop,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(20.dp))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pastel De Chocolate",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Hecho por Vicente",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun ProfilePreview() {
    MasterMartiniTheme {
        ProfileScreen(
            //Nombres solo son placeholders
            name = "Nombre",
            lastName = "Apellido",
            username = "NombreUsuario",
            navController = rememberNavController()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileInvitadoPreview() {
    MasterMartiniTheme {
        ProfileScreen(
            //Nombres solo son placeholders
            name = "",
            lastName = "",
            username = "",
            esInvitado = true,
            navController = rememberNavController()
        )
    }
}
