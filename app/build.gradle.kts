plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Genera los serializadores de las clases @Serializable (respuesta JSON).
    alias(libs.plugins.kotlin.serialization)
    // KSP: genera en compilación el código de Room (DAO y base de datos).
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.cielo"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.cielo"
        // 26: java.time (LocalDate) sin desugaring y canales de notificación.
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        // Genera BuildConfig.DEBUG para activar los logs de red solo en debug.
        buildConfig = true
    }
}

dependencies {
    // Compose: la versión de cada librería la fija el BOM.
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    // viewModel() dentro de composables y collectAsStateWithLifecycle().
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Red: Retrofit define la API, OkHttp hace las peticiones y
    // kotlinx.serialization convierte el JSON en clases Kotlin.
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.kotlinx.serialization.json)

    // Ubicación: Fused Location Provider de Google Play Services.
    implementation(libs.play.services.location)

    // Caché local de la última previsión.
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Tarea periódica del aviso de lluvia, aunque la app esté cerrada.
    implementation(libs.androidx.work.runtime.ktx)

    // Preferencias del usuario (unidades y última ciudad).
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)
    // Tests en el emulador: ejecutar el worker sin esperar a WorkManager.
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.work.testing)
}
