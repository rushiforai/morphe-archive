package neptune

import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import java.io.ByteArrayOutputStream
import javax.inject.Inject

/** Morphe Manager draws CHANGELOG.md as sections; a malformed entry shows as one grey block. */
@CacheableTask
abstract class ChangelogCheck : DefaultTask() {
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val script: RegularFileProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val changelog: RegularFileProperty
    @get:OutputFile abstract val stamp: RegularFileProperty
    @get:Inject abstract val exec: ExecOperations

    @TaskAction
    fun check() {
        exec.exec {
            commandLine(python, script.get().asFile, "--check")
            environment("PYTHONUTF8", "1")
        }
        stamp.get().asFile.writeText("ok\n")
    }
}

/**
 * Every language file i18n/index.txt lists is valid, keeps every {placeholder} of the English text, and translates
 * every text bootstrap.js passes through tr()/pl() (scripts/i18n_strings.cjs), so a new row can't ship in English only.
 */
@CacheableTask
abstract class LanguageCheck : DefaultTask() {
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val languages: DirectoryProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val runtime: RegularFileProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val texts: RegularFileProperty
    /** i18n_strings.cjs reads bootstrap.js from here. */
    @get:Internal abstract val workingDir: DirectoryProperty
    @get:OutputFile abstract val stamp: RegularFileProperty
    @get:Inject abstract val exec: ExecOperations

    @TaskAction
    fun check() {
        val folder = languages.get().asFile
        val codes = folder.resolve("index.txt").readLines().map { it.trim() }.filter { it.isNotEmpty() }
        val placeholder = Regex("""(?U)\{\w+\}""")
        val packs = codes.associateWith { code ->
            @Suppress("UNCHECKED_CAST")
            val pack = JsonSlurper().parse(folder.resolve("$code.json"), "UTF-8") as Map<String, Any?>
            val strings = pack["strings"] as? Map<*, *>
            if (pack["code"] != code || strings.isNullOrEmpty()) throw GradleException("i18n/$code.json: bad header")
            for ((english, value) in strings) {
                val needed = placeholder.findAll(english as String).map { it.value }.toSet()
                for (text in if (value is Map<*, *>) value.values else listOf(value)) {
                    if (text !is String || placeholder.findAll(text).map { it.value }.toSet() != needed)
                        throw GradleException("i18n/$code.json: '$english' must keep ${needed.sorted()}")
                }
            }
            strings
        }
        val out = ByteArrayOutputStream()
        exec.exec {
            commandLine("node", texts.get().asFile)
            workingDir(this@LanguageCheck.workingDir.get().asFile)
            standardOutput = out
        }
        val found = JsonSlurper().parseText(out.toString(Charsets.UTF_8)) as List<*>
        for ((code, strings) in packs) {
            val missing = found.filter { it !in strings }
            if (missing.isNotEmpty()) throw GradleException("i18n/$code.json: ${missing.size} untranslated, first: ${missing.take(5)}")
        }
        logger.lifecycle("Languages: ${codes.size}")
        stamp.get().asFile.writeText("ok\n")
    }
}

/**
 * tests/bench/ keeps only the general tools. A bench for one optimization lives in tests/bench/scratch/ on its pull
 * request and is deleted before the merge: on main or a release tag, any scratch file fails the build.
 */
abstract class BenchCheck : DefaultTask() {
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val bench: DirectoryProperty
    @get:Input @get:Optional abstract val ref: Property<String>
    @get:Input @get:Optional abstract val release: Property<String>

    @TaskAction
    fun check() {
        val tools = setOf("hermes_bench.cjs", "cold_boot.sh", "load_profile.cjs", "load_calls.cjs", "runtime_eval.cjs")
        val root = bench.get().asFile
        val stray = root.listFiles()!!.filter { it.isFile && it.name !in tools }.map { it.name }.sorted()
        if (stray.isNotEmpty()) throw GradleException("tests/bench: $stray aren't general tools; one optimization's bench goes in tests/bench/scratch/")
        val scratch = root.resolve("scratch").walk().filter { it.isFile }.map { it.relativeTo(root).invariantSeparatorsPath }.sorted().toList()
        if (scratch.isEmpty()) return
        val gitRef = ref.getOrElse("")
        if (gitRef == "refs/heads/main" || gitRef.startsWith("refs/tags/") || release.isPresent)
            throw GradleException("$scratch: per-optimization benches never reach main or a release; delete tests/bench/scratch/")
        logger.warn("::warning::Delete tests/bench/scratch/ before merging: ${scratch.joinToString()}")
    }
}
