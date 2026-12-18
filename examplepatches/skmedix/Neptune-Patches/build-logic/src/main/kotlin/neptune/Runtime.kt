package neptune

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import javax.inject.Inject

/** Compacts bootstrap.js with scripts/compact_runtime.cjs, the runtime HbcPrelude injects into Discord's bundle. */
@CacheableTask
abstract class CompactRuntime : DefaultTask() {
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val script: RegularFileProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val terser: RegularFileProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val acorn: RegularFileProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val source: RegularFileProperty
    /** The About page shows the runtime's revision, so it has to be the version being released. */
    @get:Input abstract val version: Property<String>
    @get:OutputFile abstract val output: RegularFileProperty
    @get:Inject abstract val exec: ExecOperations

    @TaskAction
    fun compact() {
        val text = source.get().asFile.readText()
        val revision = Regex("""const revision\s*=\s*"([^"]+)"""").find(text)?.groupValues?.get(1)
        if (revision != version.get()) throw GradleException("bootstrap.js revision $revision != gradle.properties version ${version.get()}")
        val out = output.get().asFile
        out.outputStream().use { stream ->
            exec.exec {
                commandLine("node", script.get().asFile, terser.get().asFile, acorn.get().asFile, source.get().asFile)
                standardOutput = stream
            }
        }
        val compact = out.readText()
        // HbcPrelude replaces this marker with the user's feature selection at patch time.
        if (Regex.escape("/*__FEATURES__*/").toRegex().findAll(compact).count() != 1) throw GradleException("Invalid compact runtime")
        logger.lifecycle("Runtime characters: ${text.length} -> ${compact.length}")
    }
}

/** Compiles the compacted runtime with the pinned hermesc, which proves it's valid HBC98 before it ships. */
@CacheableTask
abstract class HermesCompile : DefaultTask() {
    /** The unpacked hermesc folder for this host (Windows' needs the DLLs next to it). */
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val hermesc: DirectoryProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val runtime: RegularFileProperty
    @get:OutputFile abstract val precompiled: RegularFileProperty
    @get:OutputFile abstract val bytecode: RegularFileProperty
    @get:Inject abstract val exec: ExecOperations

    @TaskAction
    fun compile() {
        val input = precompiled.get().asFile
        input.writeText(runtime.get().asFile.readText().replace("/*__FEATURES__*/", "globalThis.__venusFeatures"))
        val compiler = hermesc.get().file(hermescName).asFile.apply { setExecutable(true) }
        val out = bytecode.get().asFile
        exec.exec { commandLine(compiler, "-emit-binary", "-O", "-g0", "-w", "-out=$out", input) }
        logger.lifecycle("HBC98: ${out.length()} bytes")
    }
}
