rootProject.name = "hushmessenger"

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

// The Morphe patches plugin 2.3.1 (2.3.0 renamed it software.morphe.patches and published it on the Gradle Plugin
// Portal; app.morphe.patches stops at 2.2.0 on GitHub Packages) brings the Android Gradle plugin 9.5.3 and kotlin-gradle-plugin
// 2.4.21, outside CVE-2026-53914 (GHSA-r937-wjx7-w2jp, unsafe deserialization in the Kotlin build
// cache); 1.3.4 brought 2.4.10, inside it. Gradle 9.9.4 embeds kotlin-stdlib and kotlin-reflect 2.4.21
// too, but the Android build tools still ask for older stdlib-jdk7/jdk8, so every org.jetbrains.kotlin
// request is held to the plugin's 2.4.21. AGP 9.5.3 already runs device tests on Android Test Engine,
// so the 9.4.1 force plugin 2.1.1's AGP 9.1.0 needed is gone. The same classpath carries Bouncy
// Castle 1.77 (the patcher's pin and the plugin's own bundle signer) and 1.80.2 (AGP 9.5.3's build
// tools): 1.77 is inside CVE-2025-8916, CVE-2026-5588, CVE-2025-14813, CVE-2026-0636, CVE-2026-8763,
// CVE-2026-13506 and CVE-2026-97873, and 1.80.2 inside the last three. 1.87 is outside all seven and
// publishes bcprov, bcpkix and bcutil. Signing runs on this classpath, and a force inside a project
// can't reach it, so it's set here. Keep 1.87 in step with gradle/libs.versions.toml, which the
// version catalog can't supply this early in the build. Move the Kotlin line with the plugin's
// kotlin-gradle-plugin; gradle/verification-metadata.xml says which version actually resolved.
buildscript {
    configurations.all {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.jetbrains.kotlin") useVersion("2.4.21")
            if (requested.group == "org.bouncycastle") useVersion("1.87")
        }
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

settings {
    extensions {
        defaultNamespace = "app.hushmessenger.extension"
        proguardFiles(rootDir.resolve("extensions/proguard-rules.pro").absolutePath)
    }
}
