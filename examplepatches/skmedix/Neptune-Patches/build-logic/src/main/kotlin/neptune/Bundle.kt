package neptune

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject

/**
 * The .mpp Morphe loads: the manifest, the patches' JVM classes, their resources (with the compacted runtime in place
 * of bootstrap.js), extensions/<name>.mpe and the patches' own classes.dex, like Morphe's official plugin lays it out.
 * Timestamps and order are fixed, so the same inputs always give the same bundle.
 */
@CacheableTask
abstract class MppBundle : DefaultTask() {
    @get:Input abstract val manifest: ListProperty<String>
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val classes: ConfigurableFileCollection
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val resources: DirectoryProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val runtime: RegularFileProperty
    @get:InputFiles @get:PathSensitive(PathSensitivity.NAME_ONLY) abstract val mpe: ConfigurableFileCollection
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val dex: DirectoryProperty
    @get:OutputFile abstract val bundle: RegularFileProperty
    @get:OutputFile abstract val checksums: RegularFileProperty

    @TaskAction
    fun write() {
        val out = bundle.get().asFile
        ZipOutputStream(out.outputStream().buffered()).use { zip ->
            fun add(name: String, content: ByteArray) {
                zip.putNextEntry(ZipEntry(name).apply { timeLocal = LocalDateTime.of(1980, 1, 1, 0, 0) })
                zip.write(content)
                zip.closeEntry()
            }
            add("META-INF/MANIFEST.MF", manifest.get().joinToString("\r\n", postfix = "\r\n\r\n").toByteArray())
            classes.files.flatMap { root -> root.filesUnder().map { it.relativeTo(root).invariantSeparatorsPath to it } }
                .filter { it.first != "META-INF/MANIFEST.MF" }.sortedBy { it.first }
                .forEach { (name, file) -> add(name, file.readBytes()) }
            val resourceRoot = resources.get().asFile
            resourceRoot.filesUnder().sortedBy { it.relativeTo(resourceRoot).invariantSeparatorsPath.split('/').joinToString("\u0000") }
                .forEach { file ->
                    val name = file.relativeTo(resourceRoot).invariantSeparatorsPath
                    add(name, (if (file.name == "bootstrap.js") runtime.get().asFile else file).readBytes())
                }
            mpe.files.sortedBy { it.name }.forEach { add("extensions/${it.name}", it.readBytes()) }
            dex.get().asFile.listFiles { file -> file.name.matches(Regex("classes\\d*\\.dex")) }!!.sortedBy { it.name }
                .forEach { add(it.name, it.readBytes()) }
        }
        val digest = MessageDigest.getInstance("SHA-256").digest(out.readBytes()).joinToString("") { "%02x".format(it) }
        checksums.get().asFile.writeText("$digest  ${out.name}\n")
        logger.lifecycle("Bundle: $out")
    }

    private fun File.filesUnder() = walk().filter { it.isFile }.toList()
}

/**
 * patches-bundle.json, the manifest Morphe Manager reads to find and update the bundle. Its description is this
 * version's CHANGELOG.md sections, which Manager shows while its cached CHANGELOG.md doesn't list the version yet:
 * GitHub's raw file cache (5 minutes) and Manager's own (10 minutes) still hold the old file for every new release.
 */
abstract class BundleMetadata : DefaultTask() {
    @get:Input abstract val version: Property<String>
    @get:Input abstract val releaseTag: Property<String>
    @get:Input abstract val releaseAsset: Property<String>
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val releaseNotes: RegularFileProperty
    @get:OutputFile abstract val output: RegularFileProperty
    @get:Inject abstract val exec: ExecOperations

    @TaskAction
    fun write() {
        val version = version.get()
        val notes = ByteArrayOutputStream()
        exec.exec {
            commandLine(python, releaseNotes.get().asFile, version)
            environment("PYTHONUTF8", "1")
            standardOutput = notes
        }
        val description = notes.toString(Charsets.UTF_8).replace("\r\n", "\n").substringAfter("\n").trim() + "\n"
        val file = output.get().asFile
        // Manager treats a new created_at as an update, so an already released version keeps its own. It parses it as a
        // kotlinx LocalDateTime: an offset such as "+00:00" or "Z" makes it reject the whole source.
        val previous = if (file.isFile) file.readText() else ""
        val createdAt = Regex(""""created_at": "([^"]+)"""").find(previous)
            ?.takeIf { Regex(""""version": "([^"]+)"""").find(previous)?.groupValues?.get(1) == version }?.groupValues?.get(1)
            ?: LocalDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))
        val repository = "https://github.com/skmedix/Neptune-Patches/releases"
        val fields = listOf(
            "created_at" to createdAt,
            "description" to description,
            "download_url" to "$repository/download/${releaseTag.get()}/${releaseAsset.get()}",
            "page_url" to "$repository/tag/${releaseTag.get()}",
            "signature_download_url" to "",
            "version" to version,
        )
        if (!Regex("""\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2}(\.\d{1,9})?)?""").matches(createdAt))
            throw GradleException("patches-bundle.json: created_at must be a LocalDateTime without a UTC offset")
        // The fallback release notes must split into Morphe's sections, like CHANGELOG.md does.
        if (!Regex("^### \\S", RegexOption.MULTILINE).containsMatchIn(description) ||
            !Regex("^\\* \\*\\*Discord", RegexOption.MULTILINE).containsMatchIn(description))
            throw GradleException("patches-bundle.json: description must be the release's CHANGELOG.md sections")
        file.writeText(fields.joinToString(",\n", "{\n", "\n}\n") { (key, value) -> "  \"$key\": ${json(value)}" })
    }

    /** A JSON string the way Python's json.dumps writes it: ASCII only, so the file never depends on an encoding. */
    private fun json(value: String) = buildString {
        append('"')
        for (c in value) when {
            c == '"' -> append("\\\"")
            c == '\\' -> append("\\\\")
            c == '\n' -> append("\\n")
            c == '\r' -> append("\\r")
            c == '\t' -> append("\\t")
            c < ' ' || c > '~' -> append("\\u%04x".format(c.code))
            else -> append(c)
        }
        append('"')
    }
}
