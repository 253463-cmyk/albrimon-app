import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.albrimon.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.albrimon.app"
        minSdk = 24
        targetSdk = 37
        versionCode = 3
        versionName = "26.2.0"

        // URL de la API. Emulador: 10.0.2.2 apunta a la compu donde corre el backend.
        // En un celular físico se cambia en gradle.properties: albrimon.baseUrl=http://192.168.X.X:8080/api/
        val baseUrl = providers.gradleProperty("albrimon.baseUrl")
            .orElse("http://10.0.2.2:8080/api/").get()
        buildConfigField("String", "BASE_URL", "\"$baseUrl\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Firma de release: los datos del keystore viven en keystore.properties (NO se sube a Git).
    // Plantilla: keystore.properties.example. Sin ese archivo, "release" se compila pero sin firmar.
    val keystoreProps = Properties().apply {
        val file = rootProject.file("keystore.properties")
        if (file.exists()) file.inputStream().use { load(it) }
    }
    signingConfigs {
        create("release") {
            if (keystoreProps.isNotEmpty()) {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Solo en debug se permite HTTP (emulador / red local). Ver AndroidManifest.xml.
            manifestPlaceholders["usesCleartext"] = "true"
        }
        release {
            // Release exige HTTPS. La URL del servidor publicado se define con albrimon.releaseBaseUrl.
            manifestPlaceholders["usesCleartext"] = "false"
            val releaseUrl = providers.gradleProperty("albrimon.releaseBaseUrl")
                .orElse("https://albrimon-api.onrender.com/api/").get()
            buildConfigField("String", "BASE_URL", "\"$releaseUrl\"")
            if (keystoreProps.isNotEmpty()) signingConfig = signingConfigs.getByName("release")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Lifecycle y navegación
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.extended)

    // Hilt (inyección de dependencias)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Retrofit (API)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)

    // Room (base de datos local)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Coil (imágenes)
    implementation(libs.coil.compose)

    // DataStore (sesión) y corrutinas
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)

    // QR: generar (zxing core) y escanear con la cámara (zxing-android-embedded)
    implementation(libs.zxing.core)
    implementation(libs.zxing.android.embedded)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}