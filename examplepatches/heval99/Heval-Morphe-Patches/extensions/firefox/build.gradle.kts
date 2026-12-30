extension {
    name = "extensions/firefox.mpe"
}

android {
    namespace = "app.template.extension"
}

dependencies {
    // Stubs of Firefox's own tab classes. compileOnly: the real ones come from Firefox, so the .mpe
    // ships only the extension classes.
    compileOnly(project(":extensions:firefox:stub"))
    testImplementation(libs.junit)
}

// Pure-Java extension. AGP's built-in Kotlin adds kotlin-stdlib by default, which would grow the
// .mpe by ~2 MB and merge an unobfuscated Kotlin stdlib into the target app's dex.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}
