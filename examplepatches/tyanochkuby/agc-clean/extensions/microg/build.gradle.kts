dependencies {
    compileOnly(libs.annotation)
}

extension {
    name = "extensions/microg.mpe"
}

android {
    namespace = "app.agcclean.extension.microg"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }
}
