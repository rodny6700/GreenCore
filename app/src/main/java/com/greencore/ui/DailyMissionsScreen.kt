package com.greencore.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.greencore.data.Preferencias
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

data class Mission(
    val id: Int,
    val name: String,
    val icon: ImageVector,
    val completed: Boolean
)

@Composable
fun MissionCard(mission: Mission) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = mission.icon,
            contentDescription = mission.name,
            modifier = Modifier.size(24.dp)
        )

        Text(
            text = mission.name,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        )

        Icon(
            imageVector = if (mission.completed) Icons.Default.Check else Icons.Default.Close,
            contentDescription = if (mission.completed) "Completada" else "No completada"
        )
    }
}

@Composable
fun DailyMissionsScreen() {
    val missions = listOf(
        Mission(1, "Humedad de tierra en rango", Icons.Default.WaterDrop, true),
        Mission(2, "Luz suficiente hoy", Icons.Default.WbSunny, false),
        Mission(3, "Aire sin gases anómalos", Icons.Default.Air, true),
        Mission(4, "Nivel de agua correcto", Icons.Default.Waves, false)
    )

    val context = LocalContext.current
    var racha by remember { mutableStateOf(Preferencias.obtenerRacha(context)) }
    var ultimaMarca by remember { mutableStateOf(Preferencias.obtenerUltimaMarca(context)) }

    val ventanaMs = 60_000L // 1 minuto: cada cuánto se puede volver a marcar
    val limiteMs = 120_000L // 2 minutos: si pasa más de esto sin marcar, se reinicia

    LaunchedEffect(Unit) {
        val ahora = System.currentTimeMillis()
        if (ultimaMarca != 0L && ahora - ultimaMarca > limiteMs) {
            racha = 0
            Preferencias.guardarRacha(context, 0)
        }
    }

    val tiempoRestante = (ventanaMs - (System.currentTimeMillis() - ultimaMarca)).coerceAtLeast(0)
    val puedeMarcar = ultimaMarca == 0L || tiempoRestante == 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "🔥 $racha día(s) de racha",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val ahora = System.currentTimeMillis()
                racha += 1
                ultimaMarca = ahora
                Preferencias.guardarRacha(context, racha)
                Preferencias.guardarUltimaMarca(context, ahora)
            },
            enabled = puedeMarcar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (puedeMarcar) "Marcar día completado" else "Ya marcado, esperá 1 min")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Misiones de hoy", fontSize = 20.sp)

        Spacer(modifier = Modifier.height(16.dp))
        StreakRow(streakDays = listOf(true, true, false, true, true, true, false))
        Spacer(modifier = Modifier.height(16.dp))

        missions.forEach { mission ->
            MissionCard(mission = mission)
        }
    }
}

@Composable
fun StreakRow(streakDays: List<Boolean>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        streakDays.forEach { completed ->
            Icon(
                imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (completed) "Día cumplido" else "Día no cumplido",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}