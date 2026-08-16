package com.greencore.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VinculacionScreen() {
    var codigoUnico by remember { mutableStateOf("") }
    var tipoPlantaExpandido by remember { mutableStateOf(false) }
    var tipoPlantaSeleccionada by remember { mutableStateOf("Selecciona un tipo") }

    val tiposDePlanta = listOf("Tomate", "Lechuga", "Chile", "Frijol", "Café", "Otro")

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Vinculación", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = codigoUnico,
            onValueChange = { codigoUnico = it },
            label = { Text("Código único (SUI)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = tipoPlantaExpandido,
            onExpandedChange = { tipoPlantaExpandido = it }
        ) {
            OutlinedTextField(
                value = tipoPlantaSeleccionada,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipo de planta") },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = tipoPlantaExpandido,
                onDismissRequest = { tipoPlantaExpandido = false }
            ) {
                tiposDePlanta.forEach { tipo ->
                    DropdownMenuItem(
                        text = { Text(tipo) },
                        onClick = {
                            tipoPlantaSeleccionada = tipo
                            tipoPlantaExpandido = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { /* Más adelante: conectar con el backend real */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Vincular")
        }
    }
}

