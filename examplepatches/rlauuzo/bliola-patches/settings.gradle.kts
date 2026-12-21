rootProject.name = "bliola-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

dependencyResolutionManagement {
    repositories {
        // Only phoenix-runtime comes from Reseam, so its lookups skip the other repositories.
        exclusiveContent {
            forRepository { maven("https://git.reseam.app/api/packages/reseam/maven") }
            filter { includeGroup("app.reseam") }
        }
    }
}

configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions {
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}
