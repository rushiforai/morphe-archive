rootProject.name = "aqua-patches"

pluginManagement {
    repositories {
        google()
        maven {
            name = "GoogleMavenCentralMirror"
            url = uri("https://maven-central.storage-download.googleapis.com/maven2")
        }
        gradlePluginPortal()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

gradle.allprojects {
    val redirectCentral = Action<ArtifactRepository> {
        if (this is MavenArtifactRepository &&
            url.toString().startsWith("https://repo.maven.apache.org/maven2")
        ) {
            setUrl("https://maven-central.storage-download.googleapis.com/maven2")
        }
    }
    repositories.all(redirectCentral)
    buildscript.repositories.all(redirectCentral)
}

configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions {
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}
