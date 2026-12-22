import app.hushpinterest.bundle.BuildDependencyGraph
import app.hushpinterest.bundle.BundleFile
import app.hushpinterest.bundle.PayloadGraph
import app.hushpinterest.bundle.Sbom
import app.hushpinterest.bundle.WriteBuildDependencyReport
import app.hushpinterest.bundle.WriteReleaseSbom
import app.morphe.patches.gradle.ExtensionExtension
import app.morphe.patches.gradle.ExtensionPlugin
import app.morphe.patches.gradle.PatchesExtension
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedComponentResult
import java.io.File

/** SOURCE_DATE_EPOCH, when the environment sets one. It wins over everything below. */
val sourceDateEpochFromEnvironment: Long? =
    providers.environmentVariable("SOURCE_DATE_EPOCH").orNull?.trim()?.toLongOrNull()

/**
 * What `git status --porcelain` says the working tree holds that HEAD doesn't, read once as the
 * build starts: a line for each change, none for a clean tree, and null when git couldn't say (no
 * git, no repository). Untracked files count, since a new source compiles in whether or not it's
 * committed; ignored ones don't. No optional locks, so reading the tree never refreshes the index
 * under a git command running in the same checkout.
 */
val uncommittedChanges: List<String>? = try {
    providers.exec {
        commandLine("git", "--no-optional-locks", "status", "--porcelain")
        workingDir = rootProject.projectDir
    }.standardOutput.asText.get().lines().filter { it.isNotBlank() }
} catch (_: Exception) {
    null
}

/**
 * The moment the bundle says it was built.
 *
 * Two builds of one commit used to differ in exactly one field, the manifest's Timestamp, so a
 * third party could rebuild the bundle and never match the published hash: a checksum then
 * attests to one file rather than to the source it came from. This pins the field to
 * SOURCE_DATE_EPOCH when the environment sets one, otherwise to the commit being built,
 * otherwise to zero. Anything read from the clock would put the difference straight back.
 *
 * A tree with uncommitted changes isn't the commit, so it gets zero as well. Stamped with HEAD's
 * time whatever the tree held, a bundle built while someone else had uncommitted edits in a shared
 * checkout read as a clean build of HEAD, and once the edits were gone nothing could tell. The
 * release receipt holds the stamp to the commit it names, so it refuses that bundle now. Only the
 * tree as the build starts is seen here: scripts/build-release-receipt.ps1 also refuses a bundle
 * older than any of its sources, which is the trace an edit made and put back later leaves.
 */
val sourceDateEpoch: Long = run {
    sourceDateEpochFromEnvironment?.let { return@run it }
    // Only a tree git calls clean is the commit its time would name.
    if (uncommittedChanges?.isEmpty() != true) return@run 0L
    try {
        providers.exec {
            commandLine("git", "log", "-1", "--format=%ct")
            workingDir = rootProject.projectDir
            isIgnoreExitValue = true
        }.standardOutput.asText.orNull?.trim()?.toLongOrNull() ?: 0L
    } catch (_: Exception) {
        // No git, or no repository. Zero is stable, which is the only property that matters.
        0L
    }
}

group = "app.morphe"

patches {
    about {
        name = "HushPinterest"
        description = "HushPinterest patches for Pinterest, built for Morphe. Promoted pins leave the home feed, search, related pins and boards, and a second switch hides the pins Pinterest labels as AI."
        source = "https://github.com/SysAdminDoc/HushPinterest"
        author = "SysAdminDoc"
        contact = "https://github.com/SysAdminDoc/HushPinterest/issues"
        website = "https://github.com/SysAdminDoc/HushPinterest"
        license = "GNU General Public License v3.0, with additional GPL section 7 requirements"
    }
}

