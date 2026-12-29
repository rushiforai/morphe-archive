plugins {
    alias(libs.plugins.android.library) apply false
}

// One Bouncy Castle version across every module, because the request arrives in more places
// than any single module can see. The patcher pins 1.77 and the Android build tools (AGP 9.5.3)
// ask for 1.80.2. 1.77 is inside CVE-2025-8916 (1.44 to 1.78) and CVE-2026-5588 (1.67 to 1.83,
// apart from the 1.80.2 and 1.81.1 maintenance releases), and both are inside CVE-2026-97873
// (everything before 1.86); the reviewed release is the one gradle/libs.versions.toml pins,
// which says why it is that one. None of this reaches the payload injected into PineDrama. It is the build and signing
// classpath, and the repository's rule is that a known-affected component does not stay in a
// reproducible graph.
//
// Per module this was applied twice and still missed three graphs: :extensions:shared's release
// runtime classpath, which has no force of its own, and two configurations the Android plugin
// makes for itself. The settings classpath is forced separately in settings.gradle.kts, which
// resolves before this file exists.
val reviewedBouncyCastle = libs.versions.bouncycastle.get()
// Guava the same way, for the same reason: the patcher's own graph and the Robolectric test graph
// each ask for a release inside CVE-2026-102554 and CVE-2026-118042, and the catalog's pin
// reaches only :patches. The catalog says which release and why.
val reviewedGuava = libs.versions.guava.get()
// commons-lang3 the same way: the lint tool's graph (AGP's androidLintTool configuration) reaches
// commons-compress 1.27.1 through sdklib, and it asks for 3.16.0, inside GHSA-j288-q9x7-2f5v (3.0 to
// 3.17.0). settings.gradle.kts sets the same 3.22.0 floor on the plugin classpath; move both together.
val reviewedCommonsLang3 = "3.22.0"
allprojects {
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.bouncycastle") {
                useVersion(reviewedBouncyCastle)
                because("The build classpath must use the reviewed Bouncy Castle release.")
            }
            if (requested.group == "com.google.guava" && requested.name == "guava") {
                useVersion(reviewedGuava)
                because("The build classpath must use the Guava release outside CVE-2026-102554 and CVE-2026-118042.")
            }
            if (requested.group == "org.apache.commons" && requested.name == "commons-lang3") {
                // A floor, not a force: only a 3.x below 3.18 moves, so a newer request keeps its version.
                val parts = requested.version.orEmpty().split('.').map { it.toIntOrNull() ?: -1 }
                if (parts.size >= 2 && parts[0] == 3 && parts[1] in 0..17) {
                    useVersion(reviewedCommonsLang3)
                    because("commons-lang3 3.0 to 3.17.0 is inside GHSA-j288-q9x7-2f5v.")
                }
            }
        }
    }
}
