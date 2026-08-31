package com.greencore.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.greencore.data.ClimaActual
import com.greencore.data.Preferencias
import com.greencore.data.SensorEsp32Api
import com.greencore.data.TemperaturaApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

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
    var valorLuz by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        clima = TemperaturaApi.obtenerClimaActual()
        cargando = false
    }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        while (true) {
            val codigo = Preferencias.obtenerCodigoDispositivo(context)
            valorLuz = if (codigo != null) SensorEsp32Api.obtenerValorLuz(codigo) else null
            delay(2000)
        }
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

        val estadoPagerSalud = rememberPagerState(initialPage = 1, pageCount = { 3 })

        HorizontalPager(
            state = estadoPagerSalud,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 64.dp),
            pageSpacing = 16.dp
        ) { pagina ->
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                when (pagina) {
                    0 -> {
                        val (estadoTexto, estadoColor) = estadoDireccional(clima?.temperatura, 20.0..30.0)
                        CirculoSensor(
                            titulo = "Temperatura",
                            valorTexto = if (cargando) "..." else clima?.temperatura?.let { "$it°C" } ?: "Sin datos",
                            porcentaje = porcentajeCercania(clima?.temperatura, rangoIdeal = 20.0..30.0, maximoEscala = 45.0),
                            tamano = 90.dp,
                            estado = if (cargando) null else estadoTexto,
                            colorEstado = estadoColor
                        )
                    }
                    1 -> CirculoSensor(
                        titulo = "Salud general",
                        valorTexto = "Próximamente",
                        porcentaje = 0f,
                        tamano = 140.dp
                    )
                    2 -> {
                        val (estadoTexto, estadoColor) = estadoDireccional(clima?.humedad, 40.0..60.0)
                        CirculoSensor(
                            titulo = "Humedad del aire",
                            valorTexto = if (cargando) "..." else clima?.humedad?.let { "$it%" } ?: "Sin datos",
                            porcentaje = porcentajeCercania(clima?.humedad, rangoIdeal = 40.0..60.0, maximoEscala = 100.0),
                            tamano = 90.dp,
                            estado = if (cargando) null else estadoTexto,
                            colorEstado = estadoColor
                        )
                    }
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
            val (estadoLuzTexto, estadoLuzColor) = estadoLuz(valorLuz)
            TarjetaSensor(
                icono = Icons.Default.WbSunny,
                titulo = "Luz solar",
                valorTexto = valorLuz?.let { "$it" } ?: "Sin datos",
                porcentaje = valorLuz?.let { (it / 4095f).coerceIn(0f, 1f) } ?: 0f,
                estado = if (valorLuz != null) estadoLuzTexto else null,
                colorEstado = estadoLuzColor
            )
        }
    }
}

@Composable
private fun CirculoSensor(
    titulo: String,
    valorTexto: String,
    porcentaje: Float,
    tamano: Dp = 100.dp,
    estado: String? = null,
    colorEstado: Color = MaterialTheme.colorScheme.primary
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(tamano)) {
            CircularProgressIndicator(
                progress = { porcentaje },
                modifier = Modifier.fillMaxSize(),
                strokeWidth = 8.dp
            )
            Text(
                text = valorTexto,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(titulo, style = MaterialTheme.typography.bodyMedium)
        if (estado != null) {
            Text(
                text = estado,
                style = MaterialTheme.typography.labelSmall,
                color = colorEstado,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Tarjeta con ícono, para sensores que sí tienen dato real (como Luz solar)
@Composable
private fun TarjetaSensor(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    valorTexto: String,
    porcentaje: Float,
    estado: String?,
    colorEstado: Color
) {
    Card(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icono, contentDescription = titulo, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(titulo, style = MaterialTheme.typography.bodyMedium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(valorTexto, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    if (estado != null) {
                        Text(estado, style = MaterialTheme.typography.labelSmall, color = colorEstado)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { porcentaje },
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
        }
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

// Traduce un valor + su rango ideal a una palabra y color de estado
private fun estadoDireccional(valor: Double?, rangoIdeal: ClosedRange<Double>): Pair<String, Color> {
    if (valor == null) return "Sin datos" to Color.Gray
    return when {
        valor in rangoIdeal -> "Ideal" to Color(0xFF4CAF50)
        valor < rangoIdeal.start -> "Baja" to Color(0xFFFFC107)
        else -> "Alta" to Color(0xFFFF7043)
    }
}

// Traduce el valor crudo de luz (0-4095) a una etiqueta cualitativa
private fun estadoLuz(valor: Int?): Pair<String, Color> {
    if (valor == null) return "Sin datos" to Color.Gray
    return when {
        valor in 0..1365 -> "mucha luz" to Color(0xFFFF7043)      // 0-1365
        valor in 1366..2730 -> "Luz moderada" to Color(0xFF4CAF50) // 1366-2730
        valor in 2731..4095 -> "poca luz" to Color(0xFFFFC107)     // 2731-4095
        else -> "Sin datos" to Color.Gray
    }
}

private fun Modifier.clickableNota(onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(onClick = onClick))