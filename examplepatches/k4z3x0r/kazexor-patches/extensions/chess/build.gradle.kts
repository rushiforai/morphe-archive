// KazeXor Chess.com (Chess X0R) Morphe Extension (Android API 26+)

extension {
    name = "extensions/chess.mpe"
}

android {
    namespace = "app.zaxor.extension.chess"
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
    // Provided by Chess.com at runtime, never bundled into the patched APK.
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")
    compileOnly("androidx.annotation:annotation-jvm:1.9.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")
}

configurations.matching { it.name == "releaseRuntimeClasspath" || it.name == "debugRuntimeClasspath" }
    .configureEach { exclude(group = "org.jetbrains.kotlin") }
