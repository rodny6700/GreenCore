package com.greencore.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@Composable
fun MainScreen(
    darkModeActivado: Boolean,
    onDarkModeCambiado: (Boolean) -> Unit,
    notificacionesActivadas: Boolean,
    onNotificacionesCambiado: (Boolean) -> Unit
) {
    var pestanaSeleccionada by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pestanaSeleccionada == 0,
                    onClick = { pestanaSeleccionada = 0 },
                    icon = { Text("🏠") },
                    label = { Text("Inicio") }
                )
                NavigationBarItem(
                    selected = pestanaSeleccionada == 1,
                    onClick = { pestanaSeleccionada = 1 },
                    icon = { Text("👤") },
                    label = { Text("Cuenta") }
                )
                NavigationBarItem(
                    selected = pestanaSeleccionada == 2,
                    onClick = { pestanaSeleccionada = 2 },
                    icon = { Text("🔗") },
                    label = { Text("Vinculación") }
                )
                NavigationBarItem(
                    selected = pestanaSeleccionada == 3,
                    onClick = { pestanaSeleccionada = 3 },
                    icon = { Text("⚙️") },
                    label = { Text("Opciones") }
                )
            }
        }
    ) { paddingInterno ->
        Box(modifier = Modifier.padding(paddingInterno)) {
            when (pestanaSeleccionada) {
                0 -> HomeScreen()
                1 -> AccountScreen()
                2 -> VinculacionScreen()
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