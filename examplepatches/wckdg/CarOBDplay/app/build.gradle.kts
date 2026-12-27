plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    // the public data contract, shared with the Probe app and copied into the YT Music patch
    sourceSets["main"].java.srcDir("../shared/contract")
    namespace = "com.turboready"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.turboready"
        minSdk = 28
        targetSdk = 35
        versionCode = 6
        versionName = "2.3"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }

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
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.3.0")
}
