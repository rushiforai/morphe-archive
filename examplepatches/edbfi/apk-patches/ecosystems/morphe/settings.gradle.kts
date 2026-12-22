// SPDX-License-Identifier: AGPL-3.0-or-later
rootProject.name = "apk-patches-morphe"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

settings {
    extensions {
        defaultNamespace = "app.edbfi.extension"
        // R8 keeps the extension classes the patches call only with these rules; the plugin needs an absolute path.
        proguardFiles(rootDir.resolve("extensions/proguard-rules.pro").absolutePath)
    }
}
