extension {
    name = "extensions/waze/audio-apps.mpe"
}

android {
    namespace = "io.github.forsigh.waze.extension.audioapps"

    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Android Auto: Waze ships the car libraries unobfuscated; the extension only links against them.
    compileOnly("androidx.car.app:app:1.7.0")
}
