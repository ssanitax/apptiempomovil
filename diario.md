# Diario de desarrollo · Cielo (app del tiempo)

Una entrada por paso. Los prompts completos que usé están en [docs/prompts.md](docs/prompts.md).

| Paso | Qué pedí (resumen) | Qué generó | Qué estaba mal o no entendía | Qué cambié y por qué |
|---|---|---|---|---|
| 1 | Proyecto Compose + Material 3 con MVVM (ui → ViewModel → Repository → domain), modelo de previsión, ViewModel con `StateFlow` y los 4 estados con datos falsos. Textos en `strings.xml` (es/en). | Pantalla con los 4 estados, `FakeWeatherRepository`, `Error(val message: String)` con el texto ya escrito en el ViewModel, «Hoy» y «Cargando…» escritos en los composables, y en `build.gradle.kts` añadió `navigation-compose`, `material-icons-extended` y Retrofit. Recogía el estado con `collectAsState()`. | El ViewModel **sobrevive** al cambio de idioma, así que un `String` ya resuelto se quedaba en el idioma antiguo. Había textos fuera de `strings.xml`. Navigation no hace falta (una sola pantalla), los iconos extendidos pesan varios MB y Retrofit es del paso 2. | `Error(@StringRes messageRes: Int)`: el texto se resuelve en la UI con `stringResource`. Todos los textos a `values/strings.xml` y `values-en/strings.xml`. Quité las 3 dependencias. Cambié a `collectAsStateWithLifecycle()` para no recoger el flujo con la app en segundo plano. `minSdk = 26` para usar `java.time.LocalDate` sin desugaring. |
| 2 | Pedir la previsión a Open-Meteo con Retrofit + OkHttp + conversor JSON para unas coordenadas fijas (Madrid), lanzando la llamada desde una corrutina del ViewModel y traduciendo el código del tiempo a texto e icono propios. | `OpenMeteoApi` (Retrofit), DTOs `@Serializable`, `OpenMeteoWeatherRepository` y mapeo de códigos WMO. El ViewModel recibía el `OpenMeteoApi` directamente y hacía `withContext(Dispatchers.IO)`. Usaba Gson como conversor. Los DTO tenían `List<Int>` no nulos. Los iconos eran emojis dentro de un `Text`. | El ViewModel no debe conocer Retrofit (si mañana cambio de API, cambia la UI). No entendía por qué `withContext(IO)`: Retrofit ya ejecuta las `suspend` fuera del hilo principal, sobra. Gson no conoce los valores por defecto ni la nulabilidad de Kotlin. Open-Meteo puede mandar `null` en algún día y con `List<Int>` la app fallaba al parsear. | El ViewModel solo ve la interfaz `WeatherRepository`; Retrofit se crea en `AppContainer`. Quité el `withContext`. Cambié a kotlinx.serialization (`ignoreUnknownKeys = true`). Listas `List<Int?>`/`List<Double?>` y en `toDomain()` se descartan los días incompletos. Icono propio dibujado con `Canvas` (`WeatherIcon.kt`) para no depender de emojis de cada fabricante. |
| 3 | Distinguir sin conexión, tiempo agotado, error del servidor y respuesta mal formada, con un mensaje útil para cada caso y botón Reintentar; timeouts en OkHttp y logs de red solo en debug. Que explique qué excepción corresponde a cada caso. | `safeApiCall` con los catch de cada caso, pero el **primero** era `catch (e: IOException)`, y al final un `catch (e: Exception)` → mensaje genérico. Comprobaba la red con `ConnectivityManager` antes de llamar. Usaba `if (BuildConfig.DEBUG)` sin activar `buildConfig`. Dejaba el interceptor del paso 2 con nivel `BODY`. | `SocketTimeoutException` y `UnknownHostException` **heredan** de `IOException`: con ese orden nunca se llegaba a «tiempo agotado». El `catch (e: Exception)` se traga también la `CancellationException` de las corrutinas (al salir de la pantalla) y esconde bugs. Comprobar la red antes no sirve: puede haber Wi-Fi sin Internet. `BuildConfig` no se genera por defecto desde AGP 8. | Reordené los catch (de más concreto a más general) y quité el de `Exception`: un fallo no previsto debe verse. Quité la comprobación previa: el error real ya dice si no hay red (`UnknownHostException`). Activé `buildConfig = true`. Interceptor con nivel `BASIC` y solo si `BuildConfig.DEBUG`. Añadí `DataError.COMMUNICATION` para el resto de `IOException` (TLS, http bloqueado). Tests en `SafeApiCallTest`. |

## Pruebas por paso

### Paso 1
- Girar el emulador con la previsión cargada: no vuelve a salir «Cargando…» (el ViewModel no se recrea).
- Ajustes → Sistema → Idiomas → English: «Hoy» pasa a «Today», «Vie» a «Fri», «Parcialmente nuboso» a «Partly cloudy», sin perder el estado.
- Los 4 estados se ven en las `@Preview` de `WeatherScreen.kt` (la de vacío en inglés).
- `grep` de comillas dentro de `Text(` en los composables: solo queda el símbolo «◉».

### Paso 2
- Comparé con la web de open-meteo.com para Madrid (40.4168, -3.7038): temperatura actual y máximas de los 4 días iguales (redondeadas).
- Abrí la URL de la API en el navegador para ver el JSON real y escribir los DTO a partir de él (los días vienen «en columnas»).
- `INTERNET` es un permiso **normal**: se concede al instalar y no aparece diálogo. Los peligrosos (ubicación, notificaciones) se piden en tiempo de ejecución.
- La URL base es `https://api.open-meteo.com/` y termina en `/` (Retrofit lo exige).

### Paso 3
- **Modo avión** al abrir: «No hay conexión a Internet…». Quito el modo avión, pulso Reintentar: sale «Cargando…» y luego la previsión.
- **Timeout**: puse temporalmente `readTimeout(1, MILLISECONDS)` → mensaje de «tarda demasiado». Lo dejé otra vez en 15 s.
- **Error del servidor**: cambié temporalmente el parámetro `daily` por uno que no existe → Open-Meteo responde **400** → `HttpException` → «servicio no disponible».
- **Mal formada**: cambié el `@SerialName` de `temperature_2m` → `MissingFieldException` (es una `SerializationException`) → «datos que no entendemos».
- **¿Qué pasa con http?** Cambié la URL base a `http://`: OkHttp lanza `UnknownServiceException: CLEARTEXT communication … not permitted by network security policy`. Desde Android 9 el tráfico sin cifrar está bloqueado por defecto; sin cifrar, cualquiera en la misma red podría leer o cambiar los datos. Cae en `COMMUNICATION`. Volví a https.
- Release: `./gradlew assembleRelease` compila y en release `BuildConfig.DEBUG` es `false`, así que el interceptor no se añade.
- `SafeApiCallTest`: 6 tests en verde (`./gradlew testDebugUnitTest`).
