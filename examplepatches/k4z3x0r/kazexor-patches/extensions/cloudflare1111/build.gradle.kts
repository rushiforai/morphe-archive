// Zaxor 1.1.1.1 Morphe Extension (Android API 26+)

extension {
    name = "extensions/cloudflare1111.mpe"
}

android {
    namespace = "app.zaxor.extension.cloudflare1111"

    sourceSets {
        getByName("main") {
            java.srcDirs("../../shared-ui/src/main/java")
        }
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
}
