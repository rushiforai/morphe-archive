import com.android.build.api.dsl.ApplicationExtension

// Extension for YouTube and YouTube Music on head units: the UI density chosen in MyLauncher.
configure<ApplicationExtension> {
    namespace = "app.morphe.extension"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
