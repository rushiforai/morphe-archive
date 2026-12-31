package io.github.kvmy666.gboardplus.tools

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkMerger
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.system.exitProcess

private fun usage(): Nothing {
    System.err.println(
        """
        Usage:
          P0Harness merge <inputDir|apkm> <outputApk>
          P0Harness list <patches.mpp>
          P0Harness patch <inputApk> <patches.mpp> <outputApk> [tempDir]
        """.trimIndent()
    )
    exitProcess(1)
}

fun main(args: Array<String>) {
    when (args.firstOrNull()) {
        "merge" -> merge(args)
        "list" -> list(args)
        "patch" -> patch(args)
        else -> usage()
    }
}

private fun merge(args: Array<String>) {
    if (args.size != 3) usage()

    val input = File(args[1])
    val output = File(args[2])
    ApkMerger().merge(input, output, validateModules = true)
    println("Merged ${input.absolutePath} -> ${output.absolutePath}")
}

private fun list(args: Array<String>) {
    if (args.size != 2) usage()

    val patches = loadPatchesFromJar(setOf(File(args[1])))
    patches.sortedBy { it.name }.forEach { patch ->
        val compatibility = patch.compatibility?.joinToString { target ->
            "${target.name ?: "?"}(${target.packageName ?: "any"})"
        } ?: "universal"

        println("${patch.name} default=${patch.default} compatibleWith=$compatibility")
    }
}

private fun patch(args: Array<String>) {
    if (args.size !in 4..5) usage()

    val inputApk = File(args[1])
    val patchesFile = File(args[2])
    val outputApk = File(args[3])
    val temporaryDir = File(args.getOrElse(4) { "out/tools/p0-patch-temp" })

    require(inputApk.canonicalFile != outputApk.canonicalFile) {
        "The output APK must not be the input APK: $outputApk"
    }

    val patches = loadPatchesFromJar(setOf(patchesFile))
    var failed = false

    Patcher(
        PatcherConfig(
            apkFile = inputApk,
            temporaryFilesPath = temporaryDir,
            validate = true,
        )
    ).use { patcher ->
        patcher += patches.toSet()

        runBlocking {
            patcher().collect { result ->
                val name = result.patch.name ?: result.patch.toString()
                val exception = result.exception
                if (exception == null) {
                    println("$name: OK")
                } else {
                    failed = true
                    println("$name: FAIL ${exception.message}")
                }
            }
        }

        if (failed) error("One or more patches failed; not writing $outputApk")

        patcher.writeApk(outputApk)
        println("Wrote ${outputApk.absolutePath}")
    }
}
