// Compile-only stubs of app classes that the extension uses. Not packaged into the extension.
plugins {
    id("com.android.library")
}

android {
    namespace = "io.github.luckylunch6727.twitch.stub"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }
}
