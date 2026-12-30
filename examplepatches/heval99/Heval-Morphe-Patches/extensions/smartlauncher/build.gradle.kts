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
    // HevalSettings. compileOnly: one copy of the core, from hevalcontrols.mpe.
    compileOnly(project(":extensions:hevalcontrols:core"))

    // JVM unit tests of the title-hold gesture, the lock rules and the locked menu: .\gradlew :extensions:smartlauncher:testDebugUnitTest
    testImplementation(project(":extensions:hevalcontrols:core"))
    testImplementation(libs.junit)
}
