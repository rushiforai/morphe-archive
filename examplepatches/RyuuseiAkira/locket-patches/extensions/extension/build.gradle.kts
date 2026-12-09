// extensions/extension/build.gradle.kts
// Kotlin Gradle DSL / Morphe Extension (Android API 26+) / Locket Patches runtime settings UI

extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "io.github.ryuuseiakira.locket.extension"
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        minSdk = 26
        val bundleVersion = rootProject.version.toString()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        buildConfigField("String", "BUNDLE_VERSION", "\"$bundleVersion\"")
    }
    lint {
        checkOnly += "NewApi"
        abortOnError = true
        checkReleaseBuilds = false
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.all {
            it.useJUnitPlatform()
        }
    }
}

dependencies {
    testImplementation(libs.junit.jupiter.api)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.platform.launcher)
}
