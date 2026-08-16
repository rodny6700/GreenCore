package com.greencore.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.greencore.data.TemperaturaApi

@Composable
fun HomeScreen() {
    var temperatura by remember { mutableStateOf<Double?>(null) }
    var cargando by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        temperatura = TemperaturaApi.obtenerTemperaturaActual()
        cargando = false
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🍃 1 día de racha", style = MaterialTheme.typography.bodyMedium)
            Text("GreenCore", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("🌱", style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TarjetaInfo(
                    titulo = "Temperatura",
                    valor = when {
                        cargando -> "Cargando..."
                        temperatura != null -> "${temperatura}°C"
                        else -> "Sin datos"
                    }
                )
            }
            item { TarjetaInfo(titulo = "Humedad del aire", valor = "Próximamente") }
            item { TarjetaInfo(titulo = "Humedad de tierra", valor = "Próximamente") }
            item { TarjetaInfo(titulo = "Calidad del aire", valor = "Próximamente") }
            item { TarjetaInfo(titulo = "Luz solar", valor = "Próximamente") }
            item { TarjetaInfo(titulo = "Salud general", valor = "Próximamente") }
        }
    }
}

@Composable
fun TarjetaInfo(titulo: String, valor: String) {
    Card(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(titulo, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(valor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

