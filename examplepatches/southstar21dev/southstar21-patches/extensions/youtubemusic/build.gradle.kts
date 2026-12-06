extension {
    name = "extensions/youtubemusic.mpe"
}

android {
    namespace = "app.southstar21.extension.youtubemusic"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // Shown at the top of the settings menu.
        buildConfigField("String", "PATCHES_VERSION", "\"${rootProject.version}\"")
    }
}
