import java.time.Duration
import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Not an app to install: a container for the cards' code and resources, loaded by livecard/carinfo/CardModule.
android {
    // The texts in every language, shared by the extension and the Compose cards.
    sourceSets["main"].java.srcDir("../../../extensions/extension/src/words/java")
    namespace = "app.mapsvoice.cards"
    compileSdk = 37          // Material 3 1.5.0 needs it to build
    defaultConfig {
        applicationId = "app.mapsvoice.cards"
        minSdk = 29          // Android 10, as the patched Maps
        targetSdk = 36
        versionCode = 1
        versionName = "1"
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
    dependenciesInfo { includeInApk = false }
    testOptions { unitTests {
        isIncludeAndroidResources = true
        all {
            it.maxHeapSize = "2g"
            it.timeout.set(Duration.ofMinutes(12))
            it.testLogging { events("started", "failed"); exceptionFormat = TestExceptionFormat.FULL }
            it.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2/")
        }
    } }
}

dependencies {
    val compose = "1.12.0"   // the Compose version Material 3 1.5.0 was released with
    implementation("androidx.compose.material3:material3:1.5.0")
    implementation("androidx.compose.ui:ui:$compose")
    implementation("androidx.compose.foundation:foundation:$compose")
    implementation("androidx.activity:activity-compose:1.13.0")   // brings the lifecycle and saved state owners
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}
