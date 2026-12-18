extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.laftel.extension"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // Shown on the patch settings screen.
        buildConfigField("String", "PATCHES_VERSION", "\"${project.version}\"")
    }
}
