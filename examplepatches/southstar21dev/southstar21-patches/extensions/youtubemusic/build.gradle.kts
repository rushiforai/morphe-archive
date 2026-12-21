extension {
    name = "extensions/youtubemusic.mpe"
}

android {
    namespace = "app.southstar21.extension.youtubemusic"

    // The settings kit and glass helpers both apps use (extensions/shared), compiled into each.
    sourceSets["main"].java.srcDir("../shared/src/main/java")

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // Shown at the top of the settings menu.
        buildConfigField("String", "PATCHES_VERSION", "\"${rootProject.version}\"")
    }

    // Unit tests run on the JVM against android.jar's stubs. Android calls there answer 0, false
    // or null instead of throwing, so classes whose static settings touch Android still load.
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    testImplementation(libs.junit)
}

// The extension is plain Java. Kotlin's default stdlib dependency would add about 2.3 MB of
// unused dex to the .mpe, so keep it off the classpath.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains", module = "annotations")
}
