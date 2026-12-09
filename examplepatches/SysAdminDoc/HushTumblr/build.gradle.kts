plugins {
    alias(libs.plugins.android.library) apply false
}

// One Bouncy Castle version across every module, because the request arrives in more places
// than any single module can see. The patcher pins 1.77 and the Android build tools (AGP 9.5.3)
// ask for 1.80.2. CVE-2025-8916 affects 1.44 through 1.78; 1.80.2 is fixed for that advisory.
// GitHub's advisory database lists bcprov 1.80.2 inside CVE-2026-8763 and CVE-2026-13506, so
// both requests remain affected;
// the reviewed release is the one gradle/libs.versions.toml pins, which says why it is that
// one. None of this reaches the payload injected into Tumblr. It is the build and signing
// classpath, and the repository's rule is that a known-affected component does not stay in a
// reproducible graph.
//
// Per module this was applied twice and still missed three graphs: :extensions:shared's release
// runtime classpath, which has no force of its own, and two configurations the Android plugin
// makes for itself. The settings classpath is forced separately in settings.gradle.kts, which
// resolves before this file exists.
val reviewedBouncyCastle = libs.versions.bouncycastle.get()
val reviewedGuava = libs.versions.guava.get()
val reviewedCommonsLang = libs.versions.commons.lang3.get()
val reviewedHttpClient = libs.versions.httpclient.get()
// No Netty pin: AGP 9.1.0's unified test platform brought Netty 4.1.93 and 4.1.110 (inside
// GHSA-c4c3-7fpv-j4q5) and was held at 4.1.138 here, but AGP 9.5.3's resolves only
// gradle-work-action, which asks for no Netty at all.
allprojects {
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.bouncycastle") {
                useVersion(reviewedBouncyCastle)
                because("The build classpath must use the reviewed Bouncy Castle release.")
            }
            if (requested.group == "com.google.guava" && requested.name == "guava") {
                useVersion(reviewedGuava)
                because("Guava tooling must include the reviewed security fix.")
            }
            if (requested.group == "org.apache.commons" && requested.name == "commons-lang3") {
                useVersion(reviewedCommonsLang)
                because("Commons Lang tooling must include the uncontrolled recursion fix.")
            }
            if (requested.group == "org.apache.httpcomponents" && requested.name == "httpclient") {
                useVersion(reviewedHttpClient)
                because("HttpClient tooling must use the reviewed 4.5 maintenance release.")
            }
        }
    }
}
