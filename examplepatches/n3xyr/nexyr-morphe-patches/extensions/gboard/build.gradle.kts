extension {
    name = "extensions/gboard.mpe"
}

android {
    namespace = "app.nexyr.extension.gboard"

    // Gboard 18.5.4 itself needs Android 12L and up.
    defaultConfig {
        minSdk = 32
    }
}
