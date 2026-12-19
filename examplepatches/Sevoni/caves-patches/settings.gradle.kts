rootProject.name = "caves-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.0"
}

// No extension module: every patch here is a pure dex edit, so there is no Java/Kotlin code to
// ship alongside the bundle (and therefore no Android SDK is needed to build the patches file).
