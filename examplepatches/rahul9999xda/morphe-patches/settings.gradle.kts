rootProject.name = "morphe-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        // Retained for the repository's pinned Smali fork dependency.
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    // Morphe Patches Gradle Plugin 2.3.0 (renamed official plugin ID).
    id("software.morphe.patches") version "2.3.0"
}
