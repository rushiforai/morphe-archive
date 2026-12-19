// Truecaller helpers for Patch settings: the "Patch settings" row on the main Settings screen and
// the swapped incoming call notification layouts. Builds extensions/truecaller.mpe; the Heval
// Controls core is not bundled here (the host patch merges extensions/hevalcontrols.mpe), so it is a
// compileOnly dependency. See docs/heval-controls.md.
extension {
    name = "extensions/truecaller.mpe"
}

android {
    namespace = "app.template.extension"

    // The floating glass navigation bar (glass/, ported from hxreborn) uses text blocks for its
    // AGSL shaders and pattern-matching instanceof. Language level only: minSdk stays the default.
    // The glass needs API 31+ and FloatingNavigationBar.install returns below 32, but a minSdk of 32
    // lets D8 drop those SDK_INT checks, and the bar then crashed on Android 11 (#278).
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // HevalSettings and AppContext. compileOnly: one copy of the core, from hevalcontrols.mpe.
    compileOnly(project(":extensions:hevalcontrols:core"))

    // JVM unit tests of the plain-Java seams (AfterCallSavedContactsTest):
    // .\gradlew :extensions:truecaller:testDebugUnitTest
    testImplementation(libs.junit)
    testImplementation(project(":extensions:hevalcontrols:core"))
}

// Pure-Java extension. AGP's built-in Kotlin adds kotlin-stdlib by default, which would grow the
// .mpe by ~2 MB and merge an unobfuscated Kotlin stdlib into the target app's dex.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}
