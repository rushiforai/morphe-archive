plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "dev.betterclient.patches.extension"

    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }
}