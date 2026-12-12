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
