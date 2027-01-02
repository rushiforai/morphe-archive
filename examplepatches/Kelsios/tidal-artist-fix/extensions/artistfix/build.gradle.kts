extension {
    // Every patch bundle that is used together needs a name of its own here.
    name = "extensions/tidal-artist-fix.mpe"
}

android {
    namespace = "io.github.kelsios.artistfix"

    defaultConfig {
        minSdk = 26
    }
}

dependencies {
    // All of these are in TIDAL already.
    compileOnly(libs.androidx.fragment)
    compileOnly(libs.okhttp)
}
