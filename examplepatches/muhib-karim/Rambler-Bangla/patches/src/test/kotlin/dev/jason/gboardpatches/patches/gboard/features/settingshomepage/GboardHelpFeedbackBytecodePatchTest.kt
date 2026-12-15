package dev.jason.gboardpatches.patches.gboard.features.settingshomepage

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.jason.gboardpatches.patches.gboard.shared.isFieldReference
import dev.jason.gboardpatches.patches.gboard.shared.isInvoke
import dev.jason.gboardpatches.patches.gboard.shared.isLiteralWrite
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.gboard.shared.semanticShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardHelpFeedbackBytecodePatchTest {
    private val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
    private val runtimeDescriptor = RuntimeAbiCatalog
        .abi(RuntimeCallId.HELP_FEEDBACK_RUNTIME_OPEN_GITHUB_ISSUES)
        .reference

    @Test
    fun `stock help listener gets a guarded cid seven redirect with exact instructions and branches`() {
        val method = buildStockListener()
        val stockCount = checkNotNull(method.implementation).instructions.size

        method.applyHelpFeedbackRedirect()

        val impl = checkNotNull(method.implementation)
        val instructions = impl.instructions.toList()
        assertEquals(52, impl.registerCount)
        assertEquals(13 + stockCount, instructions.size)
        assertEquals(1, instructions.count { it.isMethodReference(runtimeDescriptor) })

        val stockEntryAddr = instructions[13].location.codeAddress

        // 0: move-object/from16 v0, p0 (p0 == v50)
        assertTrue(instructions[0].isOpcode("MOVE_OBJECT_FROM16"))
        assertEquals(0, (instructions[0] as TwoRegisterInstruction).registerA)
        assertEquals(50, (instructions[0] as TwoRegisterInstruction).registerB)

        // 1: iget v1, v0, Lfbx;->$cid:I
        assertTrue(instructions[1].isOpcode("IGET"))
        assertTrue(instructions[1].isFieldReference("Lfbx;->\$cid:I"))
        assertEquals(1, (instructions[1] as TwoRegisterInstruction).registerA)
        assertEquals(0, (instructions[1] as TwoRegisterInstruction).registerB)

        // 2: const/4 v2, 0x7
        assertTrue(instructions[2].isLiteralWrite(2, 7L))

        // 3: if-ne v1, v2, :rambler_help_feedback_stock -> instructions[13]
        assertTrue(instructions[3].isOpcode("IF_NE"))
        assertEquals(1, (instructions[3] as TwoRegisterInstruction).registerA)
        assertEquals(2, (instructions[3] as TwoRegisterInstruction).registerB)
        assertEquals(
            stockEntryAddr,
            (instructions[3] as BuilderOffsetInstruction).target.location.codeAddress,
        )

        // 4: iget-object v0, v0, Lfbx;->a:Ljava/lang/Object;
        assertTrue(instructions[4].isOpcode("IGET_OBJECT"))
        assertTrue(instructions[4].isFieldReference("Lfbx;->a:Ljava/lang/Object;"))
        assertEquals(0, (instructions[4] as TwoRegisterInstruction).registerA)
        assertEquals(0, (instructions[4] as TwoRegisterInstruction).registerB)

        // 5: instance-of v1, v0, Lad;
        assertTrue(instructions[5].isOpcode("INSTANCE_OF"))
        assertEquals("Lad;", (instructions[5] as ReferenceInstruction).reference.toString())
        assertEquals(1, (instructions[5] as TwoRegisterInstruction).registerA)
        assertEquals(0, (instructions[5] as TwoRegisterInstruction).registerB)

        // 6: if-eqz v1, :rambler_help_feedback_stock -> instructions[13]
        assertTrue(instructions[6].isOpcode("IF_EQZ"))
        assertEquals(1, (instructions[6] as OneRegisterInstruction).registerA)
        assertEquals(
            stockEntryAddr,
            (instructions[6] as BuilderOffsetInstruction).target.location.codeAddress,
        )

        // 7: check-cast v0, Lad;
        assertTrue(instructions[7].isOpcode("CHECK_CAST"))
        assertEquals("Lad;", (instructions[7] as ReferenceInstruction).reference.toString())
        assertEquals(0, (instructions[7] as OneRegisterInstruction).registerA)

        // 8: invoke-virtual {v0}, Lad;->x()Landroid/content/Context;
        assertTrue(instructions[8].isInvoke("INVOKE_VIRTUAL", "Lad;->x()Landroid/content/Context;", 0))

        // 9: move-result-object v0
        assertTrue(instructions[9].isOpcode("MOVE_RESULT_OBJECT"))
        assertEquals(0, (instructions[9] as OneRegisterInstruction).registerA)

        // 10: invoke-static {v0}, openGitHubIssues(Context)V
        assertTrue(instructions[10].isInvoke("INVOKE_STATIC", runtimeDescriptor, 0))

        // 11: const/4 v0, 0x1
        assertTrue(instructions[11].isLiteralWrite(0, 1L))

        // 12: return v0
        assertTrue(instructions[12].isOpcode("RETURN"))
        assertEquals(0, (instructions[12] as OneRegisterInstruction).registerA)
    }

    @Test
    fun `reapplying the transformation is idempotent`() {
        val method = buildStockListener()

        method.applyHelpFeedbackRedirect()
        val once = checkNotNull(method.implementation).instructions.toList()
        method.applyHelpFeedbackRedirect()
        val twice = checkNotNull(method.implementation).instructions.toList()

        assertEquals(once.size, twice.size)
        assertEquals(
            once.map { instruction -> instruction.semanticShape() },
            twice.map { instruction -> instruction.semanticShape() },
        )
        assertEquals(1, twice.count { it.isMethodReference(runtimeDescriptor) })
    }

    @Test
    fun `unexpected register count is refused`() {
        val method = buildStockListener(registerCount = 51)

        assertThrows(IllegalStateException::class.java) { method.applyHelpFeedbackRedirect() }
    }

    @Test
    fun `try blocks in stock method are refused`() {
        val method = buildStockListener()
        val impl = checkNotNull(method.implementation)
        impl.addCatch(
            "Ljava/lang/Exception;",
            impl.newLabelForIndex(0),
            impl.newLabelForIndex(2),
            impl.newLabelForIndex(3),
        )

        assertThrows(IllegalStateException::class.java) { method.applyHelpFeedbackRedirect() }
    }

    @Test
    fun `missing cid dispatch is refused`() {
        val method = ImmutableMethod(
            "Lfbx;",
            "b",
            listenerParameters(),
            "Z",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(52),
        ).toMutable()
        method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")

        assertThrows(IllegalStateException::class.java) { method.applyHelpFeedbackRedirect() }
    }

    @Test
    fun `duplicate delegate is refused instead of patched`() {
        val method = buildStockListener()
        method.addInstructions(
            1,
            """
                invoke-static {v0}, $runtimeDescriptor
                invoke-static {v0}, $runtimeDescriptor
            """.trimIndent(),
        )

        assertThrows(IllegalStateException::class.java) { method.applyHelpFeedbackRedirect() }
    }

    @Test
    fun `wrong target signatures are refused`() {
        val wrongName = ImmutableMethod(
            "Lfbx;",
            "other",
            listenerParameters(),
            "Z",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(52),
        ).toMutable().apply { addInstructions(0, "const/4 v0, 0x0\nreturn v0") }
        assertThrows(IllegalStateException::class.java) { wrongName.applyHelpFeedbackRedirect() }

        val wrongParam = ImmutableMethod(
            "Lfbx;",
            "b",
            listOf(
                ImmutableMethodParameter(
                    "Ljava/lang/Object;",
                    emptySet<ImmutableAnnotation>(),
                    null,
                ),
            ),
            "Z",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(52),
        ).toMutable().apply { addInstructions(0, "const/4 v0, 0x0\nreturn v0") }
        assertThrows(IllegalStateException::class.java) { wrongParam.applyHelpFeedbackRedirect() }

        val wrongReturn = ImmutableMethod(
            "Lfbx;",
            "b",
            listenerParameters(),
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(52),
        ).toMutable().apply { addInstructions(0, "return-void") }
        assertThrows(IllegalStateException::class.java) { wrongReturn.applyHelpFeedbackRedirect() }
    }

    @Test
    fun `misdirected IF_NE branch target is refused`() {
        val method = buildStockListener()
        val stockBody = checkNotNull(method.implementation).instructions.toList()
        val misdirectedTarget = stockBody[1] // second stock instruction, not stock entry
        val stockEntry = stockBody[0]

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
            ExternalLabel("wrong_stock", misdirectedTarget),
            ExternalLabel("right_stock", stockEntry),
        )

        assertThrows(IllegalStateException::class.java) { method.applyHelpFeedbackRedirect() }
    }

    @Test
    fun `truncated patched sequence without trailing stock body is refused`() {
        val method = buildStockListener()
        method.applyHelpFeedbackRedirect()
        val total = checkNotNull(method.implementation).instructions.size
        // Strip the stock body so only the 13 injected instructions remain
        method.removeInstructions(13, total - 13)

        assertThrows(IllegalStateException::class.java) { method.applyHelpFeedbackRedirect() }
    }

    private fun listenerParameters() = listOf(
        ImmutableMethodParameter(
            "Landroidx/preference/Preference;",
            emptySet<ImmutableAnnotation>(),
            null,
        ),
    )

    private fun buildStockListener(registerCount: Int = 52): MutableMethod {
        val method = ImmutableMethod(
            "Lfbx;",
            "b",
            listenerParameters(),
            "Z",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(registerCount),
        ).toMutable()
        method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget v1, v0, Lfbx;->${'$'}cid:I
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        return method
    }
}
