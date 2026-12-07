// Packages Morphe's shared extension library (Logger, Utils, settings) as extensions/shared.mpe,
// which the shared extension patch from morphe-patches-library adds to the app.
extension {
    name = "extensions/shared.mpe"
}

dependencies {
    implementation(libs.morphe.extensions.library)
}

android {
    namespace = "app.morphe.extension"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }
}
