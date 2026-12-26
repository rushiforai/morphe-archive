import org.gradle.api.configuration.BuildFeatures
import org.gradle.kotlin.dsl.support.serviceOf
import java.nio.file.Files
import java.nio.file.LinkOption

rootProject.name = "microg-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

// This build never signs or publishes. The Morphe plugin signs the patches file when
// MORPHE_SIGNING_KEY or morphe-signing.key is present, so refuse to configure the build
// while either the variable (even empty) or a key file (even a symbolic link) exists.
// Only presence is checked: neither the variable nor the files are read.
val signingKeyVariable = "MORPHE_SIGNING_KEY"
val signingKeyFiles = listOf("morphe-signing.key", "morphe-signing.pub")

if (providers.environmentVariable(signingKeyVariable).isPresent || System.getenv().containsKey(signingKeyVariable)) {
    throw GradleException(
        "microG Patches signing guard: unset $signingKeyVariable. This build does not sign or publish patches files.",
    )
}
signingKeyFiles
    .filter { Files.exists(rootDir.toPath().resolve(it), LinkOption.NOFOLLOW_LINKS) }
    .takeIf { it.isNotEmpty() }
    ?.let {
        throw GradleException(
            "microG Patches signing guard: remove ${it.joinToString()} from the project root. " +
                "This build does not sign or publish patches files.",
        )
    }

// The configuration cache would skip the checks above on a cache hit.
if (gradle.serviceOf<BuildFeatures>().configurationCache.requested.getOrElse(false)) {
    throw GradleException("microG Patches signing guard: the configuration cache is not supported by this build.")
}

configure<app.morphe.patches.gradle.SettingsExtension> {
    // No extension projects.
    extensions.projectsPath = null
}

// The Morphe settings plugin also adds Maven Local and, when credentials are set, GitHub Packages.
// Resolve dependencies only from these public repositories.
dependencyResolutionManagement {
    @Suppress("UnstableApiUsage")
    repositories {
        clear()
        mavenCentral()
        google()
        maven("https://jitpack.io")
    }
}

// Signing and publishing tasks stay registered by the Morphe plugin but are disabled,
// and a task graph that contains any of them fails before anything runs.
fun isSigningOrPublishingTask(name: String): Boolean = name.equals("generateSigningKey", ignoreCase = true) ||
    name.startsWith("publish", ignoreCase = true) ||
    name.startsWith("sign", ignoreCase = true)

gradle.allprojects {
    tasks.configureEach {
        if (isSigningOrPublishingTask(name)) enabled = false
    }
}

gradle.taskGraph.whenReady {
    val refused = allTasks.filter { isSigningOrPublishingTask(it.name) }.map { it.path }
    if (refused.isNotEmpty()) {
        throw GradleException(
            "microG Patches publishing guard: refusing to run ${refused.joinToString()}. " +
                "Signing and publishing are disabled in this build.",
        )
    }
}
