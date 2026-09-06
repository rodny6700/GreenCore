package com.greencore.data

import android.content.Context

object Preferencias {
    private const val NOMBRE_PREFS = "greencore_prefs"
    private const val CLAVE_DARK_MODE = "dark_mode"
    private const val CLAVE_NOTIFICACIONES = "notificaciones"

    fun obtenerDarkMode(context: Context): Boolean {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        return prefs.getBoolean(CLAVE_DARK_MODE, false)
    }

    fun guardarDarkMode(context: Context, activado: Boolean) {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(CLAVE_DARK_MODE, activado).apply()
    }

    fun obtenerNotificaciones(context: Context): Boolean {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        return prefs.getBoolean(CLAVE_NOTIFICACIONES, true)
    }

    fun guardarNotificaciones(context: Context, activado: Boolean) {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(CLAVE_NOTIFICACIONES, activado).apply()
    }

    private const val CLAVE_RACHA = "racha"
    private const val CLAVE_ULTIMA_MARCA = "ultima_marca"

        fun obtenerRacha(context: Context): Int {
            val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
            return prefs.getInt(CLAVE_RACHA, 0)
        }

        fun guardarRacha(context: Context, valor: Int) {
            val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
            prefs.edit().putInt(CLAVE_RACHA, valor).apply()
        }

        fun obtenerUltimaMarca(context: Context): Long {
            val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
            return prefs.getLong(CLAVE_ULTIMA_MARCA, 0L)
        }

        fun guardarUltimaMarca(context: Context, valor: Long) {
            val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
            prefs.edit().putLong(CLAVE_ULTIMA_MARCA, valor).apply()
        }

    private const val CLAVE_CODIGO_DISPOSITIVO = "codigo_dispositivo"

    fun obtenerCodigoDispositivo(context: Context): String? {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        val codigo = prefs.getString(CLAVE_CODIGO_DISPOSITIVO, null)
        // Si el código está vacío o es "null" como string, devuelve null
        return if (codigo.isNullOrBlank()) null else codigo
    }

    fun guardarCodigoDispositivo(context: Context, codigo: String?) {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(CLAVE_CODIGO_DISPOSITIVO, codigo).apply()
    }
    private const val CLAVE_NOMBRE_INVERNADERO = "nombre_invernadero"

    fun obtenerNombreInvernadero(context: Context): String {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        return prefs.getString(CLAVE_NOMBRE_INVERNADERO, "") ?: ""
    }

    fun guardarNombreInvernadero(context: Context, nombre: String) {
        val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(CLAVE_NOMBRE_INVERNADERO, nombre).apply()
    }

    }