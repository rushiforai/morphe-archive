package io.github.warleysr.nsfwblocker.patches

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.util.zip.ZipFile
import kotlin.io.path.createTempDirectory
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class Reddit2026_51_0_PatchTest {
    @Test
    fun testPatchReddit2026_51_0() {
        val apkm = File(
            """C:\Users\safe\Downloads\com.reddit.frontpage_2026.51.0-2651001_3arch_6dpi_23lang_66b701b022f196e604ab59f97aa38b6b_apkmirror.com.apkm"""
        )
        assumeTrue(apkm.exists(), "Reference APKM must exist to run integration patch test")

        val tempDir = createTempDirectory("nsfw-test-51").toFile()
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
        val verifyPatch = patch(name = "VerifyShareActionStateRegisters") {
            dependsOn(removeDownloadOptionPatch)
            execute {
                val stateHolder = classDefBy("Lcom/reddit/sharing/actions/d;")
                listOf("b", "c").forEach { methodName ->
                    val method = stateHolder.methods.first { it.name == methodName }
                    val impl = requireNotNull(method.implementation)
                    assertTrue(impl.registerCount >= 2, "$methodName must have >= 2 registers, got ${impl.registerCount}")
                    val ins = impl.instructions.toList()
                    assertTrue(ins[0].opcode == Opcode.NEW_INSTANCE)
                    assertTrue(ins[1].opcode == Opcode.CONST_4)
                    val newInstReg = (ins[0] as OneRegisterInstruction).registerA
                    val constReg = (ins[1] as OneRegisterInstruction).registerA
                    assertNotEquals(
                        newInstReg,
                        constReg,
                        "$methodName must use distinct registers for new-instance (v$newInstReg) and const/4 (v$constReg)"
                    )
                    println("Verified $methodName: registerCount=${impl.registerCount}, newInst=v$newInstReg, const0=v$constReg")
                }
            }
        }

        try {
            Patcher(PatcherConfig(baseApk, workspace)).use { patcher ->
                patcher += setOf(blockNsfwContentPatch, removeDownloadOptionPatch, removeSearchBarPatch, verifyPatch)
                runBlocking {
                    patcher().collect { result ->
                        println("Patch result for ${result.patch.name}: exception=${result.exception}")
                        result.exception?.let { throw it }
                    }
                }
                // Compile patched DEX and resources to verify bytecode validity.
                val result = patcher.get()
                assertFalse(result.dexFiles.isEmpty(), "Expected patched dex files")
            }
        } finally {
            logger.removeHandler(handler)
        }

        assertFalse(warnings.isNotEmpty(), "Expected no patch warnings, got: $warnings")
    }
}
