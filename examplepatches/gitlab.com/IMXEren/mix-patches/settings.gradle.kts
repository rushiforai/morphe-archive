rootProject.name = "mix-patches"

pluginManagement {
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
    id("app.morphe.patches") version "2.1.2"
}

dependencyResolutionManagement {
    versionCatalogs {
        // Libraries bundled in Sync.
        create("syncForRedditLibs") {
            from(files("extensions/reddit/sync/libs.versions.toml"))
        }
    }
}

settings {
    extensions {
        defaultNamespace = "app.mix.extension"

        proguardFiles(
            rootProject
                .projectDir
                .resolve("extensions/proguard-rules.pro")
                .toString()
        )
    }
}
