# Diario de desarrollo · Cielo (app del tiempo)

Una entrada por paso. Los prompts completos que usé están en [docs/prompts.md](docs/prompts.md).

| Paso | Qué pedí (resumen) | Qué generó | Qué estaba mal o no entendía | Qué cambié y por qué |
|---|---|---|---|---|
| 1 | Proyecto Compose + Material 3 con MVVM (ui → ViewModel → Repository → domain), modelo de previsión, ViewModel con `StateFlow` y los 4 estados con datos falsos. Textos en `strings.xml` (es/en). | Pantalla con los 4 estados, `FakeWeatherRepository`, `Error(val message: String)` con el texto ya escrito en el ViewModel, «Hoy» y «Cargando…» escritos en los composables, y en `build.gradle.kts` añadió `navigation-compose`, `material-icons-extended` y Retrofit. Recogía el estado con `collectAsState()`. | El ViewModel **sobrevive** al cambio de idioma, así que un `String` ya resuelto se quedaba en el idioma antiguo. Había textos fuera de `strings.xml`. Navigation no hace falta (una sola pantalla), los iconos extendidos pesan varios MB y Retrofit es del paso 2. | `Error(@StringRes messageRes: Int)`: el texto se resuelve en la UI con `stringResource`. Todos los textos a `values/strings.xml` y `values-en/strings.xml`. Quité las 3 dependencias. Cambié a `collectAsStateWithLifecycle()` para no recoger el flujo con la app en segundo plano. `minSdk = 26` para usar `java.time.LocalDate` sin desugaring. |

## Pruebas por paso

### Paso 1
- Girar el emulador con la previsión cargada: no vuelve a salir «Cargando…» (el ViewModel no se recrea).
- Ajustes → Sistema → Idiomas → English: «Hoy» pasa a «Today», «Vie» a «Fri», «Parcialmente nuboso» a «Partly cloudy», sin perder el estado.
- Los 4 estados se ven en las `@Preview` de `WeatherScreen.kt` (la de vacío en inglés).
- `grep` de comillas dentro de `Text(` en los composables: solo queda el símbolo «◉».
