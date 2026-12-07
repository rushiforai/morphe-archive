extension {
    name = "extensions/mfp.mpe"
}

dependencies {
    compileOnly(libs.morphe.extensions.library)
}

android {
    namespace = "app.morphe.extension"
    compileSdk = 36

    defaultConfig {
        minSdk = 33 // MyFitnessPal needs Android 13 or newer.
    }
}
