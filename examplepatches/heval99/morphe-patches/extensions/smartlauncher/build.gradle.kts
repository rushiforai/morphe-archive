extension {
    name = "extensions/smartlauncher.mpe"
}

android {
    namespace = "app.template.extension"
}

// Pure-Java extension. AGP's built-in Kotlin adds kotlin-stdlib by default, which would grow the
// .mpe by ~2 MB and merge an unobfuscated Kotlin stdlib into the target app's dex.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}

dependencies {
    // JVM unit test of the title-hold gesture: .\gradlew :extensions:smartlauncher:testDebugUnitTest
    testImplementation(libs.junit)
}
