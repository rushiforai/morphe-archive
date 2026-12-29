package app.crack.gradle

import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.gradle.api.DomainObjectSet
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedArtifactResult
import org.gradle.api.attributes.Attribute
import org.gradle.api.attributes.Usage
import org.gradle.api.file.Directory
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Exec
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.Sync
import org.gradle.jvm.tasks.Jar
import org.gradle.maven.MavenModule
import org.gradle.maven.MavenPomArtifact
import org.gradle.process.ExecOperations
import java.io.ByteArrayOutputStream
import java.io.File
import javax.inject.Inject
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.xpath.XPathFactory

/**
 * A Cargo crate an extension builds into a native library, whose linked runtime dependencies the
 * about plugin lists.
 */
internal data class CargoCrate(
    val directory: Directory,
    val targets: List<String>,
    val builtBy: List<Any>,
)

/**
 * Where Palace plugins come from: a Node.js project laid out as crack/plugins, whose
 * `node build.mjs --out-dir <dir>` builds every plugin into <dir>, with the npm packages they
 * import, and package-lock.json pins those packages and the hermes-compiler package, whose hermesc
 * compiles them.
 *
 * Three optional properties add what a patches project that carries Palace itself ships: `palace`,
 * the directory of the Palace runtime's scripts, `lastKnownGood`, the record of the last-known-good
 * bundle, and `license`, Palace's own license file, which is ../morphe-patches/LICENSE next to
 * `source` when not set.
 *
 * In an extension, `cargo(...)` registers a Rust crate whose linked runtime dependencies
 * `writeLibraryNotices` adds to the about plugin's notices.
 */
abstract class PalacePluginsExtension @Inject constructor(objects: ObjectFactory) {
    abstract val source: DirectoryProperty
    abstract val palace: DirectoryProperty
    abstract val lastKnownGood: RegularFileProperty
    abstract val license: RegularFileProperty
    internal val cargoCrates: DomainObjectSet<CargoCrate> = objects.domainObjectSet(CargoCrate::class.java)

    /** Lists the runtime Cargo dependencies of the crate in `directory` for `targets` in the about plugin. */
    fun cargo(directory: Directory, targets: Iterable<String>, vararg builtBy: Any) {
        cargoCrates.add(CargoCrate(directory, targets.toList(), builtBy.toList()))
    }
}

/**
 * Builds Palace plugins into a patches file, with the native libraries of its extensions and the
 * open-source notices of what the app gets for the about plugin.
 *
 * In a patches project, it builds the plugins of `palacePlugins.source` into resources of the
 * patches file, where the Palace patch's embedPalacePlugin finds them: the bytecode of them all
 * and of their chunks as one tar archive in XZ, crack-inject/plugins.tar.xz, and their other files in
 * crack-inject/plugins/. It
 * compiles the Palace runtime of `palacePlugins.palace` the same way into crack-inject/palace.hbc,
 * where embedPalace finds it, and copies the record `palacePlugins.lastKnownGood` names to
 * crack-hot-updates/lkg.json, which the Pin last-known-good bundle patch reads. The
 * extensions declared in the `palaceExtensions` configuration add the libraries they pack to the
 * notices build.mjs gives the about plugin, and their native libraries, those they build and those
 * of the libraries they pack, such as AndroidX Bundled SQLite's, to crack-inject/lib/<abi>/ as
 * <name>.so.xz, which the Palace patch unpacks into the APK's lib/ with the XZ for Java it adds to
 * the patches project's `implementation`. The patches file leaves out XZ's classes for newer JDKs.
 *
 * In an extension, an Android project, it lists the libraries the extension packs into the app:
 * each Maven module with the license and repository its POM names, SQLite when the extension packs
 * AndroidX Bundled SQLite, and the runtime Cargo crates of any Rust crate registered with
 * `palacePlugins.cargo(...)`. build.mjs reads each crate's license text when present or falls back
 * to licenses/<name> or licenses/<SPDX ID> in the plugins project. It also offers its native
 * libraries, so the patches file carries the ones built for the classes the extension packs.
 */
