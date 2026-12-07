extension {
    name = "extensions/ghome.mpe"
}

dependencies {
    compileOnly(libs.morphe.extensions.library)
}

android {
    namespace = "app.morphe.extension"
    compileSdk = 36

    defaultConfig {
        minSdk = 32
    }
}
