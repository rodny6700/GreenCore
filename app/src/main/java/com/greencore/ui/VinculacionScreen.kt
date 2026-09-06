package com.greencore.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api
import com.greencore.data.Preferencias
import com.greencore.data.SensorEsp32Api
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VinculacionScreen() {
    val context = LocalContext.current
    val corrutina = rememberCoroutineScope()

    // ✅ Ahora trata cadenas vacías como "no vinculado"
    val codigoGuardado = Preferencias.obtenerCodigoDispositivo(context)
    var codigoVinculado by remember {
        mutableStateOf(if (codigoGuardado.isNullOrBlank()) null else codigoGuardado)
    }
    var codigoUnico by remember { mutableStateOf("") }
    var tipoPlantaExpandido by remember { mutableStateOf(false) }
    var tipoPlantaSeleccionada by remember { mutableStateOf("Selecciona un tipo") }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var esError by remember { mutableStateOf(false) }
    var validando by remember { mutableStateOf(false) }

    val tiposDePlanta = listOf("Tomate", "Lechuga", "Chile", "Frijol", "Café", "Otro")

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Vinculación", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        if (codigoVinculado != null) {
            // Ya hay un dispositivo vinculado
            Text("Dispositivo vinculado:", style = MaterialTheme.typography.bodyMedium)
            Text(codigoVinculado ?: "", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // ✅ Al desvincular, guardamos null explícitamente
                    Preferencias.guardarCodigoDispositivo(context, null)
                    codigoVinculado = null
                    mensaje = null
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Desvincular")
            }
        } else {
            // No hay dispositivo vinculado: mostramos el formulario
            OutlinedTextField(
                value = codigoUnico,
                onValueChange = { codigoUnico = it; mensaje = null },
                label = { Text("Código único (SIU)") },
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
                onClick = {
                    if (codigoUnico.isBlank()) {
                        mensaje = "Ingresá un código antes de vincular"
                        esError = true
                    } else {
                        validando = true
                        mensaje = null
                        corrutina.launch {
                            val valido = SensorEsp32Api.existeDispositivo(codigoUnico.trim())
                            validando = false
                            if (valido) {
                                Preferencias.guardarCodigoDispositivo(context, codigoUnico.trim())
                                codigoVinculado = codigoUnico.trim()
                                mensaje = "¡Dispositivo vinculado!"
                                esError = false
                            } else {
                                mensaje = "Código inválido"
                                esError = true
                            }
                        }
                    }
                },
                enabled = !validando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (validando) "Verificando..." else "Vincular")
            }
        }

        mensaje?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = if (esError) Color.Red else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}