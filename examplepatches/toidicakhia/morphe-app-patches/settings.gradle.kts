rootProject.name = "morphe-app-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}
