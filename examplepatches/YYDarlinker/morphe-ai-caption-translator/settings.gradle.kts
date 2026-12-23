rootProject.name = "anchored-ai-captions"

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

include(":caption-contracts", ":caption-shared", ":translation-core")


configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions {
        // Shrinks the extension: unused library code (Kotlin standard library) is dropped.
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}