// The Morphe patcher asks for Bouncy Castle 1.77 and the Android build tools ask for 1.80.2
// (AGP 9.5.3; AGP 9.1.0 asked for 1.79): 1.77 is inside all six advisories
// (CVE-2025-8916 1.44 to 1.78, CVE-2026-5588 1.67 to 1.83, CVE-2025-14813, CVE-2026-0636
// fixed in 1.84, CVE-2026-8763, CVE-2026-13506 fixed in 1.85) and 1.80.2 is inside
// CVE-2026-8763 and CVE-2026-13506. None of it reaches the
// payload, and the APK a user gets is
// signed by their own Manager with its own patcher, so this is the build and signing classpath
// here rather than anything shipped. The repository's rule is that a known-affected component
// does not stay in a reproducible graph either way. Every request is rewritten to the reviewed
// release the catalog pins, the same treatment :extensions:pinterest gives its test graph.
val safeBouncyCastleVersion = libs.versions.bouncycastle.get()
// What the patcher and the Android build tools are known to ask for. A request for anything
// else is a version nobody has read the advisories for, and the gate below stops the build on
// it rather than rewriting it away in silence.
val reviewedBouncyCastleRequests = setOf("1.77", "1.79", "1.80.2", safeBouncyCastleVersion)
// Guarded by hand rather than with a synchronized collection wrapper: in a Kotlin build script
// `java` is the Java extension, so the java.util package cannot be named here.
val requestedBouncyCastleVersions = sortedSetOf<String>()

configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.bouncycastle") {
            // Recorded before the rewrite, and recorded as a name rather than dropped when the
            // request carries no version of its own: a request arriving through a platform or
            // a constraint would otherwise be rewritten and never counted.
            // Blank as well as null: a declaration with no version reports "" rather than null,
            // and a plain ?: leaves the failure message with an empty name in it.
            val asked = requested.version?.takeIf { it.isNotBlank() } ?: "a request with no version of its own"
            synchronized(requestedBouncyCastleVersions) { requestedBouncyCastleVersions.add(asked) }
            useVersion(safeBouncyCastleVersion)
            because("The build classpath must use the reviewed Bouncy Castle release.")
        }
    }
}

val verifyBouncyCastleBuildGraph = tasks.register("verifyBouncyCastleBuildGraph") {
    group = "verification"
    description = "Checks this module's resolvable graphs for unreviewed Bouncy Castle requests."

    doLast {
        // Resolving is what runs the rewrite above, so the requests are collected here rather
        // than read out of a set nothing has filled yet. Checking the resolved version instead
        // would prove nothing: the rewrite guarantees that answer, so its failure branch could
        // never run. The request underneath it is the live fact.
        // Named rather than "every resolvable configuration": the ones the patcher's graph
        // actually arrives on. Resolution failures are not caught. A swallowed one is how this
        // gate first passed while reporting a single module, because dependency verification
        // was refusing the very artifacts the force had just introduced.
        val inspected = listOf("patcherProvidedClasspath", "compileClasspath", "runtimeClasspath",
            "testCompileClasspath", "testRuntimeClasspath")
        val seen = sortedMapOf<String, String>()
        val missing = mutableListOf<String>()
        for (name in inspected) {
            val configuration = configurations.findByName(name)
            if (configuration == null || !configuration.isCanBeResolved) {
                missing += name
                continue
            }
            val modules = configuration.incoming.resolutionResult.allComponents
                .mapNotNull { it.moduleVersion?.takeIf { module -> module.group == "org.bouncycastle" } }
            for (module in modules) seen[module.name] = module.version
        }
        if (missing.isNotEmpty()) {
            throw GradleException(
                "These configurations were not there to inspect: " + missing.joinToString(", ") +
                    ". The plugin renamed them, so this gate is looking at the wrong graph."
            )
        }
        // Named, not merely non-empty. A module that fails to resolve is absent from
        // allComponents rather than raising, so a force at a version that does not publish a
        // module leaves this reporting the ones that did resolve and passing. That is exactly
        // what 1.85.2 did: it is a bcprov-only release, and bcpkix and bcutil read FAILED in
        // the dependency report while this gate said the graph was clean.
        val expected = setOf("bcpkix-jdk18on", "bcprov-jdk18on", "bcutil-jdk18on")
        val absent = expected - seen.keys
        if (absent.isNotEmpty()) {
            throw GradleException(
                "Bouncy Castle " + absent.sorted().joinToString(", ") + " is not on the build " +
                    "graph. Either the force names a version that does not publish it, or the " +
                    "patcher stopped bringing it and this gate is now blind."
            )
        }
        val wrong = seen.filterValues { it != safeBouncyCastleVersion }
        if (wrong.isNotEmpty()) {
            throw GradleException(
                "Bouncy Castle resolved at " + wrong.entries.joinToString(", ") { "${it.key}:${it.value}" } +
                    " rather than the reviewed $safeBouncyCastleVersion."
            )
        }
        logger.lifecycle(
            "Bouncy Castle on the build graph: " + seen.entries.joinToString(", ") { "${it.key}:${it.value}" }
        )

        val requested = synchronized(requestedBouncyCastleVersions) { requestedBouncyCastleVersions.toSet() }
        val unreviewed = requested - reviewedBouncyCastleRequests
        if (unreviewed.isNotEmpty()) {
            throw GradleException(
                "The build graph now asks for Bouncy Castle " + unreviewed.sorted().joinToString(", ") +
                    ", which nobody has reviewed. It is being rewritten to $safeBouncyCastleVersion. " +
                    "Check the advisory for the requested release, then add it to " +
                    "reviewedBouncyCastleRequests or move the pin."
            )
        }
    }
}

