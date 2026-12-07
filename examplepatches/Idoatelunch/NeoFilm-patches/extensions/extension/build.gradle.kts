extension {
    name = "extensions/neofilm.mpe"
}

android {
    namespace = "dev.filmcraft.extension"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "FILMCRAFT_VERSION", "\"${project.version}\"")
    }
}
