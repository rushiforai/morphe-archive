// Zaxor Messenger Morphe Extension (Android API 26+)

extension {
    name = "extensions/messenger.mpe"
}

android {
    namespace = "app.zaxor.extension.messenger"
    sourceSets {
        getByName("main") { java.directories.add("../../shared-ui/src/main/java") }
    }
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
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
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("org.robolectric:robolectric:4.18.1")
}
