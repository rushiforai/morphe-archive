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

val redirectCentral = Action<ArtifactRepository> {
    if (this is MavenArtifactRepository &&
        url.host.equals("repo.maven.apache.org", ignoreCase = true)
    ) {
        setUrl("https://maven-central.storage-download.googleapis.com/maven2")
    }
}

gradle.settingsEvaluated {
    dependencyResolutionManagement.repositories.all(redirectCentral)
}

gradle.allprojects {
    repositories.all(redirectCentral)
    buildscript.repositories.all(redirectCentral)
}

configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions {
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}
