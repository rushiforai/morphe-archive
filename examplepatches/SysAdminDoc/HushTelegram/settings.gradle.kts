import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.api.artifacts.component.ModuleComponentIdentifier

rootProject.name = "hushtelegram"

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
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/MorpheApp/registry")
            credentials {
                username = providers.gradleProperty("gpr.user").getOrElse(System.getenv("GITHUB_ACTOR"))
                password = providers.gradleProperty("gpr.key").getOrElse(System.getenv("GITHUB_TOKEN"))
            }
        }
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

// app.morphe:morphe-patches-gradle-plugin 2.2.0 brings kotlin-gradle-plugin 2.4.21 (and AGP
// 9.5.3) as runtimeElements dependencies, outside CVE-2026-53914 (GHSA-r937-wjx7-w2jp, the
// Kotlin build cache's deserialisation flaw, fixed in 2.4.20), so this classpath no longer
// forces a Kotlin version. 1.3.4 brought 2.4.10, inside it, and was forced to 2.4.20 here.
// :patches:buildDependencyReport's build-dependencies.json says which version actually
// resolved; gradle/verification-metadata.xml also keeps older versions' entries.
//
// The same classpath brings Bouncy Castle 1.80.2, by way of the patcher's 1.77 pin, the plugin's
// own bcprov 1.77 request (its bundle signer, which this build never hands a key: see buildAndroid
// in patches/build.gradle.kts) and the 1.80.2 that AGP 9.5.3's build tools ask for: 1.77 is
// inside all six advisories (CVE-2025-8916 1.44 to 1.78, CVE-2026-5588 1.67 to 1.83,
// CVE-2025-14813, CVE-2026-0636 fixed in 1.84, CVE-2026-8763, CVE-2026-13506 fixed in 1.85) and
// 1.80.2 is inside CVE-2026-8763 and CVE-2026-13506.
// :patches and :extensions:telegram each force their own graphs to
// the reviewed release, but neither reaches this one: a force on a project configuration cannot
// touch the classpath the plugins themselves resolve on, and that classpath is where the
// signing code actually runs. 1.87 is spelled out here rather than read from
// gradle/libs.versions.toml because the version catalog does not exist yet at this point in the
// build; the catalog pins the same value and says why it is that one. Move both together.
buildscript {
    configurations.all {
        val isSettingsClasspath = name == "classpath"
        resolutionStrategy.eachDependency {
            if (requested.group == "org.bouncycastle") {
                useVersion("1.87")
            }
            // Guava up to 33.7.1 has CVE-2026-102554 and up to 33.7.2 CVE-2026-118042. The Morphe
            // plugin 2.2.0 asks for 33.8.0-jre itself and its patcher for 33.5.0;
            // gradle/libs.versions.toml pins the same fixed release for the other graphs. Move both
            // together.
            if (requested.group == "com.google.guava" && requested.name == "guava") {
                useVersion(if (requested.version?.endsWith("-android") == true) "33.8.0-android" else "33.8.0-jre")
                because("The settings plugin must use the Guava release with the CVE-2026-118042 fix.")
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
            // Lang 3.16.0 has CVE-2025-48924. Keep these libraries on their existing API
            // lines and scope their alignment to the plugin's host classpath.
            if (isSettingsClasspath && requested.group == "org.apache.commons" && requested.name == "commons-lang3") {
                useVersion("3.20.0")
                because("The settings plugin must use the reviewed Commons Lang release.")
            }
            if (isSettingsClasspath && requested.group == "org.apache.httpcomponents" && requested.name == "httpclient") {
                useVersion("4.5.14")
                because("The settings plugin must use the reviewed HttpClient 4.5 release.")
            }
        }
    }
}

val allowMavenLocal = providers.gradleProperty("allowMavenLocal")
    .map(String::toBoolean)
    .getOrElse(false)

plugins {
    id("app.morphe.patches") version "2.2.0"
}

settings {
    extensions {
        defaultNamespace = "app.hushtelegram.extension"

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
