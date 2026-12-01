plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.motocare.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.motocare.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "1.1.0"
    }

    // Llave de firma fija: así cada APK nuevo se instala encima del anterior sin borrar los datos.
    // Es una llave de uso personal guardada en el repositorio. Si algún día publicas en Google Play,
    // crea una llave propia y privada, y no la subas a GitHub.
    signingConfigs {
        create("motocare") {
            storeFile = rootProject.file("motocare.keystore")
            storePassword = "motocare123"
            keyAlias = "motocare"
            keyPassword = "motocare123"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("motocare")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("motocare")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.navigation:navigation-compose:2.8.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.core:core-ktx:1.13.1")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.google.code.gson:gson:2.11.0")
}
