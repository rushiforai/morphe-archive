extension {
    name = "extensions/yahoofantasy.mpe"
}

dependencies {
    compileOnly(libs.morphe.extensions.library)
}

android {
    namespace = "app.morphe.extension.yahoofantasy"
    compileSdk = 36

    defaultConfig {
        minSdk = 32
    }
}
