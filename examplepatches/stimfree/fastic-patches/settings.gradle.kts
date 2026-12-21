rootProject.name = "fastic-patches"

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
