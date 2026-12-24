rootProject.name = "jimaku-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

settings {
    extensions {
        defaultNamespace = "app.jimaku.extension"

        // Must be an absolute path, or the extension projects don't find it.
        proguardFiles(settingsDir.resolve("extensions/proguard-rules.pro").toString())
    }
}

// Signatures of the Morphe Patches classes the extension calls; compile only, never shipped.
include(":stub")
