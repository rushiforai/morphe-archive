rootProject.name = "nql-patches"

pluginManagement {
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        gradlePluginPortal()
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

// Use one Central endpoint. A 429 from the plugin's duplicate Central
// repository otherwise aborts resolution before Gradle reaches JitPack.
dependencyResolutionManagement.repositories {
    remove(getByName("MavenRepo"))
    val mirror = maven("https://maven-central.storage-download.googleapis.com/maven2/") {
        content {
            // Morphe publishes both ARSCLib and its smali submodules on JitPack.
            excludeGroupByRegex("com[.]github[.]MorpheApp([.].*)?")
        }
    }
    remove(mirror)
    addFirst(mirror)
}
