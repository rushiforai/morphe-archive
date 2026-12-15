plugins {
    id("com.android.library")
}

android {
    namespace = "app.morphe.extension.stub"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    compileOnly(libs.morphe.extensions.library)
    compileOnly(libs.annotation)
}
