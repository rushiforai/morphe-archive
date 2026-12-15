import app.morphe.patches.gradle.SettingsExtension

rootProject.name = "F4T"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("software.morphe.patches") version "2.3.0"
}

// R8 keeps the extension DEX small; debug bundles skip it so stack traces stay readable.
val noMinify = providers.gradleProperty("noMinify").orNull == "true"

configure<SettingsExtension> {
    extensions {
        if (!noMinify) {
            proguardFiles("proguard-rules.pro")
        }
    }
}

