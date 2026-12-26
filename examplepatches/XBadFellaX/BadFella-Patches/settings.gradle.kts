rootProject.name = "BadFella-Patches"

pluginManagement {
    // CI builds the pinned upstream sources without GitHub Packages access.
    providers.gradleProperty("morpheSourceRoot").orNull?.let { root ->
        includeBuild(file(root).resolve("morphe-patches-gradle-plugin"))
    }
    repositories {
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
    id("app.morphe.patches") version "2.0.0"
}

providers.gradleProperty("morpheSourceRoot").orNull?.let { root ->
    includeBuild(file(root).resolve("morphe-patcher")) {
        dependencySubstitution {
            substitute(module("app.morphe:morphe-patcher")).using(project(":"))
        }
    }
}
