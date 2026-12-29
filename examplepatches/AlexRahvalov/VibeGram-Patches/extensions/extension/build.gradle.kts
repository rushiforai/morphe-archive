extension {
    name = "extensions/extension.mpe"
}

val rawVersion = rootProject.version.toString()
val vibeGramVersion = if (rawVersion == "unspecified" || rawVersion.isBlank()) "ci" else rawVersion

android {
    namespace = "app.vibegram.extension"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "VIBEGRAM_VERSION", "\"$vibeGramVersion\"")
    }
}

dependencies {
    compileOnly(project(":telegram-api-stubs"))
}
