import org.gradle.api.artifacts.repositories.MavenArtifactRepository

rootProject.name = "hushpine"

pluginManagement {
    val allowLocalPlugins = providers.gradleProperty("allowMavenLocal")
        .map(String::toBoolean)
        .getOrElse(false)
    repositories {
        // Local plugin artifacts are useful while developing the plugin, but they must never
        // silently override the reviewed repositories used for a release build.
        if (allowLocalPlugins) mavenLocal()
        gradlePluginPortal()
        google()
        // No GitHub Packages here: plugin 2.3.1 is on the Gradle Plugin Portal, and the patcher
        // comes from Maven Central (see the registry removal after the settings block).
        // baksmali and smali come from a source build, resolved as com.github.MorpheApp.smali
        // rather than from Maven Central. The comment used to name iBotPeaches/smali, which the
        // build stopped using when the patches plugin switched forks at 1.3.2.
        //
        // google/smali 3.0.10 shipped officially on 2026-08-20, so "until official releases come
        // out again" is no longer the reason to keep this. The reason is that the pin has to be
        // whatever the patcher was built against: two copies of dexlib2 on the R8 classpath fail
        // buildAndroid with "Classpath type already present".
        maven { url = uri("https://jitpack.io") }
    }
}

// software.morphe:morphe-patches-gradle-plugin 2.3.1 (the Gradle Plugin Portal's
// software.morphe.patches, which 2.2.0 published as app.morphe.patches on GitHub Packages; 2.3.1
// only adds configuration cache support to its task actions over 2.3.0) brings
// kotlin-gradle-plugin 2.4.21, outside
// CVE-2026-53914 (GHSA-r937-wjx7-w2jp), and Gradle 9.9.3 and 9.9.4 embed the same Kotlin, so this
// classpath resolves kotlin-gradle-plugin, kotlin-stdlib and kotlin-reflect 2.4.21 without a
// force (2.4.21 also fixes KT-88453, a scripting stream the compiler left open). The force this
// block used to carry lifted the 2.4.10 that Gradle 9.8.2 embeds, which plugin 2.0.0 left in
// place; a build with plugin 2.2.0 and no force resolved no 2.4.10 even on 9.8.2. Only the empty
// kotlin-stdlib-jdk7/jdk8 compatibility jars stay at the 2.2.10 that AGP 9.5.3's tools ask for.
// gradle/verification-metadata.xml says which versions actually resolved.
//
// The same classpath brings Bouncy Castle 1.80.2, by way of the patcher's 1.77 pin, the plugin's
// own 1.77 (its bundle signer) and the 1.80.2 that AGP 9.5.3's build tools (sdk-common 32.5.3,
// apkzlib and builder 9.5.3) ask for: 1.77 is inside all seven advisories
// (CVE-2025-8916 1.44 to 1.78, CVE-2026-5588 1.67 to 1.83 apart from 1.80.2 and 1.81.1,
// CVE-2025-14813, CVE-2026-0636 fixed in 1.84, CVE-2026-8763, CVE-2026-13506 fixed in 1.85,
// CVE-2026-97873 fixed in 1.86), and 1.80.2 is inside CVE-2026-8763, CVE-2026-13506 and
// CVE-2026-97873 (GitHub's advisory database also lists its bcpkix inside CVE-2026-5588, which
// NVD's ranges leave out).
// :patches and :extensions:pinedrama each force their own graphs to
// the reviewed release, but neither reaches this one: a force on a project configuration cannot
// touch the classpath the plugins themselves resolve on, and that classpath is where the
// signing code actually runs. 1.87 is spelled out here rather than read from
// gradle/libs.versions.toml because the version catalog does not exist yet at this point in the
// build; the catalog pins the same value and says why it is that one. Move both together.
//
// Guava: plugin 2.3.1 asks for 33.8.0-jre itself, while the Android build tools ask for
// 33.4.0-jre and the patcher for 33.5.0-jre, both inside CVE-2026-102554 (fixed in 33.7.2) and
// CVE-2026-118042 (fixed in 33.8.0). The force keeps this classpath on the reviewed release
// whichever plugin asks for less next. Same reason as Bouncy Castle for spelling the version out;
// the catalog pins it too.
//
// The Android Gradle plugin brings jose4j 0.9.5 and jdom2 2.0.6 here, inside GHSA-3677-xxcr-wjqv
// (CVE-2024-29371, fixed in jose4j 0.9.6) and GHSA-2363-cqg2-863c (CVE-2021-33813, fixed in jdom2
// 2.0.6.1). Both fixes are patch releases of the same line (jose4j 0.9.7 also moves slf4j-api to
// 2.x, so it isn't taken). Only those two requests are replaced, so a later plugin asking for a
// newer version gets it. Take a replacement out once the plugin asks for a fixed version.
//
// The Android build tools' commons-compress 1.27.1 asks for commons-lang3 3.16.0, inside
// GHSA-j288-q9x7-2f5v (CVE-2025-48924, 3.0 to 3.17.0, fixed in 3.18.0): ClassUtils.getClass
// recurses without bound on a long name. The constraint is a floor at the newest release (3.22.0),
// so it stops mattering once the tools ask for that or later. build.gradle.kts lifts the same
// request in the lint tool's graph, which this block doesn't reach; move both together. All three
// run in the build only, never in the bundle.
buildscript {
    dependencies {
        constraints {
            classpath("org.apache.commons:commons-lang3:3.22.0") {
                because("GHSA-j288-q9x7-2f5v affects commons-lang3 3.0 to 3.17.0.")
            }
        }
    }
    configurations.all {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.bouncycastle") {
                useVersion("1.87")
            }
            if (requested.group == "com.google.guava" && requested.name == "guava") {
                useVersion("33.8.0-jre")
            }
            if (requested.group == "org.bitbucket.b_c" && requested.name == "jose4j" && requested.version == "0.9.5") {
                useVersion("0.9.6")
            }
            if (requested.group == "org.jdom" && requested.name == "jdom2" && requested.version == "2.0.6") {
                useVersion("2.0.6.1")
            }
        }
    }
}

val allowMavenLocal = providers.gradleProperty("allowMavenLocal")
    .map(String::toBoolean)
    .getOrElse(false)

plugins {
    id("software.morphe.patches") version "2.3.1"
}

settings {
    extensions {
        defaultNamespace = "app.morphe.extension"

        // Must resolve to an absolute path (not relative),
        // otherwise the extensions in subfolders will fail to find the proguard config.
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}

if (!allowMavenLocal) {
    val localMavenUrl = file(System.getProperty("user.home"))
        .resolve(".m2/repository")
        .toURI()
        .toString()
        .removeSuffix("/")
    val localRepositories = dependencyResolutionManagement.repositories.filter { repository ->
        repository is MavenArtifactRepository
                && repository.url.toString().removeSuffix("/") == localMavenUrl
    }
    localRepositories.forEach { repository ->
        dependencyResolutionManagement.repositories.remove(repository)
    }
}

// The settings plugin (2.3.1 too) still adds MorpheApp's GitHub Packages registry, with a token from
// GITHUB_TOKEN or gpr.key. Nothing resolves from it since the patcher moved to Maven Central as
// io.github.morpheapp:morphe-patcher (2.8.2), so it goes, and a build needs no GitHub credentials.
val gitHubPackages = dependencyResolutionManagement.repositories.filter { repository ->
    repository is MavenArtifactRepository && repository.url.host == "maven.pkg.github.com"
}
gitHubPackages.forEach { repository ->
    dependencyResolutionManagement.repositories.remove(repository)
}

include(":patches:stub")
