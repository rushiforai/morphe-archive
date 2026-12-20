package dev.jason.gboardpatches.patches.gboard.features.settingshomepage

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardHelpFeedbackBytecodePatchTest {
    private val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
    private val runtimeDescriptor = RuntimeAbiCatalog.abi(RuntimeCallId.HELP_FEEDBACK_RUNTIME_OPEN_GITHUB_ISSUES).reference

    @Test
    fun `stock help listener gets a guarded cid seven redirect with exact instructions and branches`() {
        val method = buildStockListener()
        val stockCount = method.insnsList().size
        method.applyHelpFeedbackRedirect()

        val impl = checkNotNull(method.implementation)
        val insns = impl.instructions.toList()
        assertEquals(52, impl.registerCount)
        assertEquals(13 + stockCount, insns.size)
        assertEquals(1, insns.count { it.isMethodReference(runtimeDescriptor) })
        val stockEntryAddr = insns[13].location.codeAddress

        fun assertTwoReg(idx: Int, op: String, rA: Int, rB: Int) {
            assertTrue(insns[idx].isOpcode(op))
            assertEquals(rA, (insns[idx] as TwoRegisterInstruction).registerA)
            assertEquals(rB, (insns[idx] as TwoRegisterInstruction).registerB)
        }
        assertTwoReg(0, "MOVE_OBJECT_FROM16", 0, 50)
        assertTwoReg(1, "IGET", 1, 0); assertTrue(insns[1].isFieldReference("Lfbx;->\$cid:I"))
        assertTrue(insns[2].isLiteralWrite(2, 7L))
        assertTwoReg(3, "IF_NE", 1, 2)
        assertEquals(stockEntryAddr, (insns[3] as BuilderOffsetInstruction).target.location.codeAddress)
        assertTwoReg(4, "IGET_OBJECT", 0, 0); assertTrue(insns[4].isFieldReference("Lfbx;->a:Ljava/lang/Object;"))
        assertTwoReg(5, "INSTANCE_OF", 1, 0); assertEquals("Lad;", (insns[5] as ReferenceInstruction).reference.toString())
        assertTrue(insns[6].isOpcode("IF_EQZ")); assertEquals(1, (insns[6] as OneRegisterInstruction).registerA)
        assertEquals(stockEntryAddr, (insns[6] as BuilderOffsetInstruction).target.location.codeAddress)
        assertTrue(insns[7].isOpcode("CHECK_CAST")); assertEquals("Lad;", (insns[7] as ReferenceInstruction).reference.toString()); assertEquals(0, (insns[7] as OneRegisterInstruction).registerA)
        assertTrue(insns[8].isInvoke("INVOKE_VIRTUAL", "Lad;->x()Landroid/content/Context;", 0))
        assertTrue(insns[9].isOpcode("MOVE_RESULT_OBJECT")); assertEquals(0, (insns[9] as OneRegisterInstruction).registerA)
        assertTrue(insns[10].isInvoke("INVOKE_STATIC", runtimeDescriptor, 0))
        assertTrue(insns[11].isLiteralWrite(0, 1L))
        assertTrue(insns[12].isOpcode("RETURN")); assertEquals(0, (insns[12] as OneRegisterInstruction).registerA)
    }

    @Test
    fun `reapplying the transformation is idempotent`() {
        val method = buildStockListener()
        method.applyHelpFeedbackRedirect()
        val once = method.insnsList()
        method.applyHelpFeedbackRedirect()
        val twice = method.insnsList()
        assertEquals(once.size, twice.size)
        assertEquals(once.map { it.semanticShape() }, twice.map { it.semanticShape() })
        assertEquals(1, twice.count { it.isMethodReference(runtimeDescriptor) })
    }

    @Test
    fun `unexpected register count is refused`() {
        assertThrows(IllegalStateException::class.java) { buildStockListener(51).applyHelpFeedbackRedirect() }
    }

    @Test
    fun `try blocks in stock method are refused`() {
        val method = buildStockListener()
        val impl = checkNotNull(method.implementation)
        impl.addCatch("Ljava/lang/Exception;", impl.newLabelForIndex(0), impl.newLabelForIndex(2), impl.newLabelForIndex(3))
        assertThrows(IllegalStateException::class.java) { method.applyHelpFeedbackRedirect() }
    }

    @Test
    fun `missing cid dispatch is refused`() {
        val method = testMethod("Lfbx;", "b", listOf("Landroidx/preference/Preference;"), "Z", publicFinal, 52, "const/4 v0, 0x0\nreturn v0")
        assertThrows(IllegalStateException::class.java) { method.applyHelpFeedbackRedirect() }
    }

    @Test
    fun `duplicate delegate is refused instead of patched`() {
        val method = buildStockListener()
        method.addInstructions(1, "invoke-static {v0}, $runtimeDescriptor\ninvoke-static {v0}, $runtimeDescriptor")
        assertThrows(IllegalStateException::class.java) { method.applyHelpFeedbackRedirect() }
    }

    @Test
    fun `wrong target signatures are refused`() {
        val pref = listOf("Landroidx/preference/Preference;")
        listOf(
            testMethod("Lfbx;", "other", pref, "Z", publicFinal, 52, "const/4 v0, 0x0\nreturn v0"),
            testMethod("Lfbx;", "b", listOf("Ljava/lang/Object;"), "Z", publicFinal, 52, "const/4 v0, 0x0\nreturn v0"),
            testMethod("Lfbx;", "b", pref, "V", publicFinal, 52, "return-void"),
        ).forEach { m -> assertThrows(IllegalStateException::class.java) { m.applyHelpFeedbackRedirect() } }
    }

    @Test
    fun `misdirected IF_NE branch target is refused`() {
        val method = buildStockListener()
        val stockBody = method.insnsList()
        method.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget v1, v0, Lfbx;->${'$'}cid:I
                const/4 v2, 0x7
                if-ne v1, v2, :wrong_stock
                iget-object v0, v0, Lfbx;->a:Ljava/lang/Object;
                instance-of v1, v0, Lad;
                if-eqz v1, :right_stock
                check-cast v0, Lad;
                invoke-virtual {v0}, Lad;->x()Landroid/content/Context;
                move-result-object v0
                invoke-static {v0}, $runtimeDescriptor
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("wrong_stock", stockBody[1]),
            ExternalLabel("right_stock", stockBody[0]),
        )
        assertThrows(IllegalStateException::class.java) { method.applyHelpFeedbackRedirect() }
    }

    @Test
    fun `truncated patched sequence without trailing stock body is refused`() {
        val method = buildStockListener()
        method.applyHelpFeedbackRedirect()
        method.removeInstructions(13, method.insnsList().size - 13)
        assertThrows(IllegalStateException::class.java) { method.applyHelpFeedbackRedirect() }
    }

    private fun buildStockListener(registerCount: Int = 52): MutableMethod =
        testMethod(
            "Lfbx;", "b", listOf("Landroidx/preference/Preference;"), "Z", publicFinal, registerCount,
            "move-object/from16 v0, p0\niget v1, v0, Lfbx;->${'$'}cid:I\nconst/4 v0, 0x0\nreturn v0",
        )
}
