import com.android.build.api.dsl.ApplicationExtension

extension {
    name = "extensions/ather.mpe"
}

configure<ApplicationExtension> {
    namespace = "app.morphe.extension.ather"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
