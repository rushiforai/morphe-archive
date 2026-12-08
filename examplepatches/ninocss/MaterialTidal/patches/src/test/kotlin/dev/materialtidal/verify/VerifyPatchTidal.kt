package dev.materialtidal.verify

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.zip.ZipFile

fun main(args: Array<String>) {
    require(args.size >= 3) {
        "Usage: VerifyPatchTidalKt <tidal.xapk|tidal.apkm|base.apk> <patches.mpp> <verifyWorkDir> [extraArchives...]"
    }

    val archiveFiles = listOf(File(args[0])) + args.drop(3).map(::File)
    val mppFile = File(args[1])
    val workDir = File(args[2]).apply { mkdirs() }

    archiveFiles.forEach { file ->
        require(file.isFile) { "Missing target archive file: $file" }
    }
    require(mppFile.isFile) { "Missing MPP file: $mppFile" }

    val patchLoader = loadPatchesFromJar(setOf(mppFile))
    val patches = patchLoader.toSet()
    println("Loaded ${patches.size} patch(es) from ${mppFile.name}: ${patches.map { it.name }}")
    require(patches.isNotEmpty()) { "No patches loaded from $mppFile" }

    for (archiveFile in archiveFiles) {
        println("=== Verifying ${archiveFile.name} ===")
        val targetWorkDir = workDir.resolve(archiveFile.name.replace('.', '_')).apply { mkdirs() }
        val baseApk = targetWorkDir.resolve("base.apk")
        extractBaseApk(archiveFile, baseApk)

        val patcherWorkDir = targetWorkDir.resolve("patcher-work")
        val config = PatcherConfig(
            apkFile = baseApk,
            temporaryFilesPath = patcherWorkDir,
            validate = true,
        )

        val failures = mutableListOf<String>()
        var dexCount = 0

        Patcher(config).use { patcher ->
            patcher += patches
            runBlocking {
                patcher().collect { result ->
                    val ex = result.exception
                    if (ex != null) {
                        failures += "${result.patch}: ${ex.message}\n${ex.stackTraceToString()}"
                    } else {
                        println("PASS (${archiveFile.name}): ${result.patch}")
                    }
                }
            }

            if (failures.isNotEmpty()) {
                error("Patch verification failed for ${archiveFile.name}:\n" + failures.joinToString("\n---\n"))
            }

            println("Compiling patched DEX files for ${archiveFile.name}...")
            val patcherResult = patcher.get()
            val dexOutDir = targetWorkDir.resolve("patched-dex").apply {
                deleteRecursively()
                mkdirs()
            }
            patcherResult.dexFiles.forEach { dex ->
                dexCount++
                dexOutDir.resolve(dex.name).outputStream().use { out ->
                    dex.stream.copyTo(out)
                }
            }
            println("Compiled $dexCount patched DEX file(s) for ${archiveFile.name} to ${dexOutDir.absolutePath}")
        }
    }

    println("ALL VERIFICATIONS PASSED.")
}

private fun extractBaseApk(archiveFile: File, outApk: File) {
    if (archiveFile.extension.equals("apk", ignoreCase = true)) {
        println("Copying ${archiveFile.name} to ${outApk.name}...")
        archiveFile.copyTo(outApk, overwrite = true)
        return
    }
    println("Extracting base APK from ${archiveFile.name}...")
    ZipFile(archiveFile).use { zip ->
        val entry = zip.getEntry("base.apk")
            ?: zip.getEntry("com.aspiro.tidal.apk")
            ?: error("Neither base.apk nor com.aspiro.tidal.apk found inside ${archiveFile.name}")
        zip.getInputStream(entry).use { input ->
            outApk.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
}
