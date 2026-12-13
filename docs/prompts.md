# Prompts usados en cada paso

Todos siguen la estructura de la tarea: **Contexto · Tarea · Restricciones · Formato**.

## Paso 1 · Base

> **Contexto:** Estoy haciendo una app Android del tiempo llamada Cielo, en Kotlin con Jetpack Compose y Material 3. Arquitectura MVVM con estas capas: `ui` (composables + ViewModel), `data` (Repository) y `domain` (modelos). Una sola pantalla.
>
> **Tarea:** Crea el esqueleto: un modelo para la previsión (tiempo actual y próximos días con máxima, mínima, probabilidad de lluvia y estado del cielo), un `WeatherViewModel` que exponga el estado con `StateFlow`, y los estados cargando, éxito, error y vacío. De momento los datos salen de un repositorio falso.
>
> **Restricciones:** Solo Compose, Material 3 y lifecycle-viewmodel. Nada de Hilt ni Navigation. Ningún texto escrito dentro de los composables: todo en `strings.xml`, con traducción a inglés en `values-en`. Que no se pierda el estado al girar.
>
> **Formato:** Dame cada fichero con su ruta y la lista de dependencias que añades a `build.gradle.kts`, explicando para qué sirve cada una.

## Paso 2 · Red

> **Contexto:** App del tiempo Cielo en Kotlin + Compose con MVVM. Ya tengo `WeatherViewModel` con `StateFlow<WeatherUiState>`, la interfaz `WeatherRepository` y los modelos `Forecast`, `CurrentWeather`, `DailyForecast` y el enum `WeatherCondition`.
>
> **Tarea:** Sustituye el repositorio falso por uno real que pida la previsión a la API de Open-Meteo (`/v1/forecast`) para unas coordenadas fijas: temperatura y código del tiempo actuales, y para 4 días máxima, mínima, probabilidad de precipitación máxima y código del tiempo. Traduce el código WMO a mi enum y dibuja un icono propio para cada estado.
>
> **Restricciones:** Retrofit + OkHttp + un conversor JSON. La llamada se lanza en `viewModelScope`. El ViewModel no puede conocer Retrofit, solo el Repository. URL con https. Sin Hilt.
>
> **Formato:** Solo los ficheros nuevos o cambiados con su ruta, las dependencias nuevas y el cambio del manifiesto.

