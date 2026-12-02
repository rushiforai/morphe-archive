extension {
    name = "extensions/privacy.mpe"
}

android {
    namespace = "app.privacy.morphe"
    defaultConfig {
        // Both NetworkCapabilities methods are public from API 21. The helper
        // must not raise the minimum platform of the application being patched.
        minSdk = 21
    }
}

// Only our Java helper belongs in this extension. A second Kotlin runtime in a
// host application's DEX can cause linkage failures.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk7")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk8")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-common")
}
