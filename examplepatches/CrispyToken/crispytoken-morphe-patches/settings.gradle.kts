rootProject.name = "crispytoken-morphe-patches"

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
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}

// Compile-only stubs of REDCON's obfuscated game classes, consumed by the fort-mod-loader
// extension via compileOnly. Deliberately OUTSIDE extensions/ so the Morphe patches plugin
// (which auto-applies com.android.application to everything it discovers there) never touches
// it — it stays a plain Android library.
include(":redcon-stubs")
