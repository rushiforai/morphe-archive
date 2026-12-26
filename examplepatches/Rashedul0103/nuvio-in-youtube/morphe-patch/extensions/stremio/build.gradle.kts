android {
    namespace = "app.tubestream.extension.stremio"
    compileSdk = 35

    defaultConfig {
        minSdk = 26 // Android 8.0+ (covers Vivo Android 12 / API 31)
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    compileOnly(libs.morphe.extensions.library)
    // Built-in Android org.json used (0 KB JSON dependency!)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.datasource)
    implementation(libs.media3.common)
}
