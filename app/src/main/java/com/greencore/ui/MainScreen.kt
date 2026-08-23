package com.greencore.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun MainScreen(
    darkModeActivado: Boolean,
    onDarkModeCambiado: (Boolean) -> Unit,
    notificacionesActivadas: Boolean,
    onNotificacionesCambiado: (Boolean) -> Unit,
    onCerrarSesion: () -> Unit
) {
    var pestanaSeleccionada by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pestanaSeleccionada == 0,
                    onClick = { pestanaSeleccionada = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = pestanaSeleccionada == 1,
                    onClick = { pestanaSeleccionada = 1 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Cuenta") },
                    label = { Text("Cuenta", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = pestanaSeleccionada == 2,
                    onClick = { pestanaSeleccionada = 2 },
                    icon = { Icon(Icons.Default.Link, contentDescription = "Vinculación") },
                    label = {
                        Text(
                            "Vincular",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
                NavigationBarItem(
                    selected = pestanaSeleccionada == 3,
                    onClick = { pestanaSeleccionada = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Opciones") },
                    label = { Text("Opciones", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = pestanaSeleccionada == 4,
                    onClick = { pestanaSeleccionada = 4 },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Misiones") },
                    label = { Text("Misiones", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
    ) { paddingInterno ->
        Box(modifier = Modifier.padding(paddingInterno)) {
            when (pestanaSeleccionada) {
                0 -> HomeScreen()
                1 -> AccountScreen(onCerrarSesion = onCerrarSesion)
                2 -> VinculacionScreen()
                4 -> DailyMissionsScreen()
                3 -> SettingsScreen(
                    darkModeActivado = darkModeActivado,
                    onDarkModeCambiado = onDarkModeCambiado,
                    notificacionesActivadas = notificacionesActivadas,
                    onNotificacionesCambiado = onNotificacionesCambiado
                )
            }
        }
    }
}