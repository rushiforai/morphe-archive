// Spike da Fase 0: app mínimo com WebView do Instagram.
// Sem AndroidX de propósito: o código em dev.instatube.spike.web deve
// poder ir quase igual para a extensão do patch (que roda dentro do YouTube).
plugins {
    id("com.android.application")
}

android {
    namespace = "dev.instatube.spike"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.instatube.spike"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "0.0.1-spike"
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
