// Niagara helpers: the Open-Meteo forecast that "Custom weather provider" serves to the weather
// tile. Builds extensions/niagara.mpe.
extension {
    name = "extensions/niagara.mpe"
}

android {
    namespace = "app.template.extension"
}

dependencies {
    // JVM unit test of the forecast encoding (OpenMeteoWeatherTest): .\gradlew :extensions:niagara:testDebugUnitTest
    testImplementation(libs.junit)
    // The encoding builds JSON; the android.jar stubs would throw.
    testImplementation(libs.json)
}

// Pure-Java extension. AGP's built-in Kotlin adds kotlin-stdlib by default, which would grow the
// .mpe by ~2 MB and merge an unobfuscated Kotlin stdlib into the target app's dex.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}