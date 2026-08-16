package com.greencore.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object TemperaturaApi {
    // Coordenadas de Managua por ahora — más adelante lo cambiamos por la ubicación real del sensor
    suspend fun obtenerTemperaturaActual(): Double? = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://api.open-meteo.com/v1/forecast?latitude=12.1364&longitude=-86.2514&current=temperature_2m")
            val conexion = url.openConnection() as HttpURLConnection
            conexion.requestMethod = "GET"
            conexion.connectTimeout = 5000

            val respuesta = conexion.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(respuesta)
            val actual = json.getJSONObject("current")
            actual.getDouble("temperature_2m")
        } catch (e: Exception) {
            null
        }
    }
}

