package me.toidicakhia.patches.locket.history

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.writer.io.FileDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LocketPostCaptureTimeDisplayPatchTest {
    private val dex = DexBackedDexFile.fromInputStream(
        Opcodes.forApi(27), File("/tmp/bloomcode/locket262/dex/classes3.dex").inputStream().buffered(),
    )

    @Test fun exactNativeCaptureArgumentAndAssembledClass() {
        val immutable = dex.classes.single { it.type == "Lel7;" }
        val original = immutable.methods.single {
            it.toString() == "Lel7;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
        }.toMutable()
        val before = original.instructions.toList()
        val insertion = before.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString() == HISTORY_FORMATTER
        }
        assertTrue(insertion > 0)
        patchHistoryByline(original)
        val after = original.instructions.toList()
        assertEquals(before.size + 2, after.size)
        before.forEachIndexed { index, originalInstruction ->
            val actual = if (index < insertion) after[index] else after[index + 2]
            assertEquals(originalInstruction.toString(), actual.toString())
        }
        val hook = after[insertion] as ReferenceInstruction
        assertEquals("Lme/toidicakhia/extension/locket/displaytime/PostCaptureTimeBridge;" +
            "->captureTimeWithRevision(Ljava/lang/Object;Ljava/lang/Object;)Ljava/time/Instant;",
            hook.reference.toString())
        val call = after[insertion + 2] as FiveRegisterInstruction
        assertEquals(HISTORY_FORMATTER, (call as ReferenceInstruction).reference.toString())
        assertEquals(4, call.registerC, "Only the fresh capture Instant is replaced")
        assertEquals(7, call.registerD, "Native live reference Instant is untouched")
        assertEquals(9, call.registerE, "Original composer is preserved")
        assertNotNull(load(inlineAssemble(immutable)), "Reassembled exact history class")
    }

    @Test fun nativeMomentAndEpochRemainReadOnly() {
        val el7 = File("/tmp/bloomcode/locket262/smali/classes3/el7.smali").readText()
        assertTrue(el7.contains("invoke-virtual {v12}, Lhm7;->e()Ljava/time/Instant;"))
        assertTrue(!el7.contains("iput-wide"))
        val hm7 = File("/tmp/bloomcode/locket262/smali/classes2/hm7.smali").readText()
        assertTrue(hm7.contains(".field public final e:J"))
        assertTrue(hm7.contains("invoke-static {v2, v3, v0, v1}, Ljava/time/Instant;->ofEpochSecond(JJ)Ljava/time/Instant;"))
    }

    private fun inlineAssemble(immutable: com.android.tools.smali.dexlib2.iface.ClassDef): ByteArray {
        val mutable = immutable.toMutable()
        val methods = mutable.methods.toMutableList()
        mutable.methods.clear()
        methods.forEach { method ->
            if (method.toString() == "Lel7;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;") {
                mutable.methods.add(method.toMutable().also { patchHistoryByline(it) })
            } else mutable.methods.add(method)
        }
        val pool = DexPool(Opcodes.forApi(27))
        pool.internClass(mutable)
        val output = File.createTempFile("locket-el7", ".dex").apply { deleteOnExit() }
        pool.writeTo(FileDataStore(output))
        return ByteArrayOutputStream().also { it.write(output.readBytes()) }.toByteArray()
    }

    private fun load(bytes: ByteArray) = DexBackedDexFile.fromInputStream(null, bytes.inputStream())
}
