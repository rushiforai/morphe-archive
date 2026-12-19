import app.morphe.hushthreads.buildlogic.BouncyCastleGuard
import app.morphe.hushthreads.buildlogic.VerifyBouncyCastleGraph

/**
 * Writes NOTICE into a Java constant, so the Licenses row shows exactly the file the repository
 * ships. Morphe's section 7b notice has to reach the person using the app, and a hand-kept copy
 * would drift from NOTICE the first time either changed.
 */
abstract class GenerateLicenseNotice : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val notice: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val text = notice.get().asFile.readText(Charsets.UTF_8).replace("\r\n", "\n")
        val literal = buildString {
            for (ch in text) {
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    else -> if (ch.code < 0x20 || ch.code > 0x7e) append("\\u%04x".format(ch.code)) else append(ch)
                }
            }
        }
        val directory = outputDir.get().asFile.resolve("app/morphe/extension/hushthreads/settings")
        directory.mkdirs()
        directory.resolve("LicenseNotice.java").writeText(
            "package app.morphe.extension.hushthreads.settings;\n\n" +
                "/** Generated from NOTICE by :extensions:threads:generateLicenseNotice. Do not edit. */\n" +
                "public final class LicenseNotice {\n" +
                "    public static final String TEXT = \"$literal\";\n\n" +
                "    private LicenseNotice() {\n    }\n}\n",
            Charsets.UTF_8,
        )
    }
}

val generateLicenseNotice = tasks.register<GenerateLicenseNotice>("generateLicenseNotice") {
    notice.set(rootProject.layout.projectDirectory.file("NOTICE"))
    outputDir.set(layout.buildDirectory.dir("generated/source/licenseNotice"))
}

extensions.getByType<com.android.build.api.variant.ApplicationAndroidComponentsExtension>().onVariants { variant ->
    variant.sources.java?.addGeneratedSourceDirectory(generateLicenseNotice, GenerateLicenseNotice::outputDir)
}

// Robolectric 4.18.1 asks for Bouncy Castle 1.86.2 twice: by name, through the bc-jdk18on-bom it
// imports, and with no version of its own for the bcprov module that BOM governs. Every request
// in this module is rewritten to the reviewed release so related test libraries cannot resolve
// at mixed versions. No production configuration contains this group, so none of it reaches
// the MPE payload.
//
// Checking the resolved graph afterwards would prove nothing: the rewrite above guarantees the
// answer, so a "wrong resolved version" branch could never run. What the rewrite hides, and what
// is worth failing on, is the request underneath it. When Robolectric moves to a version nobody
// has looked at, this build stops instead of quietly rewriting it away.
val safeBouncyCastleVersion = libs.versions.bouncycastle.get()
// 1.86.2 was checked on 2026-12-18 against the advisories the catalog names: it is past every
// one of the seven earlier ones (the last, CVE-2026-97873, ends before 1.86), and it is older than
// 1.87, whose release notes list the twelve CVEs it fixes. So it is rewritten to 1.87, as any
// request would be, because one reviewed release in the graph is easier to hold than two.
//
// The rule covers every graph in this module, lint's own tool classpath included, and AGP 9.5.3's
// lint asks for 1.80.2 there through sdk-common. The catalog's note on that request covers it: it is
// inside CVE-2026-8763, CVE-2026-13506 and CVE-2026-97873, and it is rewritten to 1.87 with the rest.
//
// bcprov-jdk18on arrives with no version of its own, because the BOM Robolectric imports carries
// the version for it. Reviewing that BOM is what covers it, so it is named here rather than by a
// version: the BOM's own request is reviewed above, and a module that turns up without one is a
// request nothing in this file chose the version for. Reading the constraint behind such a request
// instead was tried on 2026-09-15 and is worthless: the rewrite has already moved the BOM to the
// reviewed release by then, so every constraint it contributes names that release.
BouncyCastleGuard.rewrite(configurations, safeBouncyCastleVersion, setOf("1.80.2", "1.86.2", safeBouncyCastleVersion),
    setOf("bcprov-jdk18on"), "Every graph in this module must use the reviewed security release.")

