rootProject.name = "degener-360-morphe-patches"

pluginManagement {
    // The Morphe Gradle plugin and Morphe Patcher are only published to GitHub Packages, which needs a GitHub
    // token even to read. scripts/bootstrap-deps.sh clones their public sources instead, which this builds.
    if (!settingsDir.resolve("deps/morphe-patches-gradle-plugin").isDirectory) {
        throw GradleException("deps/ is missing, run scripts/bootstrap-deps.sh first")
    }
    includeBuild("deps/morphe-patches-gradle-plugin")

    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("app.morphe.patches")
}

// Replaces app.morphe:morphe-patcher with the source build.
includeBuild("deps/morphe-patcher")
