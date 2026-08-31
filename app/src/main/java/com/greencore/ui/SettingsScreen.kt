package com.greencore.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    darkModeActivado: Boolean,
    onDarkModeCambiado: (Boolean) -> Unit,
    notificacionesActivadas: Boolean,
    onNotificacionesCambiado: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(text = "Configuraciones", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Personalizá cómo se ve y se comporta tu app",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        TarjetaOpcion(
            icono = Icons.Default.DarkMode,
            titulo = "Modo oscuro",
            checked = darkModeActivado,
            onCheckedChange = onDarkModeCambiado
        )

        Spacer(modifier = Modifier.height(12.dp))

        TarjetaOpcion(
            icono = Icons.Default.Notifications,
            titulo = "Notificaciones",
            checked = notificacionesActivadas,
            onCheckedChange = onNotificacionesCambiado
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Info, contentDescription = "Acerca de")
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("GreenCore", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Proyecto para Hackathon Nicaragua 2026",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaOpcion(
    icono: ImageVector,
    titulo: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icono, contentDescription = titulo)
                Spacer(modifier = Modifier.width(12.dp))
                Text(titulo)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}