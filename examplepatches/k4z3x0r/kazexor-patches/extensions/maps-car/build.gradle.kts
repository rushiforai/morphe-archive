// Zaxor Google Maps Android Auto Native Projection Extension (Android API 29+)

extension {
    name = "extensions/maps-car.mpe"
}

android {
    namespace = "app.zaxor.extension.maps.car"
    defaultConfig {
        minSdk = 29
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.isReturnDefaultValues = true
    }
}

configurations.matching {
    it.name == "releaseRuntimeClasspath" || it.name == "debugRuntimeClasspath"
}.configureEach {
    exclude(group = "org.jetbrains.kotlin")
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
    testImplementation("androidx.car.app:app:1.8.0-rc01")
}
