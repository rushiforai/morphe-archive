// Zaxor Google Maps Clean-Room Morphe Extension (Android API 29+)

extension {
    name = "extensions/maps.mpe"
}

android {
    namespace = "app.zaxor.extension.maps"
    sourceSets {
        getByName("main") { java.directories.add("../../shared-ui/src/main/java") }
    }
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        minSdk = 29
        val bundleVersion = rootProject.version.toString()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        buildConfigField("String", "BUNDLE_VERSION", "\"$bundleVersion\"")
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

// Keep Kotlin stdlib out of the plain Java extension dex injected into Google Maps.
configurations.matching {
    it.name == "releaseRuntimeClasspath" || it.name == "debugRuntimeClasspath" ||
        it.name == "releaseCompileClasspath" || it.name == "debugCompileClasspath"
}.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains", module = "annotations")
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
    testImplementation("org.json:json:20240303")
}
