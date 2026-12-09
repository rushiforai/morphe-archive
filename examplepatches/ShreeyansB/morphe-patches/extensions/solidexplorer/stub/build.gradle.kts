// Declarations of app classes the extension calls. Only compiled against, never added to the patched app.
plugins {
    id("com.android.library")
}

android {
    namespace = "io.github.shreeyansb.extension.stub"
    compileSdk = 36

    defaultConfig {
        minSdk = 23
    }
}
