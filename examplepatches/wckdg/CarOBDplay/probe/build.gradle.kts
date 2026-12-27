// TurboReady Probe: tiny test consumer. Reads the engine state exactly like the YT Music patch will
// (permission + ContentProvider + broadcast) and shows the subtitle that Android Auto would get.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    sourceSets["main"].java.srcDir("../shared/contract")
    namespace = "com.turboready.probe"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.turboready.probe"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    // One fixed signing key for every build (also on CI), so TurboReady updates install over the
    // old version. A new key would need an uninstall, which also takes YouTube Music's TurboReady
    // permission. Personal app: the key is kept in the repo on purpose (signing/README.md).
    signingConfigs.create("fixed") {
        storeFile = rootProject.file("signing/turboready.jks")
        storePassword = "8a2bd0d05c95aa6e69937413b6a75764"
        keyAlias = "turboready"
        keyPassword = "8a2bd0d05c95aa6e69937413b6a75764"
    }
    buildTypes.getByName("debug").signingConfig = signingConfigs.getByName("fixed")
    lint { abortOnError = false }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
}
