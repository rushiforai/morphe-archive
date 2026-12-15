rootProject.name = "morphe-ytvr-patches"

pluginManagement {
    repositories {
        mavenLocal()
        gradlePluginPortal()
        google()
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    // 2.3.1: the version the official bundle (morphe-patches v2.6.0) builds with. It applies
    // PatchesPlugin to the `patches` subproject; no `extensions/` dir here carries a build
    // file, so our javac+d8 pipeline in patches/build.gradle.kts keeps owning the extension
    // dex. Bundle signing stays opt-in (MORPHE_SIGNING_KEY or a root morphe-signing.key).
    id("software.morphe.patches") version "2.3.1"
}

// A local morphe-patcher clone is used only when explicitly requested with
// -PuseLocalPatcher=true, and only when its version matches the catalog. The default resolves
// the published artifact from Maven Central: a clean local clone is byte-for-byte the release
// anyway, and compiling it here adds noise and can pull the local clone out of step with CI.
// The patcher and the smali jar are a versioned PAIR; a version-mismatched sibling must not
// substitute its classes over the pinned pair (that only bites at R8, or later, silently).
val useLocalPatcher = providers.gradleProperty("useLocalPatcher").orNull?.toBoolean() ?: false
val catalogPatcherVersion = file("gradle/libs.versions.toml").readText()
    .lineSequence()
    .firstOrNull { it.trim().startsWith("morphe-patcher =") }
    ?.substringAfter("= \"")?.substringBefore("\"")
if (useLocalPatcher) {
    val siblingDir = file("../morphe-patcher")
    val siblingProps = java.util.Properties()
    val siblingPropsFile = file("../morphe-patcher/gradle.properties")
    if (!siblingDir.isDirectory || !siblingPropsFile.isFile) {
        throw GradleException(
            "-PuseLocalPatcher=true was requested but ../morphe-patcher is not a clone with " +
                "gradle.properties",
        )
    }
    siblingPropsFile.inputStream().use { siblingProps.load(it) }
    val siblingVersion = siblingProps.getProperty("version")
    if (siblingVersion != catalogPatcherVersion) {
        throw GradleException(
            "../morphe-patcher is v$siblingVersion but the catalog pins morphe-patcher " +
                "$catalogPatcherVersion; check out v$catalogPatcherVersion to use the local " +
                "composite build (the smali pin pairs with it).",
        )
    }
    includeBuild(siblingDir) {
        dependencySubstitution {
            substitute(module("io.github.morpheapp:morphe-patcher")).using(project(":"))
        }
    }
}
