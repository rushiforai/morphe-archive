// Compile-only stubs of the Facebook Lite classes the Facebook Lite 543 hide sponsored posts extension uses. Never bundled.
plugins {
    id("com.android.library")
}

android {
    namespace = "app.fblite.extension.hideads544.stub"
    compileSdk = 36

    defaultConfig {
        minSdk = 23
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
