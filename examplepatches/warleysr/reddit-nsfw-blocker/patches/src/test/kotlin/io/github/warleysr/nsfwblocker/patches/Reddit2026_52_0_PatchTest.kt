package io.github.warleysr.nsfwblocker.patches

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.util.zip.ZipFile
import kotlin.io.path.createTempDirectory
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class Reddit2026_52_0_PatchTest {
    @Test
    fun testPatchReddit2026_52_0() {
        val apkm = File(
            """C:\Users\safe\Downloads\com.reddit.frontpage-2026.52.0.apkm"""
        )
        assumeTrue(apkm.exists(), "Reference APKM must exist to run integration patch test")

        val tempDir = createTempDirectory("nsfw-test-52").toFile()
        val baseApk = File(tempDir, "base.apk")
        ZipFile(apkm).use { zip ->
            val entry = zip.getEntry("base.apk")
            requireNotNull(entry) { "base.apk not found inside APKM" }
            zip.getInputStream(entry).use { input ->
                baseApk.outputStream().use { output -> input.copyTo(output) }
            }
        }

        val workspace = File(tempDir, "workspace")
        val warnings = mutableListOf<String>()
        val logger = java.util.logging.Logger.getLogger("io.github.warleysr.nsfwblocker.patches")
        val handler = object : java.util.logging.Handler() {
            override fun publish(record: java.util.logging.LogRecord) {
                if (record.level.intValue() >= java.util.logging.Level.WARNING.intValue()) {
                    warnings.add("${record.level}: ${record.message}")
                }
            }
            override fun flush() = Unit
            override fun close() = Unit
        }
        logger.addHandler(handler)

        val verifySearchBarPatch = patch(name = "VerifyRemoveSearchBar") {
            dependsOn(removeSearchBarPatch)
            execute {
                val searchBarClass = classDefBy("Lq170;")
                val searchBarMethod = searchBarClass.methods.first {
                    it.name == "b" && it.returnType == "V" && it.parameterTypes.size == 7
                }
                val ins = requireNotNull(searchBarMethod.implementation).instructions.toList()
                assertEquals(Opcode.INVOKE_STATIC, ins[0].opcode)
                assertEquals(Opcode.MOVE_RESULT, ins[1].opcode)
                assertEquals(Opcode.IF_EQZ, ins[2].opcode)
                assertEquals(Opcode.MOVE_OBJECT_FROM16, ins[3].opcode)
                assertEquals(Opcode.MOVE_OBJECT_FROM16, ins[4].opcode)
                assertEquals(Opcode.INVOKE_STATIC, ins[5].opcode)
                assertEquals(Opcode.RETURN_VOID, ins[6].opcode)
            }
        }

        try {
            Patcher(PatcherConfig(baseApk, workspace)).use { patcher ->
                patcher += setOf(
                    blockNsfwContentPatch,
                    removeDownloadOptionPatch,
                    removeSearchBarPatch,
                    verifySearchBarPatch
                )
                runBlocking {
                    patcher().collect { result ->
                        println("Patch result for ${result.patch.name}: exception=${result.exception}")
                        result.exception?.let { throw it }
                    }
                }
                val result = patcher.get()
                assertFalse(result.dexFiles.isEmpty(), "Expected patched dex files")
            }
        } finally {
            logger.removeHandler(handler)
        }

        assertFalse(warnings.isNotEmpty(), "Expected no patch warnings, got: $warnings")
    }
}
