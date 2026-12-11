extension {
    name = "extensions/gboard.mpe"
}

android {
    namespace = "app.jaydenlu.extension.gboard"
    defaultConfig.minSdk = 26
}

// The extension is plain Java. Keep the Kotlin standard library out of the dex merged into Gboard.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin")
    exclude(group = "org.jetbrains", module = "annotations")
}
