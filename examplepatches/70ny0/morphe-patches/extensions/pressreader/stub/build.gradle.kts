plugins {
    id("com.android.library")
}

android {
    namespace = "app.x70ny0.extension.pressreader.stub"
    compileSdk = 37

    defaultConfig {
        minSdk = 23
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
