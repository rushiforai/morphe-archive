extension {
    name = "extensions/waze/google-traffic.mpe"
}

android {
    namespace = "io.github.forsigh.waze.extension.googletraffic"

    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
