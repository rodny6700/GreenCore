package com.greencore.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.greencore.data.ClimaActual
import com.greencore.data.TemperaturaApi
import kotlinx.coroutines.launch
import kotlin.math.abs
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

private val notasUtiles = listOf(
    "Regá temprano en la mañana para reducir la evaporación.",
    "La humedad ideal de tierra para la mayoría de plantas es 40-60%.",
    "Evitá la luz solar directa muy fuerte en horas del mediodía.",
    "Revisá las hojas cada semana para detectar plagas a tiempo.",
    "El exceso de agua es más dañino que la falta de agua."
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen() {
    var clima by remember { mutableStateOf<ClimaActual?>(null) }
    var cargando by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        clima = TemperaturaApi.obtenerClimaActual()
        cargando = false
    }

    val estadoPager = rememberPagerState(pageCount = { notasUtiles.size })
    val corrutina = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(vertical = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🍃 1 día de racha", style = MaterialTheme.typography.bodyMedium)
            Text("GreenCore", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("🌱", style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Carrusel de notas: la del centro se ve grande, las de los costados achicadas
        HorizontalPager(
            state = estadoPager,
            contentPadding = PaddingValues(horizontal = 48.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { pagina ->
            val distanciaAlCentro = estadoPager.currentPageOffsetFraction + (pagina - estadoPager.currentPage)
            val escala = 1f - (0.25f * abs(distanciaAlCentro)).coerceIn(0f, 0.25f)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .graphicsLayer {
                        scaleX = escala
                        scaleY = escala
                    }
                    .then(
                        Modifier.clickableNota {
                            corrutina.launch { estadoPager.animateScrollToPage(pagina) }
                        }
                    )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = notasUtiles[pagina],
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Estado de sensores",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FilaSensor(
                titulo = "Temperatura",
                valorTexto = if (cargando) "Cargando..." else clima?.temperatura?.let { "$it°C" } ?: "Sin datos",
                porcentaje = porcentajeCercania(clima?.temperatura, rangoIdeal = 20.0..30.0, maximoEscala = 45.0)
            )
            FilaSensor(
                titulo = "Humedad del aire",
                valorTexto = if (cargando) "Cargando..." else clima?.humedad?.let { "$it%" } ?: "Sin datos",
                porcentaje = porcentajeCercania(clima?.humedad, rangoIdeal = 40.0..60.0, maximoEscala = 100.0)
            )
            FilaSensor(titulo = "Humedad de tierra", valorTexto = "Próximamente", porcentaje = 0f)
            FilaSensor(titulo = "Calidad del aire", valorTexto = "Próximamente", porcentaje = 0f)
            FilaSensor(titulo = "Luz solar", valorTexto = "Próximamente", porcentaje = 0f)
            FilaSensor(titulo = "Salud general", valorTexto = "Próximamente", porcentaje = 0f)
        }
    }
}

@Composable
private fun FilaSensor(titulo: String, valorTexto: String, porcentaje: Float) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(titulo, style = MaterialTheme.typography.bodyMedium)
            Text(valorTexto, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { porcentaje },
            modifier = Modifier.fillMaxWidth().height(6.dp)
        )
    }
}

// Calcula qué tan cerca está un valor de su rango ideal, como porcentaje de 0f a 1f
private fun porcentajeCercania(valor: Double?, rangoIdeal: ClosedRange<Double>, maximoEscala: Double): Float {
    if (valor == null) return 0f
    return when {
        valor in rangoIdeal -> 1f
        valor < rangoIdeal.start -> (valor / rangoIdeal.start).toFloat().coerceIn(0f, 1f)
        else -> (1f - ((valor - rangoIdeal.endInclusive) / (maximoEscala - rangoIdeal.endInclusive))).toFloat().coerceIn(0f, 1f)
    }
}

private fun Modifier.clickableNota(onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(onClick = onClick))