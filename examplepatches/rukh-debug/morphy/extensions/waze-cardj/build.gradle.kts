extension {
    name = "extensions/waze-cardj.mpe"
}

android {
    namespace = "me.rukh.waze.cardj"
    compileSdk = 36

    defaultConfig {
        minSdk = 29
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    compileOnly("androidx.car.app:app:1.7.0")
    compileOnly("androidx.lifecycle:lifecycle-common:2.8.7")
    compileOnly("androidx.core:core:1.15.0")
}
