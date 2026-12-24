// Shared okhttp3 compile-only stubs for the abola, publico and rtpmobile extensions.
plugins {
    id("com.android.library")
}

android {
    namespace = "app.x70ny0.extension.stub"
    compileSdk = 37

    defaultConfig {
        minSdk = 23
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
