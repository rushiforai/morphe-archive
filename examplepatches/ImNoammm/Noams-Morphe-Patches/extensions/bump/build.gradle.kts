extension {
    name = "extensions/bump.mpe"
}

android {
    namespace = "app.noam.extension.bump"

    // Bump itself needs Android 12L.
    defaultConfig {
        minSdk = 32
    }
}

dependencies {
    // Provided by the target app at runtime, never bundled into the patched APK.
    compileOnly(libs.kotlin.stdlib)
    compileOnly(libs.annotation)
}
