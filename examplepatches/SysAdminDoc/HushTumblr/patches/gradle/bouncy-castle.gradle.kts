import org.gradle.api.artifacts.component.ComponentIdentifier
import org.gradle.api.artifacts.component.ModuleComponentSelector
import org.gradle.api.artifacts.result.ResolvedComponentResult
import org.gradle.api.artifacts.result.ResolvedDependencyResult

// Morphe patcher 1.12.0 asked for Bouncy Castle 1.77 and the Android build tools it brought
// asked for 1.79, so this module's graph resolved at 1.79: 1.77 is inside all six advisories
// (CVE-2025-8916 1.44 to 1.78, CVE-2026-5588 1.67 to 1.83, CVE-2025-14813, CVE-2026-0636
// fixed in 1.84, CVE-2026-8763, CVE-2026-13506 fixed in 1.85) and 1.79 is inside all but
// CVE-2025-8916. AGP 9.5.3's build tools (Morphe gradle plugin 2.2.0) ask for 1.80.2 instead,
// which GitHub's advisory database lists inside CVE-2026-8763 and CVE-2026-13506 (bcprov) and
// CVE-2026-5588 (bcpkix). None of it reaches the
// payload, and the APK a user gets is
// signed by their own Manager with its own patcher, so this is the build and signing classpath
// here rather than anything shipped. The repository's rule is that a known-affected component
// does not stay in a reproducible graph either way. Every request is rewritten to the reviewed
// release the catalog pins, the same treatment :extensions:tumblr gives its test graph.
// Read by name: a script applied to the project has no generated catalog accessors.
val safeBouncyCastleVersion: String =
    extensions.getByType(VersionCatalogsExtension::class.java).named("libs").findVersion("bouncycastle").get().requiredVersion
// What the patcher and the Android build tools are known to ask for. A request for anything
// else is a version nobody has read the advisories for, and the gate below stops the build on
// it rather than rewriting it away in silence.
val reviewedBouncyCastleRequests = setOf("1.77", "1.79", "1.80.2", safeBouncyCastleVersion)

configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.bouncycastle") {
            useVersion(safeBouncyCastleVersion)
            because("The build classpath must use the reviewed Bouncy Castle release.")
        }
    }
}

/**
 * Fails on a Bouncy Castle request nobody has reviewed. Checking the resolved version would prove
 * nothing: the rewrite above guarantees that answer, so its failure branch could never run. The
 * request underneath it is the live fact, and each edge of a resolved graph keeps the version its
 * declaration asked for under the rewrite. A set the rewrite filled while it ran was a second copy
 * once the configuration cache was on, and stayed empty in a build that reused a stored graph.
 */
abstract class VerifyBouncyCastleGraph : DefaultTask() {
    @get:Input
    abstract val graphs: MapProperty<String, ResolvedComponentResult>

    /** Configurations the gate names that weren't there to inspect, or can't be resolved. */
    @get:Input
    abstract val missing: ListProperty<String>

    @get:Input
    abstract val reviewedVersion: Property<String>

    @get:Input
    abstract val reviewedRequests: SetProperty<String>

