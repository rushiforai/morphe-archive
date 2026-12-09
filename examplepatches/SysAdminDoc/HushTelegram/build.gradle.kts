plugins {
    alias(libs.plugins.android.library) apply false
}

// One Bouncy Castle version across every module, because the request arrives in more places
// than any single module can see. The patcher pins 1.77 and the Android build tools ask for
// 1.79 or, under AGP 9.5.3, 1.80.2, each inside advisories gradle/libs.versions.toml lists;
// the reviewed release is the one that file pins, which says why it is that
// one. None of this reaches the payload injected into Telegram. It is the build and signing
// classpath, and the repository's rule is that a known-affected component does not stay in a
// reproducible graph.
//
// Per module this was applied twice and still missed three graphs: :extensions:shared's release
// runtime classpath, which has no force of its own, and two configurations the Android plugin
// makes for itself. The settings classpath is forced separately in settings.gradle.kts, which
// resolves before this file exists.
val reviewedBouncyCastle = libs.versions.bouncycastle.get()
// AGP 9.5.3's unified test platform resolves one configuration (unified-test-platform-gradle-work-action)
// with no Netty in it, so the Netty 4.1 alignment the older platform needed is gone with it.
// Lint is a host tool that AGP 9.5.3 now resolves through each module's androidLintTool
// configuration (the older result listener graph that asked for the same two is gone). Its Lang
// 3.16.0 and HttpClient 4.5.6 requests have CVE-2025-48924 and CVE-2020-13956. Match the reviewed
// settings libraries on that graph while preserving requests on unrelated runtime classpaths.
val lintToolConfiguration = "androidLintTool"
val reviewedHostCommonsLang = "3.20.0"
val reviewedHostHttpClient = "4.5.14"
// Guava 4.0 to 33.7.1 has CVE-2026-102554 (unbounded allocation while deserializing), and 13.0 to
// 33.7.2 CVE-2026-118042 (quadratic HashBiMap and LinkedHashMultimap on chosen keys). Robolectric,
// AGP's lint tool and the patcher each ask for an older one, so every graph this build
// owns moves to the fixed release, on the variant line (jre or android) it asked for. The patcher's
// provided classpath is left alone: it records what Morphe Manager and the CLI run with, and
// rewriting it here would only relabel their Guava, not change it.
val reviewedGuava = libs.versions.guava.get().removeSuffix("-jre")
val patcherProvidedConfiguration = "patcherProvidedClasspath"
allprojects {
    configurations.configureEach {
        val isLintTool = name == lintToolConfiguration
        val isPatcherProvided = name == patcherProvidedConfiguration
        resolutionStrategy.eachDependency {
            if (!isPatcherProvided && requested.group == "com.google.guava" && requested.name == "guava") {
                useVersion(reviewedGuava + if (requested.version?.endsWith("-android") == true) "-android" else "-jre")
                because("Every graph this build owns must use the Guava release with the CVE-2026-118042 fix.")
            }
            if (requested.group == "org.bouncycastle") {
                useVersion(reviewedBouncyCastle)
                because("The build classpath must use the reviewed Bouncy Castle release.")
            }
            if (isLintTool && requested.group == "org.apache.commons" && requested.name == "commons-lang3") {
                useVersion(reviewedHostCommonsLang)
                because("The Android lint tool must use the reviewed Commons Lang release.")
            }
            if (isLintTool && requested.group == "org.apache.httpcomponents" && requested.name == "httpclient") {
                useVersion(reviewedHostHttpClient)
                because("The Android lint tool must use the reviewed HttpClient 4.5 release.")
            }
        }
    }
}
// AGP resolves its lint and annotation tools through detached configurations, which configureEach
// never sees, and those tools ask for Guava 33.3.1. A component metadata rule reaches every
// resolution in a module, detached ones included, so the extension modules move each component's
// Guava request there as well. :patches is left out, since it holds the patcher-provided record.
subprojects {
    if (path.startsWith(":extensions")) {
        dependencies.components.all {
            allVariants {
                withDependencies {
                    filter { it.group == "com.google.guava" && it.name == "guava" }.forEach { guava ->
                        val line = if (guava.versionConstraint.requiredVersion.endsWith("-android")) "-android" else "-jre"
                        guava.version { require(reviewedGuava + line) }
                    }
                }
            }
        }
    }
}
