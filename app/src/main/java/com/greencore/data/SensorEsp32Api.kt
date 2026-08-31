package com.greencore.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object SensorEsp32Api {
    private const val FIREBASE_URL = "https://greencore-siu-default-rtdb.firebaseio.com"

    suspend fun obtenerValorLuz(codigoDispositivo: String): Int? = withContext(Dispatchers.IO) {
        try {
            val url = URL("$FIREBASE_URL/dispositivos/$codigoDispositivo/luz.json")
            val conexion = url.openConnection() as HttpURLConnection
            conexion.connectTimeout = 5000
            conexion.readTimeout = 5000
            conexion.setRequestProperty("Connection", "close")

            val respuesta = conexion.inputStream.bufferedReader().readText().trim()
            conexion.disconnect()

            respuesta.toIntOrNull() // Firebase devuelve "null" (texto) si no existe el dato
        } catch (e: Exception) {
            null
        }
    }

    suspend fun existeDispositivo(codigoDispositivo: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = URL("$FIREBASE_URL/dispositivos/$codigoDispositivo.json")
            val conexion = url.openConnection() as HttpURLConnection
            conexion.connectTimeout = 5000
            conexion.readTimeout = 5000
            conexion.setRequestProperty("Connection", "close")

            val respuesta = conexion.inputStream.bufferedReader().readText().trim()
            conexion.disconnect()

            respuesta != "null" // Firebase responde el texto "null" si esa ruta no existe
        } catch (e: Exception) {
            false
        }
    }
}