// The fixture tests read manifests and resource tables with ARSCLib, and the patcher they drive
// runs on it too. REAndroid's ARSCLib and MorpheApp's fork share the com.reandroid packages, so
// with both on a test classpath which class a test got came down to classpath order. One
// provider on each test graph, and it has to be the build the patcher brings.
val verifyArscLibTestGraph = tasks.register("verifyArscLibTestGraph") {
    group = "verification"
    description = "Checks the test graphs carry one ARSCLib, the build the patcher brings."

    doLast {
        fun arscLibs(name: String): List<String> {
            val configuration = configurations.findByName(name)?.takeIf { it.isCanBeResolved }
                ?: throw GradleException(
                    "$name was not there to inspect. The plugin renamed it, so this gate is looking at the wrong graph."
                )
            return configuration.incoming.resolutionResult.allComponents
                .mapNotNull { it.moduleVersion?.takeIf { module -> module.name.equals("arsclib", ignoreCase = true) } }
                .map { "${it.group}:${it.name}:${it.version}" }
                .distinct()
                .sorted()
        }
        fun named(found: List<String>) = found.ifEmpty { listOf("no ARSCLib") }.joinToString(", ")

        val patcher = arscLibs("patcherProvidedClasspath")
        if (patcher.size != 1) {
            throw GradleException("The patcher brings ${named(patcher)}, so there is no one build for the tests to match.")
        }
        for (name in listOf("testCompileClasspath", "testRuntimeClasspath")) {
            val found = arscLibs(name)
            if (found != patcher) {
                throw GradleException(
                    "$name carries ${named(found)} where the patcher brings ${patcher.single()}. " +
                        "Point the arsclib pin in gradle/libs.versions.toml at the patcher's and drop any other ARSCLib."
                )
            }
        }
        logger.lifecycle("ARSCLib on the test graphs: ${patcher.single()}")
    }
}

// By type rather than by the one name, so a second test task cannot start on a graph nothing
// has looked at. :patches:test and :patches:fixtureTest are what scripts/pre-push.ps1 runs when a
// patch source changes.
tasks.withType<Test>().configureEach {
    dependsOn(verifyBouncyCastleBuildGraph, verifyArscLibTestGraph)
}

// Patcher 2.7.0 stopped shipping kotlin-reflect. Without it an option's KType prints
// "java.lang.String (Kotlin reflection is not available)" into patches-list.json instead of
// "kotlin.String". The list generator is the one reader of option types, so only its classpath
// gets it. The dependency is declared on a scope and resolved through its own configuration,
// since Gradle 9 deprecates the `by configurations.creating` delegate. The resolvable one keeps
// the old name, so the resolved-dependency report lists the same graph under it.
val patchListReflectDependencies = configurations.dependencyScope("patchListReflectDependencies")
val patchListReflect = configurations.resolvable("patchListReflect") {
    extendsFrom(patchListReflectDependencies.get())
}

dependencies {
    add(patchListReflectDependencies.name, libs.kotlin.reflect)

    compileOnly(libs.morphe.patcher)

    // Used by JsonGenerator.
    implementation(libs.gson)

    // Required due to smali, or build fails. Can be removed once smali is bumped.
    implementation(libs.guava)

    // Android API stubs defined here.
    compileOnly(project(":patches:stub"))

    // The register and instruction helpers under app.morphe.util are the only thing tested
    // here. They take dexlib2 methods, so the patcher has to be on the test runtime classpath
    // as well as the compile one.
    testImplementation("junit:junit:4.13.2")
    testImplementation(libs.morphe.patcher)
    // Reads the signing certificate of every retained fixture. The patcher already brings this
    // exact version at run time; this puts it on the test compile classpath as well.
    testImplementation("com.android.tools.build:apksig:9.1.1")
    // Reads the manifests and resource tables of the fixtures. The patcher brings this exact
    // build at run time only; this puts it on the test compile classpath as well, and
    // verifyArscLibTestGraph keeps the two the same.
    testImplementation(libs.arsclib)
}

