/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.qconcursos

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patches.qconcursos.anki.ankiDroidPatch
import app.morphe.patches.qconcursos.navigation.randomUnresolvedQuestionPatch
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.nio.file.Files

internal class QconcursosPatchesTest {

    @Test
    fun `applies both QConcursos patches cleanly to APK`() {
        val apkPath = System.getenv("QCONCURSOS_APK") ?: System.getProperty("qconcursosApk")
        assumeTrue(!apkPath.isNullOrBlank(), "Skipping QConcursos APK test: QCONCURSOS_APK not set")

        val input = File(apkPath!!).canonicalFile
        assumeTrue(input.isFile, "QConcursos APK does not exist: $input")

        val workspace = Files.createTempDirectory("qconcursos-morphe-test").toFile()
        try {
            Patcher(PatcherConfig(input, workspace)).use { patcher ->
                patcher += setOf(randomUnresolvedQuestionPatch, ankiDroidPatch)
                runBlocking {
                    patcher().collect { result ->
                        result.exception?.let { throw it }
                        println("Applied: ${result.patch.name ?: result.patch.description}")
                    }
                }
                val result = patcher.get()
                val outDir = System.getenv("QCONCURSOS_OUT_DIR")
                if (!outDir.isNullOrBlank()) {
                    val dir = File(outDir).canonicalFile
                    dir.mkdirs()
                    for (dex in result.dexFiles) {
                        val target = File(dir, dex.name)
                        dex.stream.use { inputStream ->
                            target.outputStream().use { outputStream ->
                                inputStream.copyTo(outputStream)
                            }
                        }
                        println("Wrote patched dex: ${target.name} (${target.length()} bytes)")
                    }
                    result.resources?.resourcesApk?.let { resApk ->
                        val targetRes = File(dir, "resources.apk")
                        resApk.copyTo(targetRes, overwrite = true)
                        println("Wrote patched resources.apk (${targetRes.length()} bytes)")
                    }
                }
            }
        } finally {
            workspace.deleteRecursively()
        }
    }
}
