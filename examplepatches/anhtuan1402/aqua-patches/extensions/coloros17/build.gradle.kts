extension {
    name = "extensions/coloros17-gboard.mpe"
}

android {
    namespace = "dev.coloros17.gboard.extension"

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    compileOnly("androidx.annotation:annotation:1.9.1")
    implementation(libs.hidden.api.bypass)
}
