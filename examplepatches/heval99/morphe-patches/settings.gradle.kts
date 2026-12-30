rootProject.name = "morphe-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    // Since 2.3.0 the plugin, morphe-patcher and morphe-patches-library come from the Gradle Plugin Portal and
    // Maven Central, so the build needs no GitHub token.
    id("software.morphe.patches") version "2.3.1"
}
