rootProject.name = "morphe-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.0"
}

configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions {
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}

// Resolve the shared patches library (and its extension counterpart) from a sibling
// checkout when one is present, so a build works without GitHub Packages credentials.
// The artifacts are otherwise pulled from https://maven.pkg.github.com/MorpheApp/registry
// as configured by the Morphe plugin.
file("../morphe-patches-library").let { libDir ->
    if (libDir.exists()) {
        includeBuild(libDir) {
            dependencySubstitution {
                substitute(module("app.morphe:morphe-patches-library")).using(project(":patch-library"))
                substitute(module("app.morphe:morphe-extensions-library")).using(project(":extension-library"))
                // The library requests the patcher under the registry-only coordinate,
                // but it is published to Maven Central under this one.
                substitute(module("app.morphe:morphe-patcher"))
                    .using(module("io.github.morpheapp:morphe-patcher:2.8.2"))
            }
        }
    }
}
