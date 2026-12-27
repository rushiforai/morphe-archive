extension {
    name = "extensions/maps.mpe"
}

android {
    namespace = "org.ungoogled.extension"
    sourceSets.getByName("main").java.srcDir(rootProject.file("support/navigation-startup/src/main/java"))
    sourceSets.getByName("main").java.srcDir(rootProject.file("support/navigation-alerts/src/main/java"))
    testOptions { unitTests.isIncludeAndroidResources = true }

    defaultConfig {
        // The Maps build we patch from requires Android 12L, but people also patch a
        // 26.36.04 build that runs on Android 10 (issue #8: an Android 11 insets call
        // crashed every screen of ours there), so lint has to hold us to API 29.
        minSdk = 29
    }
}

// The extension is plain Java. Without this the Kotlin Gradle plugin's default
// stdlib dependency gets dexed into the extension -- ~1,100 kotlin.* classes
// merged into Maps for nothing.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains", module = "annotations")
}

// The tests read the data patched into Maps, which Gradle cannot see: without this it would skip them after an update.
tasks.withType<Test>().configureEach { inputs.dir(rootProject.file("patches/src/main/resources")) }

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
    // Cronet's proxy API, which Maps bundles; see stub/.
    compileOnly(project(":extensions:maps:stub"))
}
