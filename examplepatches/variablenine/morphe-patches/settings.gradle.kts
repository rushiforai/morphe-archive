rootProject.name = "variablenine-patches"

pluginManagement {
    repositories {
        // Only used for local development with locally published Morphe artifacts.
        mavenLocal()
        gradlePluginPortal()
        google()
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}
