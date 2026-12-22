rootProject.name = "hexain99-morphe-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

// The Gradle plugin that builds the Crack plugins into the patches file (patches/crack-plugins.gradle.kts)
// and that the Inject extension applies. It arrives with the Crack patches.
if (rootDir.resolve("palace-gradle-plugin").exists()) {
    includeBuild("palace-gradle-plugin")
}

// The versions of the libraries the Inject extension builds against, which move with Crack. The file
// arrives with the Crack patches.
val palaceVersions = rootDir.resolve("palace-gradle-plugin/gradle/palace.versions.toml")
if (palaceVersions.exists()) {
    dependencyResolutionManagement {
        versionCatalogs {
            create("palaceLibs") {
                from(files(palaceVersions))
            }
        }
    }
}

// R8 rules shared by all extensions. The file arrives with the Crack patches.
val extensionRules = rootProject.projectDir.resolve("extensions/proguard-rules.pro")
if (extensionRules.exists()) {
    configure<app.morphe.patches.gradle.SettingsExtension> {
        extensions {
            proguardFiles(extensionRules.toString())
        }
    }
}
