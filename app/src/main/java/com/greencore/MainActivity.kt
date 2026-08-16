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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkModeActivado by remember { mutableStateOf(false) }
            var notificacionesActivadas by remember { mutableStateOf(true) }

            GreenCoreTheme(darkTheme = darkModeActivado, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "login") {
                        composable("login") {
                            LoginScreen(onLoginExitoso = { navController.navigate("settings") })
                        }
                        composable("settings") {
                            MainScreen(
                                darkModeActivado = darkModeActivado,
                                onDarkModeCambiado = { darkModeActivado = it },
                                notificacionesActivadas = notificacionesActivadas,
                                onNotificacionesCambiado = { notificacionesActivadas = it }
                            )
                        }
                    }
                }
            }
        }
    }
}