extension {
    name = "extensions/tovo.mpe"
}

android {
    namespace = "arpit.morphe.extension.tovo"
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
    compileOnly(libs.morphe.extensions.library)
}