    @TaskAction
    fun verify() {
        val absentConfigurations = missing.get()
        if (absentConfigurations.isNotEmpty()) {
            throw GradleException(
                "These configurations were not there to inspect: " + absentConfigurations.joinToString(", ") +
                    ". The plugin renamed them, so this gate is looking at the wrong graph."
            )
        }
        val reviewed = reviewedVersion.get()
        val seen = sortedMapOf<String, String>()
        val requested = sortedSetOf<String>()
        for (root in graphs.get().values) {
            val visited = mutableSetOf<ComponentIdentifier>()
            val queue = ArrayDeque(listOf(root))
            while (queue.isNotEmpty()) {
                val component = queue.removeFirst()
                if (!visited.add(component.id)) continue
                component.moduleVersion?.takeIf { it.group == "org.bouncycastle" }?.let { seen[it.name] = it.version }
                for (dependency in component.dependencies) {
                    // Counted as a name rather than dropped when the request carries no version of
                    // its own, as one arriving through a platform does. Blank as well as null: a
                    // declaration with no version reports "".
                    (dependency.requested as? ModuleComponentSelector)?.takeIf { it.group == "org.bouncycastle" }?.let {
                        requested += it.version.takeIf { version -> version.isNotBlank() } ?: "a request with no version of its own"
                    }
                    if (dependency is ResolvedDependencyResult) queue.addLast(dependency.selected)
                }
            }
        }
        // Named, not merely non-empty. A module that fails to resolve is absent from the graph
        // rather than raising, so a force at a version that does not publish a module leaves this
        // reporting the ones that did resolve and passing. That is exactly what 1.85.2 did: it is
        // a bcprov-only release, and bcpkix and bcutil read FAILED in the dependency report while
        // this gate said the graph was clean.
        val expected = setOf("bcpkix-jdk18on", "bcprov-jdk18on", "bcutil-jdk18on")
        val absent = expected - seen.keys
        if (absent.isNotEmpty()) {
            throw GradleException(
                "Bouncy Castle " + absent.sorted().joinToString(", ") + " is not on the build " +
                    "graph. Either the force names a version that does not publish it, or the " +
                    "patcher stopped bringing it and this gate is now blind."
            )
        }
        val wrong = seen.filterValues { it != reviewed }
        if (wrong.isNotEmpty()) {
            throw GradleException(
                "Bouncy Castle resolved at " + wrong.entries.joinToString(", ") { "${it.key}:${it.value}" } +
                    " rather than the reviewed $reviewed."
            )
        }
        logger.lifecycle(
            "Bouncy Castle on the build graph: " + seen.entries.joinToString(", ") { "${it.key}:${it.value}" } +
                ", asked for as " + requested.joinToString(", ")
        )

        val unreviewed = requested - reviewedRequests.get()
        if (unreviewed.isNotEmpty()) {
            throw GradleException(
                "The build graph now asks for Bouncy Castle " + unreviewed.sorted().joinToString(", ") +
                    ", which nobody has reviewed. It is being rewritten to $reviewed. " +
                    "Check the advisory for the requested release, then add it to " +
                    "reviewedBouncyCastleRequests or move the pin."
            )
        }
    }
}

val verifyBouncyCastleBuildGraph = tasks.register<VerifyBouncyCastleGraph>("verifyBouncyCastleBuildGraph") {
    group = "verification"
    description = "Checks this module's resolvable graphs for unreviewed Bouncy Castle requests."
    // Named rather than "every resolvable configuration": the ones the patcher's graph actually
    // arrives on. Looked up while configuring, since a task action that reaches the project
    // breaks the configuration cache. Resolution failures are not caught. A swallowed one is how
    // this gate first passed while reporting a single module, because dependency verification
    // was refusing the very artifacts the force had just introduced.
    graphs.convention(emptyMap())
    missing.convention(emptyList())
    for (name in listOf("patcherProvidedClasspath", "compileClasspath", "runtimeClasspath",
        "testCompileClasspath", "testRuntimeClasspath")) {
        val configuration = configurations.findByName(name)
        if (configuration == null || !configuration.isCanBeResolved) missing.add(name)
        else graphs.put(name, configuration.incoming.resolutionResult.rootComponent)
    }
    reviewedVersion.set(safeBouncyCastleVersion)
    reviewedRequests.set(reviewedBouncyCastleRequests)
}

// By type rather than by the one name, so a second test task cannot start on a graph nothing
// has looked at. :patches:test and :patches:fixtureTest are what scripts/pre-push.ps1 runs when a
// patch source changes.
tasks.withType<Test>().configureEach {
    dependsOn(verifyBouncyCastleBuildGraph)
}
