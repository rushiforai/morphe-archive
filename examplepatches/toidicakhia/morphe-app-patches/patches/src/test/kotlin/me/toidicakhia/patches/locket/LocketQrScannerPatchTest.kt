package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import me.toidicakhia.patches.locket.friends.hookQrConfigRead

class LocketQrScannerPatchTest {
    @Test
    fun `only QR config is overridden before the native parser reads it`() {
        val reader = reader(
            """
            const-string v0, "android_qr_code_config"
            invoke-virtual {v1, v0}, Lla5;->b(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v16
            if-eqz v16, :missing
            invoke-static/range {v16 .. v16}, Lnative;->parseQr(Ljava/lang/String;)V
            :missing
            const/4 v0, 0x0
            return-object v0
            """,
        )
        val original = reader.instructions.toList()

        hookQrConfigRead(reader)

        val patched = reader.instructions.toList()
        assertEquals(original.map { it.opcode }, (patched.take(7) + patched.drop(9)).map { it.opcode })
        val hook = patched[7] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode)
        assertEquals(16, hook.startRegister)
        assertEquals(1, hook.registerCount)
        assertEquals(
            "Lme/toidicakhia/extension/locket/LocketRuntime;->resolveQrScannerConfig(Ljava/lang/String;)Ljava/lang/String;",
            (hook as ReferenceInstruction).reference.toString(),
        )
        val result = patched[8] as OneRegisterInstruction
        assertEquals(Opcode.MOVE_RESULT_OBJECT, result.opcode)
        assertEquals(16, result.registerA)
    }

    @Test
    fun `hooks a jumbo key read with a range invoke`() {
        val reader = reader(
            """
            move-object/from16 v15, p0
            const-string/jumbo v16, "android_qr_code_config"
            invoke-virtual/range {v15 .. v16}, Lla5;->b(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v15
            return-object v15
            """,
        )

        hookQrConfigRead(reader)

        val patched = reader.instructions.toList()
        val hook = patched[8] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode)
        assertEquals(15, hook.startRegister)
        assertEquals(15, (patched[9] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.RETURN_OBJECT, patched[10].opcode)
    }

    @Test
    fun `rejects a lookup that uses a different key register`() {
        val reader = reader(
            """
            const-string v2, "android_qr_code_config"
            invoke-virtual {v1, v0}, Lla5;->b(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v16
            const/4 v0, 0x0
            return-object v0
            """,
        )
        val original = reader.instructions.toList()

        assertFailsWith<PatchException> { hookQrConfigRead(reader) }
        assertEquals(original, reader.instructions.toList())
    }

    @Test
    fun `rejects an ambiguous QR config lookup before editing bytecode`() {
        val lookup = """
            const-string v0, "android_qr_code_config"
            invoke-virtual {v1, v0}, Lla5;->b(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v16
        """.trimIndent()
        val reader = reader("$lookup\n$lookup\nreturn-object v16")
        val original = reader.instructions.toList()

        assertFailsWith<PatchException> { hookQrConfigRead(reader) }
        assertEquals(original, reader.instructions.toList())
    }

    private fun reader(body: String) = ImmutableMethod(
        "Lgg6;",
        "a",
        listOf(ImmutableMethodParameter("Lla5;", null, null)),
        "Lbg6;",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(18),
    ).toMutable().apply {
        addInstructions(
            0,
            """
            move-object/from16 v1, p0
            const-string v0, "other_config"
            invoke-virtual {v1, v0}, Lla5;->b(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            """.trimIndent(),
        )
        addInstructions(4, body.trimIndent())
    }
}
