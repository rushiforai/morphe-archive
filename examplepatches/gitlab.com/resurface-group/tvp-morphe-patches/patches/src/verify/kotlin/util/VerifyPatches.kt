package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.system.exitProcess

/**
 * Applies the patches compatible with each APK's package and prints the result of each patch, to check
 * the patches against a new app version before adding it to the compatible versions.
 * Arguments: patches file, work directory, APKs.
 */
fun main(args: Array<String>) {
    require(args.size >= 3) { "Expected a patches file, a work directory and at least one APK." }
    val patchesFile = File(args[0])
    val workDirectory = File(args[1])

    val failedApks = args.drop(2).map(::File).filterNot { applyPatches(patchesFile, it, workDirectory.resolve(it.nameWithoutExtension)) }
    if (failedApks.isNotEmpty()) {
        System.err.println("Patches failed on: ${failedApks.joinToString { it.name }}")
        exitProcess(1)
    }
}

/** Returns whether every patch applied to [apk]. */
private fun applyPatches(patchesFile: File, apk: File, workDirectory: File): Boolean {
    println("== ${apk.name}")
    workDirectory.deleteRecursively()
    // Fingerprints keep their match, so every APK needs freshly loaded patches.
    val patches = loadPatchesFromJar(setOf(patchesFile)).toSet()
    var success = true
    Patcher(PatcherConfig(apk, workDirectory)).use { patcher ->
        // Patches without compatibility apply to any app.
        val packageName = patcher.context.packageMetadata.packageName
        patcher += patches.filter { patch ->
            patch.compatibility?.any { it.packageName == packageName } ?: true
        }.toSet()
        runBlocking {
            patcher().collect { result ->
                val error = result.exception
                success = success && error == null
                println("${if (error == null) "OK  " else "FAIL"} ${result.patch.name}${error?.let { ": $it" }.orEmpty()}")
            }
        }
    }
    workDirectory.deleteRecursively()
    return success
}
