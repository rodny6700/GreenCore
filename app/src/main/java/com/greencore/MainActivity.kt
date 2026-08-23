package com.greencore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.greencore.ui.LoginScreen
import com.greencore.ui.SettingsScreen
import com.greencore.ui.theme.GreenCoreTheme
import com.greencore.ui.MainScreen
import com.google.firebase.auth.FirebaseAuth
import com.greencore.data.Preferencias


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkModeActivado by remember { mutableStateOf(Preferencias.obtenerDarkMode(this@MainActivity)) }
            var notificacionesActivadas by remember { mutableStateOf(Preferencias.obtenerNotificaciones(this@MainActivity)) }
            val usuarioActual = FirebaseAuth.getInstance().currentUser
            val pantallaInicial = if (usuarioActual != null) "settings" else "login"

            GreenCoreTheme(darkTheme = darkModeActivado, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = pantallaInicial) {
                        composable("login") {
                            LoginScreen(onLoginExitoso = { navController.navigate("settings") })
                        }
                        composable("settings") {
                            MainScreen(
                                darkModeActivado = darkModeActivado,
                                onDarkModeCambiado = {
                                    darkModeActivado = it
                                    Preferencias.guardarDarkMode(this@MainActivity, it)
                                },
                                notificacionesActivadas = notificacionesActivadas,
                                onNotificacionesCambiado = {
                                    notificacionesActivadas = it
                                    Preferencias.guardarNotificaciones(this@MainActivity, it)
                                },
                                onCerrarSesion = {
                                    navController.navigate("login") {
                                        popUpTo("settings") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}