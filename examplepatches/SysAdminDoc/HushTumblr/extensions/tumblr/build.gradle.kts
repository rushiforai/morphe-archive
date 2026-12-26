import org.gradle.api.artifacts.ModuleVersionIdentifier
import org.gradle.api.artifacts.component.ComponentIdentifier
import org.gradle.api.artifacts.component.ModuleComponentSelector
import org.gradle.api.artifacts.result.ResolvedComponentResult
import org.gradle.api.artifacts.result.ResolvedDependencyResult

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
        val directory = outputDir.get().asFile.resolve("app/hushtumblr/extension/tumblr/settings")
        directory.mkdirs()
        directory.resolve("LicenseNotice.java").writeText(
            "package app.hushtumblr.extension.tumblr.settings;\n\n" +
                "/** Generated from NOTICE by :extensions:tumblr:generateLicenseNotice. Do not edit. */\n" +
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

// Robolectric 4.18.1 asks for Bouncy Castle twice: by name for the bc-jdk18on-bom 1.86.2 it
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
// The 1.86.2 BOM puts bcprov at 1.86 (only bctls, which nothing here asks for, is 1.86.2). 1.86
// is past every one of the six advisories the catalog names (CVE-2025-8916 ends at 1.78,
// CVE-2026-5588 at 1.83, CVE-2025-14813 and CVE-2026-0636 at 1.84, CVE-2026-8763 and
// CVE-2026-13506 at 1.85), and GitHub's advisory database listed nothing for bcprov 1.86 on
// 2026-12-08. It is rewritten all the same, because one reviewed release in the graph is easier
// to hold than two. Robolectric 4.17's 1.85 BOM went with the move to 4.18.1.
val reviewedBouncyCastleRequests = setOf("1.86.2", safeBouncyCastleVersion)
// Modules Robolectric declares with no version of its own, because the BOM it imports carries
// the version for them. Reviewing that BOM is what covers these, so they are named here rather
// than by a version: the BOM's own request is reviewed above, and a module that turns up here
// without one is a request nothing in this file chose the version for.
//
// Reading the constraint behind such a request instead was tried on 2026-09-15 and is worthless:
// the rewrite has already moved the BOM to the reviewed release by then, so every constraint it
// contributes names that release and the check can never fail. Same trap as the resolved-version
// check described above.
val reviewedVersionlessBouncyCastleModules = setOf("bcprov-jdk18on")

configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.bouncycastle") {
            useVersion(safeBouncyCastleVersion)
            because("The Robolectric test graph must use the reviewed security release.")
        }
    }
}

/**
 * Reads every Bouncy Castle request off the unit-test graphs, where each edge keeps the version
 * its declaration asked for under the rewrite above. A set the rewrite filled while it ran was a
 * second copy once the configuration cache was on, and stayed empty in a build that reused a
 * stored graph.
 */
abstract class VerifyBouncyCastleTestGraph : DefaultTask() {
    @get:Input
    abstract val graphs: MapProperty<String, ResolvedComponentResult>

    @get:Input
    abstract val reviewedVersion: Property<String>

    @get:Input
    abstract val reviewedRequests: SetProperty<String>

    @get:Input
    abstract val reviewedVersionlessModules: SetProperty<String>

