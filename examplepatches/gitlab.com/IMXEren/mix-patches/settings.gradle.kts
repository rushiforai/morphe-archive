rootProject.name = "mix-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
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
