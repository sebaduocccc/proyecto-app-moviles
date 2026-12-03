plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kover)
}

val entorno: Map<String, String> = rootProject.file("../.env")
    .takeIf { it.exists() }
    ?.readLines()
    ?.map { it.trim() }
    ?.filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
    ?.associate { it.substringBefore("=").trim() to it.substringAfter("=").trim() }
    .orEmpty()

fun variableEntorno(nombre: String, porDefecto: String): String =
    entorno[nombre] ?: System.getenv(nombre) ?: porDefecto

android {
    namespace = "com.mastermartini"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.mastermartini"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "USUARIOS_URL", "\"${variableEntorno("APP_USUARIOS_URL", "http://10.0.2.2:8081/")}\"")
        buildConfigField("String", "CATALOGO_URL", "\"${variableEntorno("APP_CATALOGO_URL", "http://10.0.2.2:8082/")}\"")
        buildConfigField("String", "ARCHIVOS_URL", "\"${variableEntorno("APP_ARCHIVOS_URL", "http://10.0.2.2:9090/mastermartini/")}\"")
        buildConfigField("String", "SUSCRIPCIONES_URL", "\"${variableEntorno("APP_SUSCRIPCIONES_URL", "http://10.0.2.2:8083/")}\"")
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    implementation("androidx.navigation:navigation-compose:2.10.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation("io.coil-kt:coil-compose:2.6.0")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    val navVersion = "2.10.2"
    implementation("androidx.navigation:navigation-compose:$navVersion")
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.material)
    implementation(libs.gson)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
// Cobertura de las pruebas unitarias: ./gradlew :app:koverHtmlReportDebug
// Se mide la logica (ViewModels, repositorios, validaciones y conversion de datos).
// Se excluye la interfaz (pantallas Compose), la navegacion, el tema y la configuracion.
kover {
    reports {
        filters {
            excludes {
                annotatedBy(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
                classes(
                    "*.BuildConfig",
                    "*.MainActivity",
                    "*.MasterMartiniApp",
                    "*.di.*",
                    "*.ui.theme.*",
                    "*.ui.navigation.*",
                    "*.components.*",
                    "*ScreenKt*",
                    "*RouteKt*",
                    "*ViewModelFactoryKt*",
                    "*ComposableSingletons*",
                    "*.ui.recetadetalle.VideoPlayerKt*",
                    "*.data.remote.RetrofitClient*",
                )
            }
        }
        verify {
            rule {
                minBound(80)
            }
        }
    }
}