    @TaskAction
    fun verify() {
        val classpaths = graphs.get().toSortedMap()
        if (classpaths.isEmpty()) {
            throw GradleException("This module has no unit-test runtime classpath to inspect.")
        }
        val requested = sortedSetOf<String>()
        // Module names, kept apart from the versions so a name can never end up in the reviewed
        // version set by someone pasting it in.
        val unversioned = sortedSetOf<String>()
        for ((name, root) in classpaths) {
            val modules = mutableListOf<ModuleVersionIdentifier>()
            val visited = mutableSetOf<ComponentIdentifier>()
            val queue = ArrayDeque(listOf(root))
            while (queue.isNotEmpty()) {
                val component = queue.removeFirst()
                if (!visited.add(component.id)) continue
                component.moduleVersion?.takeIf { it.group == "org.bouncycastle" }?.let { modules += it }
                for (dependency in component.dependencies) {
                    // Counted whatever it is, including a request that carries no version of its
                    // own. One arriving through a platform or a BOM is the one most worth
                    // reading, because nothing in this file chose what it would otherwise have
                    // resolved to. Blank as well as null: a declaration with no version at all
                    // reports "", and a failure reading "asks for Bouncy Castle , which nobody has
                    // reviewed" says nothing a reader could act on.
                    (dependency.requested as? ModuleComponentSelector)?.takeIf { it.group == "org.bouncycastle" }?.let {
                        if (it.version.isNotBlank()) requested += it.version else unversioned += it.module
                    }
                    if (dependency is ResolvedDependencyResult) queue.addLast(dependency.selected)
                }
            }
            if (modules.isEmpty()) {
                throw GradleException("$name contains no Bouncy Castle module.")
            }
            logger.lifecycle(
                "Bouncy Castle in $name: " +
                    modules.distinctBy { "${it.group}:${it.name}:${it.version}" }.sortedBy { it.name }
                        .joinToString(", ") { "${it.name}:${it.version}" }
            )
        }

        val unreviewed = (requested - reviewedRequests.get()).sorted() +
            (unversioned - reviewedVersionlessModules.get()).sorted()
                .map { "$it with no version of its own" }
        if (unreviewed.isNotEmpty()) {
            throw GradleException(
                "The test graph now asks for Bouncy Castle " + unreviewed.joinToString(", ") +
                    ", which nobody has reviewed. It is being rewritten to ${reviewedVersion.get()}. " +
                    "Check the advisory for the requested release, then add a version to " +
                    "reviewedBouncyCastleRequests, or a module asking for no version of its own " +
                    "to reviewedVersionlessBouncyCastleModules once you have read what carries " +
                    "its version, or move the pin."
            )
        }
    }
}

val verifyBouncyCastleTestGraph = tasks.register<VerifyBouncyCastleTestGraph>("verifyBouncyCastleTestGraph") {
    group = "verification"
    description = "Checks the unit-test graphs for unreviewed Bouncy Castle requests."
    // Only the unit-test graphs: a full build report also resolves AGP's host-tool graphs, whose
    // requests must not enter Robolectric's review. The rewrite above still covers every
    // configuration. Looked up while configuring, since a task action that reaches the project
    // breaks the configuration cache.
    graphs.convention(emptyMap())
    configurations.filter { it.name.endsWith("UnitTestRuntimeClasspath") && it.isCanBeResolved }.forEach {
        graphs.put(it.name, it.incoming.resolutionResult.rootComponent)
    }
    reviewedVersion.set(safeBouncyCastleVersion)
    reviewedRequests.set(reviewedBouncyCastleRequests)
    reviewedVersionlessModules.set(reviewedVersionlessBouncyCastleModules)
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
    // OkHttp's names as Tumblr keeps them, for the upload split (#21). Tumblr's own OkHttp runs.
    compileOnly(project(":okhttp-stub"))
    testImplementation(project(":extensions:shared:library"))
    testImplementation(project(":okhttp-stub"))
    testImplementation(libs.junit)
    testImplementation("org.robolectric:robolectric:4.18.1")
}

extension {
    name = "extensions/tumblr.mpe"
}

android {
    namespace = "app.hushtumblr.extension.tumblr"

    defaultConfig {
        // Tumblr 47.7.0.108 declares API 26, and the settings manifest patch holds the patched
        // APK to at least this floor.
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // The payload runs inside Tumblr. javac and Robolectric run on a modern JDK, so a call above
    // Tumblr's floor is green all the way to a phone, where it throws. NewApi reads the SDK_INT
    // guards; ObsoleteSdkInt catches a guard at or below the floor.
    lint {
        for (id in listOf("NewApi", "ObsoleteSdkInt", "Recycle", "HandlerLeak", "StaticFieldLeak", "WrongThread", "DefaultLocale")) {
            checkOnly += id
            error += id
        }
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
