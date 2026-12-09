plugins {
    alias(libs.plugins.android.library) apply false
}

// One Bouncy Castle version across every module, because the request arrives in more places
// than any single module can see. The patcher pins 1.77 and the Android build tools (AGP 9.5.3)
// ask for 1.80.2. CVE-2025-8916 affects 1.44 through 1.78, CVE-2026-5588 affects 1.67 through
// 1.83 apart from the 1.80.2 and 1.81.1 maintenance releases, and CVE-2026-97873 affects
// everything before 1.86, so both requests remain affected;
// the reviewed release is the one gradle/libs.versions.toml pins, which says why it is that
// one. None of this reaches the payload injected into Pinterest. It is the build and signing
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
// AGP 9.1.0's unified test platform brought Netty 4.1.93 and 4.1.110 in two configurations this
// file used to hold at 4.1.138.Final. AGP 9.5.3's platform resolves one configuration
// (unified-test-platform-gradle-work-action) with no Netty in it, so the pin went with it.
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
