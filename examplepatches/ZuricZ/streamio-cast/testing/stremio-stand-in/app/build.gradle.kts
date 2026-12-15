plugins {
    id("com.android.application")
}

// A stand-in for Stremio 2.7.0 to test the patches without the real APK: same version and minSdk,
// and an external player contract that builds the same intent as Stremio's (see CLAUDE.md).
// Release builds are minified with R8 so the names are obfuscated like Stremio's.
android {
    namespace = "com.stremio.one"
    compileSdk = 35

    defaultConfig {
        // Its own package, so it installs next to Stremio. The patch does not depend on the package name.
        applicationId = "com.stremio.one.standin"
        minSdk = 29
        targetSdk = 35
        versionCode = 20700000
        versionName = "2.7.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.activity:activity:1.9.3")
    implementation(platform("org.jetbrains.kotlin:kotlin-bom:1.8.22"))
}
