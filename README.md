# GreenCore 🌱

**Hackathon Nicaragua 2026 — Categoría Aficionado**

## Descripción general

GreenCore es una aplicación móvil para Android que convierte el cuidado de una planta en una experiencia simple, visual y constante. Se conecta a **SIU**, un dispositivo físico (basado en ESP32) que se coloca junto a la planta y mide en tiempo real condiciones ambientales relevantes para su salud.

La app muestra esos datos con interpretación (no solo números crudos), propone misiones diarias de cuidado, y lleva un sistema de racha que motiva al usuario a no descuidar su planta — de forma parecida a como otras apps gamifican hábitos diarios.

Cada dispositivo SIU tiene un código único de vinculación, por lo que cada usuario ve exclusivamente los datos de su propia planta, sin importar la red WiFi en la que se encuentre ninguno de los dos.

## Tecnologías utilizadas

**App Android**
- Kotlin (100% nativo, sin frameworks multiplataforma)
- Jetpack Compose (interfaz declarativa)
- Firebase Authentication (registro e inicio de sesión con correo/contraseña)
- Firebase Realtime Database (sincronización de datos del sensor en la nube)
- Android Image Cropper (CanHub) — recorte circular de foto de perfil
- Open-Meteo API — datos externos de temperatura y humedad del ambiente
- SharedPreferences — almacenamiento local (racha, preferencias, dispositivo vinculado)

**Dispositivo SIU (hardware)**
- ESP32 (módulo ESP-32D)
- Arduino IDE / C++ (firmware)
- Fotoresistor (LDR) + resistencia de 10KΩ, en configuración de divisor de voltaje, para el sensor de luz
- Conexión WiFi 2.4GHz, comunicación con Firebase Realtime Database vía HTTP (librería `HTTPClient`)

## Instalación básica

### Requisitos previos
- Android Studio (versión reciente, con soporte para Kotlin y Jetpack Compose)
- Cuenta de Firebase con un proyecto configurado (Authentication + Realtime Database)
- Arduino IDE con el soporte de placas ESP32 instalado (opcional, solo si se va a programar el hardware)

### Pasos
1. Cloná este repositorio:
   ```
   git clone https://github.com/rodny6700/GreenCore.git
   ```
2. Abrí la carpeta del proyecto en Android Studio.
3. Colocá tu propio archivo `google-services.json` (de tu proyecto de Firebase) dentro de la carpeta `app/`.
4. Dejá que Gradle sincronice las dependencias automáticamente al abrir el proyecto.

## Ejecución

### App Android
1. Conectá un dispositivo Android por USB (con depuración USB activada) o iniciá un emulador desde el Device Manager de Android Studio.
2. Seleccioná el dispositivo/emulador en la barra superior de Android Studio.
3. Presioná el botón **Run** (▶️) para compilar e instalar la app.
4. Registrate con un correo y contraseña, o iniciá sesión si ya tenés una cuenta.

### Dispositivo SIU (opcional, para ver datos reales de sensor)
1. Abrí el archivo `.ino` del firmware en Arduino IDE.
2. Configurá el SSID y contraseña de tu red WiFi (2.4GHz) en el código.
3. Seleccioná la placa **ESP32 Dev Module** y el puerto COM correspondiente.
4. Subí el código a la placa.
5. Desde la app, andá a la pestaña **Vinculación** e ingresá el código único del dispositivo para empezar a ver sus datos en tiempo real.

Si no se vincula ningún dispositivo, la app sigue funcionando con datos ambientales generales (temperatura/humedad obtenidos de Open-Meteo), sin necesidad de hardware físico conectado.