val buildDependencyReport = tasks.register<WriteBuildDependencyReport>("buildDependencyReport") {
    group = "verification"
    description = "Reports resolved build, test and provided libraries separately from the shipped SBOM."
    gradleVersion.set(project.gradle.gradleVersion)
    output.set(layout.buildDirectory.file("dependency-reports/build-dependencies.json"))
}
// Each graph is resolved by a task belonging to its project, as the payload SBOM tasks are.
// Wait for every plugin to finish creating configurations before collecting the resolvable ones.
gradle.projectsEvaluated {
    val graphTasks = rootProject.allprojects.sortedBy { it.path }.map { dependencyProject ->
        dependencyProject.tasks.register<BuildDependencyGraph>("resolvedBuildDependencyGraph") {
            graphs.convention(emptyMap())
            output.set(dependencyProject.layout.buildDirectory.file("dependency-reports/resolved-graph.tsv"))
            val configurations = dependencyProject.configurations.filter { it.isCanBeResolved }
                .map { "${dependencyProject.path}:${it.name}" to it } +
                dependencyProject.buildscript.configurations.filter { it.isCanBeResolved }
                    .map { "${dependencyProject.path}:buildscript:${it.name}" to it }
            for ((name, configuration) in configurations) {
                graphs.put(name, configuration.incoming.resolutionResult.rootComponent)
                artifactFiles.from(configuration.incoming.artifactView {
                    componentFilter { it is ModuleComponentIdentifier }
                }.files)
            }
            if (dependencyProject == rootProject) {
                val extras = dependencyProject.extensions.extraProperties
                @Suppress("UNCHECKED_CAST")
                val settingsGraphs = extras.get("settingsBuildDependencyGraphs") as Map<String, ResolvedComponentResult>
                graphs.putAll(settingsGraphs)
                artifactFiles.from(extras.get("settingsBuildDependencyArtifacts"))
            }
        }
    }
    buildDependencyReport.configure {
        graphFiles.from(graphTasks.map { it.flatMap { task -> task.output } })
    }
}

// The JUnit category in patches/src/test/kotlin/app/morphe/Fixtures.kt that marks every test reading a
// vendor Pinterest APK. :patches:test leaves those out and :patches:fixtureTest runs only those.
val fixtureCategory = "app.morphe.FixtureTests"

