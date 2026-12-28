android {
    namespace = "app.tubestream.extension.stremio"
    compileSdk = 35

    defaultConfig {
        minSdk = 26 // Android 8.0+ (covers Vivo Android 12 / API 31)
    }

    // Media3's own rules keep the public names of its HLS and DASH factories, which then collide
    // with YouTube's classes (ClassCastException on playback). Ignore them so R8 can rename those
    // too; extensions/proguard-rules.pro keeps what the player needs.
    buildTypes {
        release {
            optimization {
                keepRules {
                    ignoreFrom("androidx.media3:media3-exoplayer:1.5.1")
                }
            }
        }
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
    implementation(libs.media3.exoplayer.dash)
    implementation(libs.media3.datasource)
    implementation(libs.media3.common)
}
