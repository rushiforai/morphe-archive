rootProject.name = "morphe-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions {
        // Extensions for this bundle are compiled to DEX by the buildExtension tasks in
        // patches/build.gradle.kts, so the Android Gradle plugin and Android SDK are not required.
        projectsPath = null
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}
