rootProject.name = "termux-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}
