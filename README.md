# GreenCore

Aplicación Android para monitorear la salud de cultivos mediante sensores (humedad de tierra, calidad de aire, etc.), con notificaciones y un indicador visual de salud tipo hoja.

## Estado actual
- Pantalla de login (sin autenticación real todavía)
- Pantalla de configuraciones: modo oscuro y notificaciones (guardado en memoria, sin persistencia todavía)
- Navegación entre pantallas con Jetpack Compose Navigation
- Prueba de sensores con Arduino UNO R3 (sensor de distancia HC-SR04)

## Tecnologías
- Kotlin + Jetpack Compose
- Android Studio
- Arduino UNO R3 (pruebas de sensores)

## Próximos pasos
- Integrar ESP32 con sensores reales
- Persistencia de configuraciones
- Backend / login real