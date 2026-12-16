# Cielo · app del tiempo (Tema 2)

App Android en **Kotlin + Jetpack Compose** que muestra el tiempo de tu ubicación o de la ciudad que busques, con datos de [Open-Meteo](https://open-meteo.com) (gratis y sin clave).

- **Tu ubicación** con el permiso mínimo (`ACCESS_COARSE_LOCATION`), pedido al pulsar «Usar mi ubicación».
- **Datos reales** con Retrofit + OkHttp y mensajes distintos para cada fallo de red.
- **Agita el móvil** para actualizar (acelerómetro). Si hay barómetro, muestra la presión.
- **Aviso de lluvia** aunque la app esté cerrada (WorkManager + notificación).
- **Sin conexión** se ve la última previsión (Room).
- **Compartir** la previsión y **ver en el mapa** (intents).
- Preferencias **°C / °F** y última ciudad (DataStore). Textos en español e inglés.

## Cómo ejecutarla

1. Abrir la carpeta en Android Studio (incluye el wrapper de Gradle).
2. Ejecutar la configuración `app` en un emulador o móvil con Android 8.0 (API 26) o superior.

```
./gradlew assembleDebug          # APK de depuración
./gradlew testDebugUnitTest      # 19 tests unitarios
./gradlew connectedDebugAndroidTest  # test del worker en el emulador (necesita Internet)
```

## Arquitectura (MVVM)

```
ui/        Composables (WeatherScreen…) + WeatherViewModel (StateFlow)
  │            ▲ estado (WeatherUiState / PlaceUiState)
  ▼            │
data/      WeatherRepository ── remote/ (Retrofit: Open-Meteo y geocoding)
           │                  └ local/  (Room: última previsión)
           ├ location/ (Fused Location Provider + Geocoder)
           └ prefs/    (DataStore: °C/°F, última ciudad, último aviso)
domain/    Modelos propios: Forecast, Place, WeatherCondition, TemperatureUnit, CityQuery
sensors/   Acelerómetro (sacudida) y barómetro, ligados al ciclo de vida
work/      RainCheckWorker (WorkManager) + RainNotifier (notificación)
```

Las dependencias se crean a mano una sola vez en `AppContainer` (sin Hilt).

## Documentación del trabajo

- [diario.md](diario.md): una entrada por paso (qué pedí, qué generó, qué estaba mal, qué cambié) y las pruebas.
- [docs/prompts.md](docs/prompts.md): el prompt de cada paso (contexto, tarea, restricciones, formato).
- Historial de git: un commit por paso, con el número del paso en el mensaje.
