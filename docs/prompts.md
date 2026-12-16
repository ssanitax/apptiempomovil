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

## Paso 3 · Errores

> **Contexto:** App del tiempo Cielo (Kotlin, Compose, MVVM). El `OpenMeteoWeatherRepository` llama a Open-Meteo con Retrofit + OkHttp y el ViewModel expone `WeatherUiState` (Loading, Success, Error(@StringRes), Empty). Ahora mismo cualquier fallo muestra el mismo mensaje.
>
> **Tarea:** Distingue cuatro casos: sin conexión, tiempo agotado, error del servidor y respuesta mal formada. Cada uno con su mensaje en `strings.xml` (es y en) y un botón Reintentar que vuelva al estado cargando. Configura los timeouts de OkHttp y añade logs de red solo en debug. Explícame qué excepción o respuesta corresponde a cada caso.
>
> **Restricciones:** Nada de `catch (e: Exception)` genérico. Los errores se convierten en un tipo propio en la capa de datos; el ViewModel no ve excepciones de Retrofit. Sin librerías nuevas.
>
> **Formato:** Solo los cambios con la ruta de cada fichero y una tabla excepción → caso.

## Paso 4 · Ubicación

> **Contexto:** App del tiempo Cielo (Kotlin, Compose, MVVM). El `WeatherViewModel` pide la previsión al `WeatherRepository` (Retrofit, Open-Meteo) para unas coordenadas fijas y los errores ya se distinguen con `DataResult`/`DataError`.
>
> **Tarea:** Que se pueda ver el tiempo de donde estoy con el Fused Location Provider y, como alternativa, buscar una ciudad con la API de geocoding de Open-Meteo. Necesito: botón «Usar mi ubicación», un diálogo propio que explique para qué se usa antes de pedir el permiso, un campo de texto con botón Buscar y un mensaje bajo el buscador.
>
> **Restricciones:** El permiso mínimo que baste para dar el tiempo, pedido en tiempo de ejecución al pulsar el botón, nunca al abrir. Si lo deniega, la app sigue funcionando. Validar el texto (vacío, longitud) antes de llamar a la API. La ubicación no puede salir en Logcat. Sin librerías de permisos de terceros.
>
> **Formato:** Solo los cambios con la ruta, el cambio del manifiesto justificando el permiso y qué pasa si el usuario lo deniega dos veces.

## Paso 5 · Intents

> **Contexto:** App del tiempo Cielo (Kotlin, Compose, MVVM). La pantalla muestra la previsión de un `Place` (nombre opcional + coordenadas). El `PlaceUiState` ya indica si el permiso de ubicación se denegó para siempre.
>
> **Tarea:** Añade bajo la lista de días un botón Compartir que mande un resumen del día con el selector de apps del sistema y un botón Ver en el mapa que abra el sitio en la app de mapas del usuario. Si el permiso de ubicación se denegó para siempre, un botón que lleve a los ajustes de la app.
>
> **Restricciones:** Intents del sistema, sin SDK de mapas. El texto compartido sale de `strings.xml` con argumentos. Comparte solo lo necesario. Si no hay app de mapas, la app no se puede cerrar.
>
> **Formato:** Solo los cambios con su ruta y qué tipo de intent es cada uno.

## Paso 6 · Sensores

> **Contexto:** App del tiempo Cielo (Kotlin, Compose, MVVM). `WeatherViewModel.refresh()` recarga la previsión y pasa por el estado `Loading`.
>
> **Tarea:** Recargar la previsión al agitar el móvil usando el acelerómetro con `SensorManager`: detecta una sacudida con un umbral y un tiempo mínimo entre sacudidas. Feedback inmediato (vibración o animación). Opcional: si hay barómetro, mostrar la presión en hPa.
>
> **Restricciones:** El listener se registra cuando la pantalla se muestra y se quita al salir (ciclo de vida). Sin librerías externas. No añadas permisos que no hagan falta. La lógica de la sacudida separada para poder probarla.
>
> **Formato:** Solo los cambios con su ruta y explícame cuántas recargas lanzaría una sacudida sin el tiempo mínimo.

## Paso 7 · Segundo plano

> **Contexto:** App del tiempo Cielo (Kotlin, Compose, MVVM, repositorio con Retrofit). Al abrir, el ViewModel pide la previsión a la red y mientras tanto enseña «cargando».
>
> **Tarea:** (1) Guarda la última previsión en Room y enséñala al abrir sin esperar a la red; si la red falla, que se siga viendo con un aviso. (2) Una tarea periódica con WorkManager que solo se ejecute con conexión y que, si la probabilidad de lluvia de mañana supera un umbral, lance una notificación que al tocarla abra la app. (3) El permiso de notificaciones de Android 13+.
>
> **Restricciones:** Room y WorkManager, nada más. El intervalo de 15 min o más. El trabajo se programa una sola vez aunque se abra la app muchas veces. El intent de la notificación tiene que ser explícito. El permiso de notificaciones no se pide al abrir la app.
>
> **Formato:** Solo los cambios con su ruta, las dependencias nuevas y por qué cada constante (intervalo, umbral) tiene ese valor.

## Paso 8 · Seguridad

> **Contexto:** App del tiempo Cielo terminada (Kotlin, Compose, MVVM, Retrofit, Room, WorkManager). Las temperaturas se guardan en °C y el último sitio solo está en la caché de Room.
>
> **Tarea:** Guarda en DataStore las preferencias del usuario: unidades (°C o °F) con un selector en la pantalla, y la última ciudad para abrir con ella. Después, revisa conmigo la app antes de darla por terminada.
>
> **Restricciones:** DataStore Preferences, sin SharedPreferences y sin bloquear el hilo principal. El manifiesto solo pide permisos que se usan (también los que añaden las librerías). Sin claves ni secretos en el código. Logcat no puede mostrar coordenadas ni datos personales.
>
> **Formato:** Los cambios con su ruta y una lista de comprobación de seguridad con lo que has mirado y el resultado de cada punto.
