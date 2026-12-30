// FotMob helpers: "Use system font", the animation speed and activity hooks, and the "Patch
// settings" row on FotMob's Settings screen. Builds extensions/fotmob.mpe; the Heval Controls core
// is not bundled here (the host patch merges extensions/hevalcontrols.mpe), so it is a compileOnly
// dependency. See docs/heval-controls.md.
extension {
    name = "extensions/fotmob.mpe"
}

android {
    namespace = "app.template.extension"

    // The floating glass navigation bar (glass/, ported from hxreborn) uses text blocks for its AGSL
    // shaders and pattern-matching instanceof. Language level only: minSdk stays the default, the glass
    // needs API 31+ and FloatingNavigationBar.install returns below MIN_SDK (32).
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // HevalSettings. compileOnly: one copy of the core, from hevalcontrols.mpe.
    compileOnly(project(":extensions:hevalcontrols:core"))

    // JVM unit tests of the pure-Java picker helpers (CountryIconsTest, CompetitionFilterTest, CookieBannersTest): .\gradlew :extensions:fotmob:testDebugUnitTest
    testImplementation(project(":extensions:hevalcontrols:core"))
    testImplementation(libs.junit)
    // The real org.json: CountryData reads the bundled leagues.
    testImplementation(libs.json)
}

// Pure-Java extension. AGP's built-in Kotlin adds kotlin-stdlib by default, which would grow the
// .mpe by ~2 MB and merge an unobfuscated Kotlin stdlib into the target app's dex.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}
