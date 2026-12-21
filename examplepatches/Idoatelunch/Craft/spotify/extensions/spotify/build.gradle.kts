extension {
    name = "extensions/spotify.mpe"
}

android {
    namespace = "dev.filmcraft.extension.spotify"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        minSdk = 24
        buildConfigField("String", "FILMCRAFT_SPOTIFY_VERSION", "\"${project.version}\"")
    }
}
