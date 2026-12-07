package io.github.sabopura.violatv.tools

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.PatchException
import io.github.sabopura.violatv.targets.allSearches
import io.github.sabopura.violatv.targets.allTargets
import io.github.sabopura.violatv.targets.count
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipFile

/**
 * fpscan (goal R6): matches every target (and search) against many Twitch versions without changing them, and
 * reports how many methods each target matches in each version. A good target matches exactly one
 * method in every version; the report counts how many versions in a row, newest first, it does so.
 *
 * usage: fpscan <out-dir> <twitch.apk|.apkm> ...
 */
fun main(args: Array<String>) {
    val out = File(args[0]).apply { mkdirs() }
    val inputs = args.drop(1).map(::File).sortedByDescending { versionOf(it).joinToString("") { "%05d".format(it) } }
    val temp = Files.createTempDirectory("fpscan").toFile()
    val counts = linkedMapOf<String, Map<String, Int>>()
    try {
        for (input in inputs) {
            val version = versionOf(input).joinToString(".")
            val started = System.currentTimeMillis()
            counts[version] = scan(baseApk(input, temp), temp)
            println("$version: ${counts[version]} (${(System.currentTimeMillis() - started) / 1000}s)")
        }
    } finally {
        temp.deleteRecursively()
    }
    out.resolve("fpscan.md").writeText(report(counts))
    out.resolve("fpscan.json").writeText(json(counts))
    println(report(counts))
}

private fun scan(apk: File, temp: File): Map<String, Int> {
    val result = linkedMapOf<String, Int>()
    val scanPatch = bytecodePatch {
        execute {
            for (target in allTargets) result[target.id] = count(target)
            // A search whose target is missing or ambiguous finds nothing.
            for (search in allSearches) result[search.id] = try { search.count(this) } catch (missing: PatchException) { 0 }
        }
    }
    Patcher(PatcherConfig(apkFile = apk, temporaryFilesPath = temp.resolve("patcher"))).use { patcher ->
        patcher += setOf(scanPatch)
        runBlocking {
            patcher().collect { if (it.exception != null) throw it.exception!! }
        }
    }
    return result
}

/** An APKM is a zip of split APKs; every class is in base.apk. */
private fun baseApk(input: File, temp: File): File {
    if (input.extension != "apkm") return input
    val base = temp.resolve("base.apk")
    ZipFile(input).use { zip ->
        zip.getInputStream(zip.getEntry("base.apk")).use { source -> base.outputStream().use { source.copyTo(it) } }
    }
    return base
}

/** `twitch-32.2.0-3202006.apkm` is version 32.2.0. */
private fun versionOf(file: File): List<Int> =
    Regex("(\\d+)\\.(\\d+)\\.(\\d+)").find(file.name)?.groupValues?.drop(1)?.map(String::toInt) ?: listOf(0)

internal fun report(counts: Map<String, Map<String, Int>>): String = buildString {
    val versions = counts.keys.toList()
    val targets = counts.values.flatMap { it.keys }.distinct()
    appendLine("# fpscan: methods each target matches, newest version first")
    appendLine()
    appendLine("| target | stable for | ${versions.joinToString(" | ")} |")
    appendLine("| --- | --- | ${versions.joinToString(" | ") { "---" }} |")
    for (target in targets) {
        val row = versions.map { counts.getValue(it)[target] ?: 0 }
        val stable = row.takeWhile { it == 1 }.size
        appendLine("| $target | $stable of ${versions.size} | ${row.joinToString(" | ")} |")
    }
}

private fun json(counts: Map<String, Map<String, Int>>): String =
    counts.entries.joinToString(",\n", "{\n", "\n}\n") { (version, byTarget) ->
        "  \"$version\": {" + byTarget.entries.joinToString(", ") { "\"${it.key}\": ${it.value}" } + "}"
    }
