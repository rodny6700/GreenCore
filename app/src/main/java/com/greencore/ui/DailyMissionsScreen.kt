package com.greencore.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.greencore.data.Preferencias
import kotlinx.coroutines.delay

data class Mission(
    val id: Int,
    val name: String,
    val icon: ImageVector,
    val comoCompletarla: String
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MissionCard(mission: Mission, completada: Boolean, onToggle: () -> Unit, onLongPress: (Mission) -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggle,
                    onLongClick = { onLongPress(mission) }
                ),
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
                imageVector = if (completada) Icons.Default.Check else Icons.Default.Close,
                contentDescription = if (completada) "Completada" else "No completada"
            )
        }
    }
}

@Composable
fun DailyMissionsScreen() {
    val missions = listOf(
        Mission(
            1, "Humedad de tierra en rango", Icons.Default.WaterDrop,
            "Tocá para confirmar que revisaste la tierra hoy y está ni muy seca ni muy húmeda (ideal: 40%-60%). Por ahora se confirma a mano, mientras integramos el sensor."
        ),
        Mission(
            2, "Luz suficiente hoy", Icons.Default.WbSunny,
            "Tocá para confirmar que tu planta recibió suficiente luz solar hoy, según lo que veas en el sensor de luz de Inicio."
        ),
        Mission(
            3, "Aire sin gases anómalos", Icons.Default.Air,
            "Tocá para confirmar que no notaste nada raro en el ambiente cerca de la planta hoy. Por ahora se confirma a mano, mientras integramos el sensor."
        ),
        Mission(
            4, "Nivel de agua correcto", Icons.Default.Waves,
            "Tocá para confirmar que regaste tu planta lo necesario hoy, sin excederte."
        )
    )

    val context = LocalContext.current
    var racha by remember { mutableStateOf(Preferencias.obtenerRacha(context)) }
    var ultimaMarca by remember { mutableStateOf(Preferencias.obtenerUltimaMarca(context)) }
    var ahoraTick by remember { mutableStateOf(System.currentTimeMillis()) }
    var misionSeleccionada by remember { mutableStateOf<Mission?>(null) }
    var yaContadaHoy by remember { mutableStateOf(false) } // evita sumar la racha más de una vez seguida

    val estadoMisiones = remember {
        mutableStateMapOf<Int, Boolean>().apply { missions.forEach { put(it.id, false) } }
    }

    val limiteMs = 20_000L // tiempo de prueba: si pasa esto sin completar todas, se resetea

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            ahoraTick = System.currentTimeMillis()
            if (ultimaMarca != 0L && ahoraTick - ultimaMarca > limiteMs && racha != 0) {
                racha = 0
                Preferencias.guardarRacha(context, 0)
            }
        }
    }

    // Se llama cada vez que se toca una misión; decide si hay que sumar la racha
    fun alternarMision(id: Int) {
        estadoMisiones[id] = !(estadoMisiones[id] ?: false)
        val todasCompletas = missions.all { estadoMisiones[it.id] == true }

        if (todasCompletas && !yaContadaHoy) {
            val ahora = System.currentTimeMillis()
            racha += 1
            ultimaMarca = ahora
            yaContadaHoy = true
            Preferencias.guardarRacha(context, racha)
            Preferencias.guardarUltimaMarca(context, ahora)
        } else if (!todasCompletas) {
            yaContadaHoy = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "🔥 $racha día(s) de racha",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))
        StreakRow(streakDays = List(7) { false })
        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Misiones de hoy", fontSize = 20.sp)
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            missions.forEach { mission ->
                MissionCard(
                    mission = mission,
                    completada = estadoMisiones[mission.id] ?: false,
                    onToggle = { alternarMision(mission.id) },
                    onLongPress = { misionSeleccionada = it }
                )
            }
        }
    }

    misionSeleccionada?.let { mision ->
        AlertDialog(
            onDismissRequest = { misionSeleccionada = null },
            title = { Text(mision.name) },
            text = { Text(mision.comoCompletarla) },
            confirmButton = {
                TextButton(onClick = { misionSeleccionada = null }) {
                    Text("Entendido")
                }
            }
        )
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