tasks {
    // The README tests read the README and the patch list, both outside this module. Declare
    // those inputs so Gradle reruns them when either changes. Both test tasks run from the same
    // classes, so both declare them.
    withType<Test>().configureEach {
        inputs.file(rootProject.file("README.md"))
            .withPropertyName("readme")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.file(rootProject.file("patches-list.json"))
            .withPropertyName("patchList")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.file(rootProject.file("provenance.json"))
            .withPropertyName("provenance")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        // ProvenanceTest also reads NOTICE and every shipped source's header. A header-only edit
        // compiles to the same classes, so without these the task came back up to date and the
        // check never saw the change.
        inputs.file(rootProject.file("NOTICE"))
            .withPropertyName("notice")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        // ShortcutCallsTest holds the settings patch's shortcut rewrite to the no-call rules there.
        inputs.file(rootProject.file("scripts/injected-mutation-contracts.txt"))
            .withPropertyName("mutationContracts")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.files(
            rootProject.fileTree("patches/src/main"),
            rootProject.fileTree("patches/stub/src/main"),
            rootProject.fileTree("extensions") {
                include("**/src/main/**")
                exclude("**/build/**")
            },
        )
            .withPropertyName("shippedSources")
            .withPathSensitivity(PathSensitivity.RELATIVE)
    }
    // The quick run: everything but the vendor APKs. A test that reads them without the category
    // fails here (Fixtures.TASK_PROPERTY) rather than slowing this task down.
    test {
        useJUnit { excludeCategories(fixtureCategory) }
        systemProperty("hushpinterest.fixtures", "refuse")
    }
    // The tests that open the vendor APKs, after the quick ones. One fork: FixtureDex keeps each
    // build's dex files for the whole run, about 60 MB for Pinterest 14.38.0, and the decoded
    // manifests beside them, so every build is unzipped once per run instead of once per test.
    // A second fork would read every build again and need this heap as well.
    val fixtureTest = register<Test>("fixtureTest") {
        group = "verification"
        description = "Runs the patch tests that read the vendor Pinterest APKs in HUSHPINTEREST_FIXTURE_DIR."
        testClassesDirs = sourceSets["test"].output.classesDirs
        classpath = sourceSets["test"].runtimeClasspath
        useJUnit { includeCategories(fixtureCategory) }
        shouldRunAfter(test)
        maxParallelForks = 1
        maxHeapSize = "1g"
        // The fixture tests skip when this is unset and read the folder when it is set. What the
        // folder holds is the input, not its name: a run whose APK was swapped, re-signed or
        // deleted under the same path has to run again, not come back up to date or out of the
        // build cache with the last folder's verdict. Relative, so where the folder sits on this
        // machine does not count, and an APK moved into or out of a subfolder does: the tests
        // read only the folder's top level, and name only would call that move no change.
        // Blank counts as unset, as Fixtures.kt reads it; File("") would be the whole project.
        val fixtureDirectory = providers.environmentVariable("HUSHPINTEREST_FIXTURE_DIR")
        inputs.files(fixtureDirectory.map { if (it.isBlank()) emptyList() else listOf(File(it)) }.orElse(emptyList()))
            .withPropertyName("fixtures")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        // Gradle counts a skipped test as a pass, and a category nothing carries runs no test at
        // all. Either would let the push gate through without a fixture read, so the results are
        // counted here: no test is always a failure, and a skip is one whenever the gate asks for
        // the fixtures (HUSHPINTEREST_REQUIRE_FIXTURES=1).
        val results = reports.junitXml.outputLocation
        val required = providers.environmentVariable("HUSHPINTEREST_REQUIRE_FIXTURES").map { it == "1" }.orElse(false)
        inputs.property("requireFixtures", required)
        val category = fixtureCategory
        doLast {
            val suites = results.get().asFile.listFiles { file -> file.name.startsWith("TEST-") && file.name.endsWith(".xml") }.orEmpty()
            var ran = 0
            var skipped = 0
            for (suite in suites) {
                val header = Regex("""<testsuite\b[^>]*>""").find(suite.readText())?.value
                    ?: throw GradleException("${suite.name} holds no testsuite element.")
                ran += Regex("""\btests="(\d+)"""").find(header)?.groupValues?.get(1)?.toInt() ?: 0
                skipped += Regex("""\bskipped="(\d+)"""").find(header)?.groupValues?.get(1)?.toInt() ?: 0
            }
            if (ran == 0) {
                throw GradleException(
                    "fixtureTest ran no tests. Nothing carries the $category category, or a filter left none."
                )
            }
            if (required.get() && skipped > 0) {
                throw GradleException(
                    "fixtureTest skipped $skipped of $ran tests while the push gate requires the fixtures. " +
                        "Read the skipped tests' reasons in ${results.get().asFile}."
                )
            }
        }
    }
    // Without the fixtures every one of them skips, as they did inside :patches:test, so check
    // still runs them and a contributor without the APKs sees why.
    check {
        dependsOn(fixtureTest)
    }
    // The bundle a release publishes lives in build/release, not build/libs. The plugin's
    // buildAndroid merges the DEX payload into the jar task's own output in place, so any later
    // task that reruns jar (test does) put the plain jar back over the finished bundle under the
    // same name: v0.43.0 shipped with no classes.dex that way, and on 2026-09-21 the pre-push
    // test run did it again between the build and the index push. Nothing but buildAndroid
    // writes build/release. scripts/common.ps1 names the same path for every release script.
    val releaseBundleName = "patches-${project.version}.mpp"
    // The repo's own variable first. MORPHE_SIGNING_KEY is shared: another Hush repo's release sets
    // it to that repo's key, and a shell that kept it would fail the key check here. The patches
    // plugin (2.1.0 and later) also signs the build/libs jar inside buildAndroid from
    // MORPHE_SIGNING_KEY or morphe-signing.key; BundleFile.pinTimestamp writes the release copy again
    // without that comment, and BundleFile.sign signs it here, so only this key reaches build/release.
    val bundleSigningKey = providers.environmentVariable("HUSHPINTEREST_BUNDLE_SIGNING_KEY")
        .orElse(providers.environmentVariable("MORPHE_SIGNING_KEY"))
    val verifyBundle = register<JavaExec>("verifyBundle") {
        group = "verification"
        description = "Check the Android bundle and its published patch list without rebuilding it"
        dependsOn(classes)
        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.BundleVerifier")
        args(
            providers.gradleProperty("patchBundle").getOrElse(
                layout.buildDirectory.file("release/$releaseBundleName").get().asFile.absolutePath
            ),
            rootProject.file("patches-list.json").absolutePath,
            project.version.toString(),
            layout.buildDirectory.file("release/bundle.sha256").get().asFile.absolutePath,
            rootProject.file("morphe-signing.pub").absolutePath,
            // Whether buildAndroid had a key, never the key: with one, an unsigned bundle fails.
            bundleSigningKey.map { it.isNotBlank() }.getOrElse(false).toString()
        )
    }
    // The extensions the bundle carries, found the way the Morphe plugin's patches plugin finds
    // them: the subprojects of its extensions project that apply its extension plugin. Each one's
    // graph is read by a task of its own, for the lock reason PayloadGraph gives.
    val extensionsPath = project.extensions.getByType(PatchesExtension::class.java).extensionsProjectPath ?: ":extensions"
    val payloadGraphTasks = rootProject.project(extensionsPath).subprojects
        .filter { it.plugins.hasPlugin(ExtensionPlugin::class.java) }
        .map { extensionProject ->
            extensionProject.tasks.register<PayloadGraph>("sbomPayloadGraph") {
                description = "Records what this extension's payload is dexed from, for :patches:releaseSbom"
                // The payload's path in the bundle, as the plugin names it when the build doesn't.
                payload.set(extensionProject.extensions.getByType(ExtensionExtension::class.java).name
                    ?: extensionProject.projectDir.resolveSibling(extensionProject.name + ".mpe")
                        .relativeTo(extensionProject.rootDir).invariantSeparatorsPath)
                val runtime = extensionProject.configurations.named("releaseRuntimeClasspath")
                graph.set(runtime.flatMap { it.incoming.resolutionResult.rootComponent })
                val libraries = runtime.map { configuration ->
                    configuration.incoming.artifactView { componentFilter { it is ModuleComponentIdentifier } }.artifacts
                }
                artifacts.set(libraries.flatMap { it.resolvedArtifacts }.map { resolved ->
                    resolved.map { Sbom.key(it.id.componentIdentifier) + "\t" + it.file.absolutePath }.sorted()
                })
                artifactFiles.from(libraries.map { it.artifactFiles })
                output.set(extensionProject.layout.buildDirectory.file("sbom/payload-graph.tsv"))
            }
        }
    // Beside the bundle, named for it, and written only after buildAndroid has finished it: a
    // finalizer that also depends on it runs when it succeeds and not otherwise, so a failed build
    // can't leave an SBOM describing the bundle before it. scripts/build-release-receipt.ps1 reads
    // it from there and records its hash in the receipt.
    val releaseSbomName = "patches-${project.version}.cdx.json"
    val releaseSbom = register<WriteReleaseSbom>("releaseSbom") {
        group = "build"
        description = "Writes the CycloneDX SBOM of the release bundle into build/release beside it"
        dependsOn("buildAndroid")
        bundle.set(layout.buildDirectory.file("release/$releaseBundleName"))
        bundleVersion.set(project.version.toString())
        epochSeconds.set(sourceDateEpoch)
        gradleVersion.set(gradle.gradleVersion)
        sourceUrl.set(project.extensions.getByType(PatchesExtension::class.java).about.source ?: "")
        val runtime = configurations.named("runtimeClasspath")
        runtimeGraph.set(runtime.flatMap { it.incoming.resolutionResult.rootComponent })
        val libraries = runtime.map { configuration ->
            configuration.incoming.artifactView { componentFilter { it is ModuleComponentIdentifier } }.artifacts
        }
        runtimeArtifacts.set(libraries.flatMap { it.resolvedArtifacts }.map { resolved ->
            resolved.map { Sbom.key(it.id.componentIdentifier) + "\t" + it.file.absolutePath }.sorted()
        })
        runtimeArtifactFiles.from(libraries.map { it.artifactFiles })
        providedModules.set(configurations.named("patcherProvidedClasspath").flatMap { it.incoming.artifacts.resolvedArtifacts }
            .map { resolved ->
                resolved.mapNotNull { (it.id.componentIdentifier as? ModuleComponentIdentifier)?.let { id -> "${id.group}:${id.module}" } }.toSet()
            })
        ownOutput.from(sourceSets["main"].output)
        payloadGraphs.from(payloadGraphTasks.map { graphTask -> graphTask.flatMap { it.output } })
        output.set(layout.buildDirectory.file("release/$releaseSbomName"))
    }
    named("buildAndroid") {
        // Resolved at configuration time. Reaching for project inside doLast is what the
        // configuration cache refuses, and Gradle 10 turns that refusal into an error.
        val bundleFile = layout.buildDirectory.file("libs/$releaseBundleName")
        val releaseDirectory = layout.buildDirectory.dir("release")
        val pinnedEpoch = sourceDateEpoch
        val signingKey = bundleSigningKey
        val publicKeyFile = rootProject.layout.projectDirectory.file("morphe-signing.pub")
        // Whether the bundle is signed changes the output, but the key itself is never an input.
        inputs.property("bundleSigned", signingKey.map { it.isNotBlank() }.orElse(false))
        inputs.file(publicKeyFile).withPropertyName("bundlePublicKey").withPathSensitivity(PathSensitivity.NONE)
        // Why the stamp is zero, when the tree is the reason, said where the stamp is written: the
        // release receipt refuses such a bundle, and only this build saw the tree it came from.
        val unheldChanges = if (sourceDateEpochFromEnvironment == null) uncommittedChanges else emptyList()
        // The stamp and the tree state below aren't the plugin's inputs, so if a later plugin made this
        // task skippable, a new commit with the same classes would keep the old stamp and checksum.
        outputs.upToDateWhen { false }
        outputs.doNotCacheIf("the release copy is stamped and checksummed in doLast") { true }
        doLast {
            // Emptied first, so the directory never holds a bundle of another version or a
            // checksum of another build: the release scripts take the one file they find.
            val directory = releaseDirectory.get().asFile
            directory.mkdirs()
            directory.listFiles()?.filter { it.isFile }?.forEach { stale ->
                if (!stale.delete()) throw GradleException("Could not clear the old release file $stale")
            }
            val releaseBundle = directory.resolve(releaseBundleName)
            bundleFile.get().asFile.copyTo(releaseBundle)
            // Before the checksum, so what is recorded is what a rebuild will produce.
            BundleFile.pinTimestamp(releaseBundle, pinnedEpoch)
            // Signed before the checksum too: the bundle a release publishes is the signed file.
            BundleFile.sign(releaseBundle, signingKey.orNull, publicKeyFile.asFile.readText().trim())
            if (unheldChanges == null) {
                logger.warn("git couldn't say whether the working tree matches HEAD, so $releaseBundleName is " +
                    "stamped 0 rather than a commit's time, and no release receipt will take it.")
            } else if (unheldChanges.isNotEmpty()) {
                val shown = unheldChanges.take(5).joinToString("; ") { it.trim() } +
                    (if (unheldChanges.size > 5) "; and ${unheldChanges.size - 5} more" else "")
                logger.warn("The working tree had uncommitted changes as the build started ($shown), so " +
                    "$releaseBundleName is stamped 0 rather than HEAD's commit time, and no release receipt " +
                    "will take it. Commit or stash them and build again to release it.")
            }
            // Record only at the producer boundary. Standalone verification must not
            // bless a modified bundle by generating its own expected checksum.
            directory.resolve("bundle.sha256").writeText(Sbom.sha256(releaseBundle))
        }
        finalizedBy(verifyBundle)
        finalizedBy(releaseSbom)
    }
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        // jar, not build. build runs check, which runs test, and ReadmePatchNamesTest asserts
        // that the checked-in patches-list.json names exactly the patches the Kotlin sources
        // declare. Adding or renaming a patch therefore failed the test before the task that
        // regenerates the list could run, and the only ways through were -x test or editing the
        // generated JSON by hand. The generator reads build/libs/patches-<version>.mpp, which
        // jar produces; the test and verifyBundle are still the gate afterwards, which is the
        // order that can actually pass.
        dependsOn(jar)

        classpath = sourceSets["main"].runtimeClasspath + patchListReflect.get()
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
        args(project.version.toString())
    }
    // The patch list has to be regenerated before anything publishes the bundle.
    publish {
        dependsOn("generatePatchesList")
    }
}
