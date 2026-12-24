extension {
    name = "extensions/zboard-extension.mpe"
}

android {
    namespace = "com.zboard.extension"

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
