extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.instatube.extension"

    defaultConfig {
        // O YouTube 21.30.216 exige Android 10 (API 29), então a extensão também.
        minSdk = 29
    }
}
