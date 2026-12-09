extension {
    name = "extensions/coloros-refresh.mpe"
}

android {
    namespace = "app.nicoidextra.refresh"
}

// Java-only helper: do not merge a second Kotlin runtime into the target APK.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}
