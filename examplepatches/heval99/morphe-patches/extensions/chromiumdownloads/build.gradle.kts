// "External download manager" for Chromium-based browsers (Brave, Lemur Browser): offers to hand a new download to
// another app. Builds extensions/chromiumdownloads.mpe. Android SDK only; Chromium classes are reached by reflection.
extension {
    name = "extensions/chromiumdownloads.mpe"
}

android {
    namespace = "app.template.extension"
}

dependencies {
    testImplementation(libs.junit)
}

// Pure-Java extension. AGP's built-in Kotlin adds kotlin-stdlib by default, which would grow the
// .mpe by ~2 MB and merge an unobfuscated Kotlin stdlib into the target app's dex.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}
