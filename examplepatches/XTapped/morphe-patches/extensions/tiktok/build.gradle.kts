extension {
    name = "extensions/tiktok.mpe"
}

// This extension is framework-only Java. AGP 9 adds Kotlin stdlib to runtime classpaths, but
// shipping the stubs would shadow TikTok's own Kotlin classes.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}

android {
    namespace = "app.morphe.extension.tiktok"

    defaultConfig {
        minSdk = 23
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
