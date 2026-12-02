import java.util.Properties

rootProject.name = "fantalab-morphe-patches"

// Location of the Morphe tooling clones (morphe-patches-gradle-plugin, morphe-patcher,
// ARSCLib). Use -PmorpheTooling=/path, the ignored local.properties key morphe.toolingDir,
// or the default "../" (the layout bootstrap-deps.sh creates).
val localProperties = Properties().apply {
    val file = file("local.properties")
    if (file.isFile) file.inputStream().use { load(it) }
}
val toolingRoot = file(
    providers.gradleProperty("morpheTooling").orNull
        ?: localProperties.getProperty("morphe.toolingDir")
        ?: "..",
)

pluginManagement {
    val pluginToolingRoot = file(
        providers.gradleProperty("morpheTooling").orNull
            ?: java.util.Properties().apply {
                val propertiesFile = file("local.properties")
                if (propertiesFile.isFile) propertiesFile.reader().use { load(it) }
            }.getProperty("morphe.toolingDir")
            ?: "..",
    )

    repositories {
        mavenLocal()
        gradlePluginPortal()
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }

    // The Morphe Gradle plugin is only published on GitHub Packages, so it is built from a
    // local clone instead of requiring a read:packages token.
    check(pluginToolingRoot.resolve("morphe-patches-gradle-plugin").isDirectory) {
        "The Morphe Gradle plugin sources are missing. Run scripts/bootstrap-deps.sh first."
    }
    includeBuild(pluginToolingRoot.resolve("morphe-patches-gradle-plugin").absolutePath)
}

plugins {
    id("app.morphe.patches")
}

configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions {
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}

// Same for the patcher, which is also only published on GitHub Packages.
val patcherDirectory = toolingRoot.resolve("morphe-patcher")
check(patcherDirectory.isDirectory) {
    "The Morphe patcher sources are missing. Run scripts/bootstrap-deps.sh first."
}
includeBuild(patcherDirectory.absolutePath) {
    dependencySubstitution {
        substitute(module("app.morphe:morphe-patcher")).using(project(":"))
    }
}

// ARSCLib is used by the verification tasks to rename the manifest of a split APK.
includeBuild(toolingRoot.resolve("ARSCLib").absolutePath) {
    dependencySubstitution {
        substitute(module("com.github.MorpheApp:ARSCLib")).using(project(":"))
    }
}