// Every unit-test runtime classpath, each handed over as its resolution result while the build is
// configured, so the check reads no project state while it runs.
val verifyBouncyCastleTestGraph = tasks.register<VerifyBouncyCastleGraph>("verifyBouncyCastleTestGraph") {
    group = "verification"
    description = "Checks the unit-test graphs for unreviewed Bouncy Castle requests."
    val classpaths = configurations.filter { it.name.endsWith("UnitTestRuntimeClasspath") && it.isCanBeResolved }
    if (classpaths.isEmpty()) throw GradleException("This module has no unit-test runtime classpath to inspect.")
    for (classpath in classpaths) graphs.put(classpath.name, classpath.incoming.resolutionResult.rootComponent)
    safeVersion.set(safeBouncyCastleVersion)
}

// By type rather than by the one name. This module builds unit tests for debug only today, so
// testDebugUnitTest is the whole of it, but a second unit-test variant would otherwise start a
// test JVM on a graph nothing had looked at.
tasks.withType<Test>().configureEach {
    // The test JVMs leave jar_extract_*_tmp class files in this task's temporary folder (their
    // java.io.tmpdir) on every run, and nothing removes them. Tens of thousands piled up, and
    // the Morphe settings plugin walks this tree before every build, which held a build in
    // configuration for over fifteen minutes. Emptying it first keeps one run's worth at most.
    val scratch = temporaryDir
    doFirst { scratch.listFiles()?.forEach { it.deleteRecursively() } }
    dependsOn(verifyBouncyCastleTestGraph)
}

dependencies {
    compileOnly(project(":extensions:shared:library"))
    compileOnly(libs.annotation)
    testImplementation(project(":extensions:shared:library"))
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}

extension {
    name = "extensions/threads.mpe"
}

android {
    namespace = "app.morphe.extension.hushthreads"

    defaultConfig {
        // Threads 450 declares minSdk 28, so nothing below it can run this code.
        minSdk = 28
    }

    // Java 17, the level the Morphe extension plugin sets and the shared library compiles at, so the
    // two halves of the payload build alike. D8 desugars it for Threads' floor.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // The payload runs inside Threads. javac and Robolectric run on a modern JDK, so a call above
    // Threads' floor is green all the way to a phone, where it throws. NewApi reads the SDK_INT
    // guards; ObsoleteSdkInt catches a guard at or below the floor.
    lint {
        checkOnly += "NewApi"
        error += "NewApi"
        checkOnly += "ObsoleteSdkInt"
        error += "ObsoleteSdkInt"
        abortOnError = true
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            it.maxHeapSize = "1g"
            // LicenseNoticeTest holds NOTICE against the copy generated into the payload, and
            // NOTICE is outside this module, so without this Gradle calls the task up to date
            // after NOTICE changes and the comparison never runs.
            it.inputs.file(rootProject.layout.projectDirectory.file("NOTICE"))
                .withPropertyName("licenseNotice")
                .withPathSensitivity(PathSensitivity.RELATIVE)
            // PatchFamilyTest holds every family to patches-list.json, which sits outside this module
            // as well, so a push of the catalog alone would find these tests up to date.
            it.inputs.file(rootProject.layout.projectDirectory.file("patches-list.json"))
                .withPropertyName("patchList")
                .withPathSensitivity(PathSensitivity.RELATIVE)
            // PatchStatusWiringTest reads each patch's enableStatus call from the patch sources, so
            // a patch-only change (a misspelled status name) has to rerun these tests too.
            it.inputs.dir(rootProject.layout.projectDirectory.dir("patches/src/main/kotlin"))
                .withPropertyName("patchSources")
                .withPathSensitivity(PathSensitivity.RELATIVE)
            it.jvmArgs(
                "--add-opens=java.base/java.lang=ALL-UNNAMED",
                "--add-opens=java.base/java.util=ALL-UNNAMED",
                "--add-opens=java.base/java.io=ALL-UNNAMED",
                "--add-opens=java.base/java.net=ALL-UNNAMED",
                "--add-opens=java.base/java.security=ALL-UNNAMED",
                "--add-opens=java.base/java.text=ALL-UNNAMED",
                // Robolectric's FileDescriptor interceptor reaches the fd through SharedSecrets.
                "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
                "--add-opens=java.desktop/java.awt.font=ALL-UNNAMED",
                "--add-opens=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
            )
        }
    }
}
