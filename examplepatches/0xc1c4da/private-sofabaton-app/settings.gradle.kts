pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

rootProject.name = "private-sofabaton"
settings {
    extensions {
        defaultNamespace = "org.local.x2"
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").absolutePath)
    }
}
