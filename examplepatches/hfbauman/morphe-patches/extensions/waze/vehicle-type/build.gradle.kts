extension {
    name = "extensions/waze/vehicle-type.mpe"
}

android {
    namespace = "com.hfbauman.waze.extension.vehicletype"

    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
