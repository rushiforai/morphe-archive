package app.morphe.util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    if (args.size !in 3..4) {
        System.err.println("usage: <bundle.mpp> <input.apk> <output.apk> [enabled patch names, comma separated]")
        exitProcess(2)
    }

    val bundle = File(args[0])
    val input = File(args[1])
    val output = File(args[2])
    val extraEnabled = args.getOrNull(3).orEmpty().split(",").map(String::trim).filter(String::isNotEmpty).toSet()
    val allPatches = loadPatchesFromJar(setOf(bundle))

    Files.copy(input.toPath(), output.toPath(), StandardCopyOption.REPLACE_EXISTING)

    var failures = 0
    Patcher(PatcherConfig(apkFile = input, validate = true)).use { patcher ->
        val targetPackage = patcher.context.packageMetadata.packageName
        val patches = allPatches.filter { patch ->
            val compatible = patch.compatibility == null || patch.compatibility!!.any { it.packageName == targetPackage }
            compatible && (patch.default || patch.name in extraEnabled)
        }.toSet()
        println("Loaded ${patches.size} compatible patches for $targetPackage from ${bundle.name}")
        patcher += patches
        runBlocking {
            patcher().collect { result ->
                val error = result.exception
                if (error != null) {
                    failures++
                    System.err.println("FAILED ${result.patch.name}: ${error.message}")
                } else {
                    println("OK     ${result.patch.name}")
                }
            }
        }
        with(ApkUtils) { patcher.get().applyTo(output) }
    }

    println("Wrote ${output.path} ($failures failed)")
    if (failures > 0) exitProcess(1)
}
