extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.larptok.extension"

    // Gives the Info page the Larptok version from gradle.properties.
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        buildConfigField("String", "LARPTOK_VERSION", "\"${project.version}\"")
    }
}
