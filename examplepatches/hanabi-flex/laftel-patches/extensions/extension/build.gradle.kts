extension {
    name = "extensions/extension.mpe"
}

dependencies {
    // Only to compile against: the app has its own OkHttp (5.x, same names; see WatchListReader).
    compileOnly(libs.okhttp)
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
