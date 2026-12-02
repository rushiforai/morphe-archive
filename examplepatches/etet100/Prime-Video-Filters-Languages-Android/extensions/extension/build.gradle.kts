extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.pvlang.extension"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // Single source of the version: `version` from gradle.properties (set by semantic-release).
        buildConfigField("String", "MOD_VERSION", "\"${project.version}\"")
    }
}
