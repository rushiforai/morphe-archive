package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import dev.jason.gboardpatches.patches.gboard.shared.isInvoke
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.gboard.shared.semanticShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardEmojiFastAccessRowAllAppsPatchTest {
    private val extensionType = "Ljkw;"
    private val whitelistDescriptor = "Lobk;->w(Lrbd;Landroid/view/inputmethod/EditorInfo;)Z"
    private val privateFinal = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value
    private val runtimeDescriptor = RuntimeAbiCatalog
        .abi(RuntimeCallId.EMOJI_FAST_ACCESS_ROW_RUNTIME_WHITELIST_OR_ALL_APPS)
        .reference

    @Test
    fun `stock whitelist verdict is widened by the runtime delegate`() {
        val method = buildStockActivationMethod()

        method.applyAllAppsActivation()

        val instructions = checkNotNull(method.implementation).instructions.toList()
        assertEquals(1, instructions.count { it.isMethodReference(runtimeDescriptor) })
        val delegateIndex = instructions.indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        assertEquals(
            "Lhcp;->A()Landroid/content/Context;",
            (instructions[delegateIndex - 2] as ReferenceInstruction).reference.toString(),
        )
        assertEquals("MOVE_RESULT_OBJECT", instructions[delegateIndex - 1].normalizedOpcode())
        assertEquals(
            0,
            (instructions[delegateIndex - 1] as OneRegisterInstruction).registerA,
        )
        assertEquals("MOVE_RESULT", instructions[delegateIndex + 1].normalizedOpcode())
        assertEquals(
            2,
            (instructions[delegateIndex + 1] as OneRegisterInstruction).registerA,
        )
        assertEquals(1, instructions.count { it.isMethodReference(whitelistDescriptor) })
    }

    @Test
    fun `reapplying the transformation is idempotent`() {
        val method = buildStockActivationMethod()

        method.applyAllAppsActivation()
        val once = checkNotNull(method.implementation).instructions.toList()
        method.applyAllAppsActivation()
        val twice = checkNotNull(method.implementation).instructions.toList()

        assertEquals(once.size, twice.size)
        assertEquals(
            once.map { instruction -> instruction.semanticShape() },
            twice.map { instruction -> instruction.semanticShape() },
        )
        assertEquals(1, twice.count { it.isMethodReference(runtimeDescriptor) })
    }

    @Test
    fun `register count at upper 4-bit boundary sixteen succeeds`() {
        val method = buildStockActivationMethod(registerCount = 16)

        method.applyAllAppsActivation()

        val instructions = checkNotNull(method.implementation).instructions.toList()
        val delegateIndex = instructions.indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        assertTrue(
            instructions[delegateIndex - 2].isInvoke(
                "INVOKE_VIRTUAL",
                "Lhcp;->A()Landroid/content/Context;",
                12,
            ),
        )
        assertTrue(
            instructions[delegateIndex].isInvoke(
                "INVOKE_STATIC",
                runtimeDescriptor,
                13,
                0,
            ),
        )
    }

    @Test
    fun `register count at or below parameter words is refused`() {
        val method = buildStockActivationMethod(registerCount = 4)

        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    @Test
    fun `register count above sixteen is refused`() {
        val method = buildStockActivationMethod(registerCount = 17)

        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    @Test
    fun `try blocks are refused`() {
        val method = buildStockActivationMethod()
        val impl = checkNotNull(method.implementation)
        impl.addCatch(
            "Ljava/lang/Exception;",
            impl.newLabelForIndex(0),
            impl.newLabelForIndex(3),
            impl.newLabelForIndex(4),
        )

        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    @Test
    fun `wrong parameter types with arity three are refused`() {
        val method = ImmutableMethod(
            extensionType,
            "ai",
            listOf(
                ImmutableMethodParameter("Ljava/lang/Object;", emptySet<ImmutableAnnotation>(), null),
                ImmutableMethodParameter("Lqch;", emptySet<ImmutableAnnotation>(), null),
                ImmutableMethodParameter(
                    "Landroid/view/inputmethod/EditorInfo;",
                    emptySet<ImmutableAnnotation>(),
                    null,
                ),
            ),
            "Z",
            privateFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(5),
        ).toMutable()
        method.addInstructions(
            0,
            """
                iget-object p1, p0, $extensionType->s:Lrbd;
                invoke-static {p1, p3}, $whitelistDescriptor
                move-result p1
                return p1
            """.trimIndent(),
        )

        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    @Test
    fun `malformed completed state is refused on reapply`() {
        // Wrong verdict register on move-result at verdictIndex
        val badVerdict = buildStockActivationMethod()
        badVerdict.applyAllAppsActivation()
        badVerdict.replaceInstruction(2, "move-result v0")
        assertThrows(IllegalStateException::class.java) { badVerdict.applyAllAppsActivation() }

        // Wrong invoke receiver register on context lookup
        val badContextReceiver = buildStockActivationMethod()
        badContextReceiver.applyAllAppsActivation()
        badContextReceiver.replaceInstruction(
            3,
            "invoke-virtual {v0}, Lhcp;->A()Landroid/content/Context;",
        )
        assertThrows(IllegalStateException::class.java) {
            badContextReceiver.applyAllAppsActivation()
        }

        // Wrong invoke registers on runtime delegate
        val badDelegateRegs = buildStockActivationMethod()
        badDelegateRegs.applyAllAppsActivation()
        badDelegateRegs.replaceInstruction(5, "invoke-static {v0, v0}, $runtimeDescriptor")
        assertThrows(IllegalStateException::class.java) {
            badDelegateRegs.applyAllAppsActivation()
        }
    }

    @Test
    fun `duplicate delegate is refused instead of patched`() {
        val method = buildStockActivationMethod()
        method.addInstructions(
            3,
            """
                invoke-static {p1, v0}, $runtimeDescriptor
                move-result p1
                invoke-static {p1, v0}, $runtimeDescriptor
                move-result p1
            """.trimIndent(),
        )

        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    @Test
    fun `missing whitelist check is refused`() {
        val method = ImmutableMethod(
            extensionType,
            "ai",
            activationParameters(),
            "Z",
            privateFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(5),
        ).toMutable()
        method.addInstructions(
            0,
            """
                const/4 p1, 0x1
                return p1
            """.trimIndent(),
        )

        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    @Test
    fun `non-target method is refused`() {
        val method = ImmutableMethod(
            extensionType,
            "ah",
            emptyList(),
            "Z",
            privateFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(4),
        ).toMutable()
        method.addInstructions(0, "const/4 p0, 0x0\nreturn p0")

        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    private fun activationParameters() = listOf(
        ImmutableMethodParameter("Lpev;", emptySet<ImmutableAnnotation>(), null),
        ImmutableMethodParameter("Lqch;", emptySet<ImmutableAnnotation>(), null),
        ImmutableMethodParameter(
            "Landroid/view/inputmethod/EditorInfo;",
            emptySet<ImmutableAnnotation>(),
            null,
        ),
    )

    private fun Instruction.normalizedOpcode(): String =
        opcode.name.uppercase().replace('-', '_')

    private fun buildStockActivationMethod(registerCount: Int = 5): MutableMethod {
        val method = ImmutableMethod(
            extensionType,
            "ai",
            activationParameters(),
            "Z",
            privateFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(registerCount),
        ).toMutable()
        val stockBody = if (registerCount <= 16) {
            """
                iget-object p1, p0, $extensionType->s:Lrbd;
                invoke-static {p1, p3}, $whitelistDescriptor
                move-result p1
                if-nez p1, :cond_63
                const/4 p0, 0x0
                return p0
                :cond_63
                const/4 p0, 0x1
                return p0
            """.trimIndent()
        } else {
            """
                move-object/from16 v0, p0
                iget-object v1, v0, $extensionType->s:Lrbd;
                move-object/from16 v2, p3
                invoke-static {v1, v2}, $whitelistDescriptor
                move-result v1
                return v1
            """.trimIndent()
        }
        method.addInstructions(0, stockBody)
        return method
    }
}
