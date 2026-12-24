package dev.arch.gboardairewrite.patches

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class AiRewritePatchTest {

    @Test
    fun catalogPublishesOneTapAiRewritePatch() {
        val patches = PatchCatalog.morpheRegistrations
        assertEquals(1, patches.size)
        val patch = patches.single()
        assertEquals("One-Tap AI Rewrite Button", patch.name)
        assertTrue(patch.default)
        val compat = patch.compatibility!!.single()
        assertEquals(GBOARD_PACKAGE, compat.packageName)
        assertEquals(listOf(VERIFIED_GBOARD_18_8_3_VERSION), compat.targets.map { it.version })
    }

    @Test
    fun patchAppliesCleanlyToStockAndAlreadyPatchedGboard1883() {
        val bundle = File("build/libs").listFiles { f ->
            f.name.endsWith(".mpp") && !f.name.contains("sources") && !f.name.contains("javadoc")
        }?.maxByOrNull { it.lastModified() }
        assumeTrue("Built .mpp bundle must exist", bundle != null && bundle.isFile)

        val stockApk = File("/tmp/gboard-morphe-research/stock-18.8.3/base.apk")
        val stackedApk = File("/tmp/gboard-morphe-research/gboard-apk/patched-base.apk")
        assumeTrue("Local Gboard 18.8.3 APKs must exist for integration check", stockApk.isFile && stackedApk.isFile)

        listOf(stockApk, stackedApk).forEach { apk ->
            val workspace = Files.createTempDirectory("morphe-verify-${apk.nameWithoutExtension}").toFile()
            try {
                val loaded = loadPatchesFromJar(setOf(bundle!!))
                val patcher = Patcher(
                    PatcherConfig(
                        apkFile = apk,
                        temporaryFilesPath = workspace,
                    ),
                )
                patcher.use { p ->
                    p += loaded
                    val results = runBlocking { p.invoke().toList() }
                    assertTrue("Expected at least 1 patch result for ${apk.name}", results.isNotEmpty())
                    results.forEach { res ->
                        assertNull(
                            "Patch ${res.patch.name} failed on ${apk.name}: ${res.exception?.message}",
                            res.exception,
                        )
                    }
                    val output = p.get()
                    assertTrue("Expected patched dex files for ${apk.name}", output.dexFiles.isNotEmpty())
                    assertNotNull("Expected patched resources for ${apk.name}", output.resources)
                }
            } finally {
                workspace.deleteRecursively()
            }
        }
    }
}
