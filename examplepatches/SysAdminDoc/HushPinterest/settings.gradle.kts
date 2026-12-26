import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.api.artifacts.component.ModuleComponentIdentifier

rootProject.name = "hushpinterest"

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
// software.morphe.patches, which 2.2.0 published as app.morphe.patches on GitHub Packages) brings
// AGP 9.5.3 and kotlin-gradle-plugin
// 2.4.21, like 2.3.0 (2.3.1, 2026-12-14, only lets its task actions run under the configuration
// cache), outside CVE-2026-53914 (GHSA-r937-wjx7-w2jp); 1.3.4 brought 2.4.10, inside it, which
// is why this block used to hold every org.jetbrains.kotlin request at 2.4.21. Since 2.2.0 the
// classpath resolves kotlin-gradle-plugin, kotlin-stdlib and kotlin-reflect 2.4.21 by itself, so
// the force went; gradle/verification-metadata.xml is what says which version actually resolved.
//
// The settings classpath brings Bouncy Castle 1.80.2, by way of the patcher's 1.77 pin and the
// 1.80.2 that AGP 9.5.3's build tools (sdk-common 32.5.3, apkzlib and builder 9.5.3) ask for:
// 1.77 is inside all nine advisories (CVE-2025-8916 1.44 to 1.78, CVE-2026-5588 bcpkix 1.49 up
// to 1.84, CVE-2026-5598 bcprov 1.71 up to 1.84 apart from 1.80.2 and 1.81.1, CVE-2025-14813,
// CVE-2026-0636 fixed in 1.84, CVE-2026-8763, CVE-2026-13506, CVE-2026-12860 fixed in 1.85,
// CVE-2026-97873 fixed in 1.86), and 1.80.2 is inside CVE-2026-5588, CVE-2026-8763,
// CVE-2026-13506, CVE-2026-12860 and CVE-2026-97873.
// :patches and :extensions:pinterest each force their own graphs to
// the reviewed release, but neither reaches this one: a force on a project configuration cannot
// touch the classpath the plugins themselves resolve on, and that classpath is where the
// signing code actually runs. 1.87 is spelled out here rather than read from
// gradle/libs.versions.toml because the version catalog does not exist yet at this point in the
// build; the catalog pins the same value and says why it is that one. Move both together.
buildscript {
    configurations.all {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.bouncycastle") {
                useVersion("1.87")
            }
            // The settings classpath resolves before the version catalog exists. Keep these
            // reviewed host-tool pins aligned with gradle/libs.versions.toml.
            if (requested.group == "com.google.guava" && requested.name == "guava") {
                useVersion("33.8.0-jre")
            }
            if (requested.group == "org.apache.commons" && requested.name == "commons-lang3") {
                useVersion("3.22.0")
            }
            if (requested.group == "org.apache.httpcomponents" && requested.name == "httpclient") {
                useVersion("4.5.14")
            }
            // AGP's settings-plugin dependencies are build inputs, not shipped libraries.
            // jose4j <=0.9.5 has GHSA-3677-xxcr-wjqv; JDOM <=2.0.6 has
            // GHSA-2363-cqg2-863c. Keep the fixes on their existing release lines.
            if (requested.group == "org.bitbucket.b_c" && requested.name == "jose4j") {
                useVersion("0.9.7")
                because("The settings plugin must use the reviewed jose4j 0.9 release.")
            }
            if (requested.group == "org.jdom" && requested.name == "jdom2") {
                useVersion("2.0.6.1")
                because("The settings plugin must use the JDOM release with the XXE fix.")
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
        defaultNamespace = "app.hushpinterest.extension"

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

// The settings plugin still adds Morphe's GitHub Packages registry, which answers nobody without a
// token. Everything this build uses is on Maven Central, Google's repository, the Gradle Plugin
// Portal or JitPack, so the registry goes and a build from source needs no GitHub account.
dependencyResolutionManagement.repositories.removeIf { repository ->
    repository is MavenArtifactRepository && repository.url.host == "maven.pkg.github.com"
}

include(":patches:stub")

// Plugin dependencies live on the settings classpath, outside every project's configurations.
// Keep that resolved graph for the root project's advisory-report task. Resolving its external
// artifacts is still strict, so the normal reviewed-checksum verification applies to them too.
val settingsBuildGraphs = buildscript.configurations.filter { it.isCanBeResolved }.associate {
    "settings:${it.name}" to it.incoming.resolutionResult.rootComponent.get()
}
val settingsBuildArtifacts = buildscript.configurations.filter { it.isCanBeResolved }.map {
    it.incoming.artifactView { componentFilter { it is ModuleComponentIdentifier } }.files
}
gradle.rootProject {
    extensions.extraProperties.set("settingsBuildDependencyGraphs", settingsBuildGraphs)
    extensions.extraProperties.set("settingsBuildDependencyArtifacts", settingsBuildArtifacts)
}
