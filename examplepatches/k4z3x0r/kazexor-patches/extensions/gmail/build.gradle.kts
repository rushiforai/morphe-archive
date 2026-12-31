// Zaxor Gmail Morphe Extension (Android API 26+)
// Portions derived from bearinmindcat/morphe-patches and Mlkem/Morphe (GPL-3.0).

extension {
    name = "extensions/gmail.mpe"
}

android {
    namespace = "app.zaxor.extension.gmail"

    sourceSets {
        getByName("main") {
            java.directories.add("../../shared-ui/src/main/java")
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

// Keep Kotlin stdlib out of the plain Java extension dex injected into Gmail.
configurations.matching {
    it.name == "releaseRuntimeClasspath" || it.name == "debugRuntimeClasspath" ||
        it.name == "releaseCompileClasspath" || it.name == "debugCompileClasspath"
}.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains", module = "annotations")
}

dependencies {
    compileOnly("com.google.guava:listenablefuture:1.0")
    testImplementation("com.google.guava:listenablefuture:1.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
