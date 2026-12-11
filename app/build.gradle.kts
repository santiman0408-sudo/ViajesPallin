import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)

    id("com.google.gms.google-services")
}

// =====================================================
// CONFIGURACIÓN DE GEOAPIFY
// =====================================================

val localProperties = Properties().apply {
    val archivo = rootProject.file("local.properties")

    if (archivo.exists()) {
        archivo.inputStream().use { input ->
            load(input)
        }
    }
}

val geoapifyApiKey = localProperties.getProperty(
    "GEOAPIFY_API_KEY",
    ""
).trim()

// =====================================================
// CONFIGURACIÓN ANDROID
// =====================================================

android {
    namespace = "com.example.clase04"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.clase04"
        minSdk = 24
        targetSdk = 36

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField(
            "String",
            "GEOAPIFY_API_KEY",
            "\"$geoapifyApiKey\""
        )
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// =====================================================
// CONFIGURACIÓN KOTLIN
// =====================================================

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

// =====================================================
// DEPENDENCIAS
// =====================================================

dependencies {

    // ANDROID
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)

    implementation("androidx.drawerlayout:drawerlayout:1.2.0")

    // MVVM
    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4"
    )

    implementation(
        "androidx.lifecycle:lifecycle-livedata-ktx:2.9.4"
    )

    implementation(
        "androidx.lifecycle:lifecycle-runtime-ktx:2.9.4"
    )

    // CORRUTINAS
    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2"
    )

    // RETROFIT - GEOAPIFY REST API
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // ROOM - SQLITE
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)

    // PROCESADOR DE ANOTACIONES ROOM
    ksp(libs.androidx.room.compiler)

    // FIREBASE
    implementation(
        platform("com.google.firebase:firebase-bom:35.2.0")
    )

    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")

    // MAPAS
    implementation("org.osmdroid:osmdroid-android:6.1.20")

    // PRUEBAS
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
