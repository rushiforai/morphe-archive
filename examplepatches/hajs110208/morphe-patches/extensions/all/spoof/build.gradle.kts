dependencies {
    implementation(libs.hiddenapi)
}

extension {
    name = "extensions/all/spoof.mpe"
}

android {
    namespace = "app.morphe.extension"
    compileSdk = 37

    defaultConfig {
        minSdk = 23
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