class PalacePluginsPlugin @Inject constructor(private val exec: ExecOperations) : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.create("palacePlugins", PalacePluginsExtension::class.java)
        val notices = project.objects.named(Usage::class.java, NOTICES_USAGE)
        val libraries = project.objects.named(Usage::class.java, NATIVE_LIBRARIES_USAGE)
        project.pluginManager.withPlugin("com.android.base") { publishExtension(project, extension, notices, libraries) }
        project.pluginManager.withPlugin("java") { buildPlugins(project, extension, notices, libraries) }
    }

    private fun buildPlugins(project: Project, extension: PalacePluginsExtension, noticesUsage: Usage, librariesUsage: Usage) {
        val source = extension.source
        extension.license.convention(source.file("../morphe-patches/LICENSE"))
        val generated = project.layout.buildDirectory.dir("generated/palace-plugins")
        val built = project.layout.buildDirectory.dir("palace/plugins")
        val extensions = project.configurations.create("palaceExtensions") {
            description = "The extensions whose libraries the about plugin lists and whose native libraries the patches file carries."
            isCanBeConsumed = false
            isCanBeResolved = false
        }
        fun from(name: String, usage: Usage) = project.configurations.create(name) {
            extendsFrom(extensions)
            isCanBeConsumed = false
            attributes.attribute(Usage.USAGE_ATTRIBUTE, usage)
        }
        val notices = from("palaceLibraryNotices", noticesUsage)
        val libraries = from("palaceNativeLibraries", librariesUsage)

        val install = project.tasks.register("installPluginDependencies", Exec::class.java) {
            description = "Installs the Node.js packages that build the Palace plugins."
            workingDir(source)
            inputs.file(source.file("package-lock.json"))
            outputs.file(source.file("node_modules/.package-lock.json"))
            commandLine("npm", "ci", "--no-audit", "--no-fund")
        }

        val build = project.tasks.register("buildPlugins", Exec::class.java) {
            description = "Builds every Palace plugin. Needs node on PATH."
            dependsOn(install)
            workingDir(source)
            inputs.files(
                source.map {
                    it.asFileTree.matching {
                        include("lib/**", "licenses/**", "*/src/**")
                        exclude("node_modules/**")
                    }
                },
            )
            // package.json names the libraries whose licenses the about plugin shows.
            inputs.files(source.file("build.mjs"), source.file("tsconfig.json"), source.file("package.json"), source.file("package-lock.json"))
            inputs.files(notices)
            // build.mjs reads this LICENSE, Palace's own, for the about plugin.
            inputs.file(extension.license).withPropertyName("palacePlugins.license")
            outputs.dir(built)
            doFirst {
                project.delete(built)
                environment("PALACE_LICENSE", extension.license.get().asFile.absolutePath)
                environment("PALACE_LIBRARY_NOTICES", notices.files.joinToString(File.pathSeparator) { it.absolutePath })
                commandLine("node", "build.mjs", "--out-dir", built.get().asFile.absolutePath)
            }
        }

        val unpackLibraries = project.tasks.register("unpackNativeLibraries", Sync::class.java) {
            description = "Copies the extensions' native libraries into the patches file's resources."
            from(libraries)
            into(generated.map { it.dir("crack-inject/lib") })
        }

        val pack = project.tasks.register("packPlugins") {
            description = "Packs the plugins' bytecode into one tar archive in XZ in the patches file's resources."
            val others = generated.map { it.dir("crack-inject/plugins") }
            val bytecode = generated.map { it.file("crack-inject/plugins.tar.xz") }
            dependsOn(build)
            inputs.dir(built)
            outputs.dir(others)
            outputs.file(bytecode)
            doLast {
                project.delete(others)
                project.copy {
                    from(built) { exclude("**/*.hbc") }
                    into(others)
                    includeEmptyDirs = false
                }
                packBytecode(built.get().asFile, bytecode.get().asFile)
            }
        }

        addResources(project, generated, pack, unpackLibraries)

        // The Palace patch unpacks the native libraries with it.
        project.dependencies.add("implementation", XZ_MODULE)
        // XZ's classes for newer JDKs, which nothing loads: the patches file is not a multi-release JAR.
        project.tasks.named("jar", Jar::class.java) {
            exclude("META-INF/versions/**")
        }

        // What the patches project sets of the optional properties is known once its build file has run.
        project.afterEvaluate {
            if (extension.palace.isPresent) buildPalace(project, extension, install)
            if (extension.lastKnownGood.isPresent) packLastKnownGood(project, extension)
        }
    }

    /** Adds `directory`, which `tasks` write, to the resources of the patches file. */
    private fun addResources(project: Project, directory: Provider<Directory>, vararg tasks: Any) {
        project.extensions.getByType(SourceSetContainer::class.java).named("main") {
            resources.srcDir(project.files(directory).builtBy(*tasks))
        }
    }

    private fun buildPalace(project: Project, extension: PalacePluginsExtension, install: Any) {
        val source = extension.source
        val resources = project.layout.buildDirectory.dir("generated/palace")
        val build = project.tasks.register("buildPalace", Exec::class.java) {
            description = "Compiles the Palace runtime to Hermes bytecode. Needs node on PATH."
            dependsOn(install)
            val output = resources.map { it.dir("crack-inject") }
            workingDir(source)
            inputs.dir(extension.palace)
            inputs.files(source.file("build.mjs"), source.file("package-lock.json"))
            outputs.dir(resources)
            doFirst {
                project.delete(resources)
                commandLine("node", "build.mjs", "--palace", extension.palace.get().asFile.absolutePath, "--out-dir", output.get().asFile.absolutePath)
            }
        }
        addResources(project, resources, build)
    }

    private fun packLastKnownGood(project: Project, extension: PalacePluginsExtension) {
        val resources = project.layout.buildDirectory.dir("generated/hot-updates")
        val pack = project.tasks.register("packLastKnownGood", Sync::class.java) {
            description = "Copies the record of the last-known-good bundle into the patches file's resources."
            from(extension.lastKnownGood) { rename { "lkg.json" } }
            into(resources.map { it.dir("crack-hot-updates") })
        }
        addResources(project, resources, pack)
    }

    private fun publishExtension(project: Project, extension: PalacePluginsExtension, noticesUsage: Usage, librariesUsage: Usage) {
        val output = project.layout.buildDirectory.file("palace/library-notices.json")
        val classpath = project.provider { project.configurations.getByName("releaseRuntimeClasspath") }
        val classes = classpath.map { it.artifacts("android-classes-jar") }
        val jni = classpath.map { it.artifacts("android-jni") }

        val write = project.tasks.register("writeLibraryNotices") {
            description = "Writes the licenses of the libraries the extension packs, for the about plugin."
            inputs.files(classes.map { it.artifactFiles }, jni.map { it.artifactFiles })
            outputs.file(output)
            doLast {
                val modules = classes.get().map { it.id.componentIdentifier }.filterIsInstance<ModuleComponentIdentifier>()
                val notices = modules.map { module -> moduleNotice(project, module) } +
                    sqliteNotices(jni.get().artifactFiles.files) +
                    extension.cargoCrates.flatMap { cargoNotices(it) }
                output.get().asFile.apply { parentFile.mkdirs() }.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(notices)))
            }
        }
        extension.cargoCrates.configureEach {
            val crate = this
            write.configure {
                inputs.files(crate.directory.file("Cargo.toml"), crate.directory.file("Cargo.lock"), crate.builtBy)
                inputs.property("cargoTargets:${crate.directory.asFile.relativeTo(project.projectDir).path}", crate.targets)
            }
        }

        project.configurations.create("palaceLibraryNoticesElements") {
            description = "The licenses of the libraries this extension packs, for the about plugin."
            isCanBeResolved = false
            attributes.attribute(Usage.USAGE_ATTRIBUTE, noticesUsage)
            outgoing.artifact(output) { builtBy(write) }
        }

        // The native libraries the extension builds and those of the libraries it packs, as
        // <abi>/<name>.so.xz: what the extension's own packaging keeps, stripped, then compressed.
        val libraries = project.layout.buildDirectory.dir("palace/lib")
        val collect = project.tasks.register("collectNativeLibraries") {
            description = "Compresses the native libraries the extension's classes load."
            val stripped = project.tasks.getByName("stripReleaseDebugSymbols").outputs.files.asFileTree.matching { include("**/*.so") }
            inputs.files(stripped)
            outputs.dir(libraries)
            doLast {
                val output = libraries.get().asFile
                project.delete(output)
                stripped.visit {
                    if (isDirectory) return@visit
                    val (abi, name) = relativePath.segments.takeLast(2)
                    compressLibrary(file, output.resolve("$abi/$name.xz"), abi)
                }
            }
        }
        project.configurations.create("palaceNativeLibrariesElements") {
            description = "The extension's native libraries, for the patches file."
            isCanBeResolved = false
            attributes.attribute(Usage.USAGE_ATTRIBUTE, librariesUsage)
            outgoing.artifact(libraries) { builtBy(collect) }
        }
    }

    private fun Configuration.artifacts(type: String) = incoming.artifactView {
        attributes { attribute(Attribute.of("artifactType", String::class.java), type) }
    }.artifacts

    /** The notice of a Maven module, from its POM. */
    private fun moduleNotice(project: Project, module: ModuleComponentIdentifier): Map<String, String> {
        val pom = project.dependencies.createArtifactResolutionQuery()
            .forComponents(module)
            .withArtifacts(MavenModule::class.java, MavenPomArtifact::class.java)
            .execute().resolvedComponents.single()
            .getArtifacts(MavenPomArtifact::class.java).filterIsInstance<ResolvedArtifactResult>().single().file
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(pom)
        fun first(path: String) = XPathFactory.newInstance().newXPath()
            .evaluate("/*[local-name()='project']/" + path.split("/").joinToString("/") { "*[local-name()='$it']" }, document).trim()
        val licenseName = first("licenses/license/name")
        val license = spdx(licenseName, first("licenses/license/url"))
            ?: throw GradleException("${module.displayName} is under \"$licenseName\", which the Palace plugins plugin does not know. Add its identifier to spdx() and its text to licenses/ in the plugins project.")
        return mapOf(
            "name" to "${module.group}:${module.module}",
            "version" to module.version,
            "license" to license,
            "url" to first("scm/url").ifEmpty { first("url") },
        )
    }

    /** The SPDX identifier of a license a POM names, by its URL or name. */
    private fun spdx(name: String, url: String): String? = when {
        "apache.org/licenses/LICENSE-2.0" in url || Regex("""Apache.*2\.0""").containsMatchIn(name) -> "Apache-2.0"
        // The MIT license with Bouncy Castle's copyright line, so its text is licenses/<artifact>.
        "bouncycastle.org/licence" in url -> "MIT"
        else -> null
    }

    /**
     * SQLite, when the native libraries include AndroidX Bundled SQLite's, at the version they
     * carry: sqlite3_version, the only string in the library that is a bare SQLite version.
     */
    private fun sqliteNotices(jni: Set<File>): List<Map<String, String>> {
        val libraries = jni.flatMap { dir -> dir.walk().filter { it.name == SQLITE_LIBRARY }.toList() }
        val versions = libraries.flatMap { file ->
            Regex("""\u0000(3\.\d+\.\d+)\u0000""").findAll(file.readBytes().toString(Charsets.ISO_8859_1)).map { it.groupValues[1] }.toList()
        }.toSet()
        if (libraries.isNotEmpty() && versions.size != 1) throw GradleException("The SQLite libraries name not one version but $versions")
        return versions.map { mapOf("name" to "SQLite", "version" to it, "license" to "blessing", "url" to "https://sqlite.org") }
    }

    /**
     * The runtime Cargo crates linked into `crate` for `crate.targets`, excluding the crate's own
     * workspace members, build scripts, dev-dependencies, and proc-macros.
     */
    private fun cargoNotices(crate: CargoCrate): List<Map<String, String>> {
        val dir = crate.directory.asFile
        val packages = linkedMapOf<Pair<String, String>, Map<*, *>>()
        for (target in crate.targets) {
            val tree = runCargo(dir, "tree", "--locked", "--target", target, "--edges", "normal,no-proc-macro", "--prefix", "none", "--format", "{p}")
            val linked = tree.lineSequence()
                .mapNotNull { CARGO_TREE_PACKAGE.find(it.trim()) }
                .map { it.groupValues[1] to it.groupValues[2] }
                .toSet()
            val metadata = JsonSlurper().parseText(
                runCargo(dir, "metadata", "--locked", "--format-version", "1", "--filter-platform", target),
            ) as Map<*, *>
            val workspace = (metadata["workspace_members"] as List<*>).toSet()
            for (entry in metadata["packages"] as List<*>) {
                val pkg = entry as Map<*, *>
                if (pkg["id"] in workspace) continue
                val key = (pkg["name"] as String) to (pkg["version"] as String)
                if (key in linked) packages.putIfAbsent(key, pkg)
            }
        }
        return packages.entries
            .sortedWith(compareBy({ it.key.first }, { it.key.second }))
            .map { (_, pkg) -> cargoNotice(pkg) }
    }

    private fun cargoNotice(pkg: Map<*, *>): Map<String, String> {
        val name = pkg["name"] as String
        val version = pkg["version"] as String
        val manifestDir = File(pkg["manifest_path"] as String).parentFile
        val expression = (pkg["license"] as String?)?.trim().orEmpty()
        if (expression.isEmpty()) {
            throw GradleException("$name $version has no SPDX license expression in Cargo.toml.")
        }
        if (Regex("""\bAND\b""").containsMatchIn(expression) || '(' in expression || ')' in expression) {
            throw GradleException("$name $version has compound license \"$expression\", which the Palace plugins plugin does not handle.")
        }
        val alternatives = expression.split(Regex("""\s+OR\s+|/""")).map { it.trim() }
        val files = manifestDir.listFiles()?.filter { it.isFile }?.sortedBy { it.name }.orEmpty()
        val (license, text) = if (alternatives.size == 1) {
            val only = alternatives.single()
            val file = files.firstOrNull { LICENSE_FILE.matches(it.name) }
                ?: if (only == "MIT") files.firstOrNull { LICENSE_MIT_FILE.matches(it.name) } else null
            only to file?.readText()?.replace("\r\n", "\n")?.trim()
        } else {
            val mitFile = if ("MIT" in alternatives) files.firstOrNull { LICENSE_MIT_FILE.matches(it.name) } else null
            when {
                mitFile != null -> "MIT" to mitFile.readText().replace("\r\n", "\n").trim()
                "Apache-2.0" in alternatives -> "Apache-2.0" to null
                else -> throw GradleException("$name $version is under \"$expression\", which the Palace plugins plugin does not know how to choose a license for.")
            }
        }
        val url = ((pkg["repository"] as String?)?.takeIf { it.isNotBlank() }
            ?: (pkg["homepage"] as String?)?.takeIf { it.isNotBlank() }
            ?: "").removePrefix("git+").removeSuffix(".git")
        return buildMap {
            put("name", name)
            put("version", version)
            put("license", license)
            put("url", url)
            if (text != null) put("text", text)
        }
    }

    private fun runCargo(dir: File, vararg args: String): String {
        val stdout = ByteArrayOutputStream()
        val stderr = ByteArrayOutputStream()
        val result = exec.exec {
            workingDir(dir)
            commandLine("cargo", *args)
            standardOutput = stdout
            errorOutput = stderr
            isIgnoreExitValue = true
        }
        if (result.exitValue != 0) {
            throw GradleException("cargo ${args.joinToString(" ")} failed (exit ${result.exitValue}):\n${stderr.toString(Charsets.UTF_8).trim()}")
        }
        return stdout.toString(Charsets.UTF_8)
    }

    private companion object {
        /** The usage of the variant that carries an extension's library notices. */
        const val NOTICES_USAGE = "palace-library-notices"

        /** The usage of the variant that carries an extension's native libraries. */
        const val NATIVE_LIBRARIES_USAGE = "palace-native-libraries"

        /** The native library of AndroidX Bundled SQLite, which the extension loads by this name. */
        const val SQLITE_LIBRARY = "libsqliteJni.so"

        val CARGO_TREE_PACKAGE = Regex("""^(\S+) v(\S+)""")
        val LICENSE_FILE = Regex("""^licen[cs]e(\.(md|txt))?$""", RegexOption.IGNORE_CASE)
        val LICENSE_MIT_FILE = Regex("""^licen[cs]e[.-]mit(\.(md|txt))?$""", RegexOption.IGNORE_CASE)
    }
}
