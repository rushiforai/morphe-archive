rootProject.name = "thread-ripper-patches"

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
        // Must be an absolute path, or the extension subproject does not find it.
        proguardFiles(rootProject.projectDir.resolve("extensions/youtube/proguard-rules.pro").toString())
    }
}
