rootProject.name = "tracker-neutralizer"

pluginManagement {
    // Local builds without GitHub Packages access can build the Morphe Gradle plugin from source:
    //   ./gradlew -PmorphePluginSource=/path/to/morphe-patches-gradle-plugin :patches:buildAndroid
    // (and install morphe-patcher into ~/.m2, see README "Building").
    val pluginSource = providers.gradleProperty("morphePluginSource").orNull
    if (pluginSource != null) includeBuild(pluginSource)
    repositories {
        mavenLocal()
        gradlePluginPortal()
        google()
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/MorpheApp/registry")
            credentials {
                username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
                password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN")
            }
        }
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("app.morphe.patches") version "2.1.2"
}



// Computer-side patching and verification (not part of the patches file).
include(":runner")
