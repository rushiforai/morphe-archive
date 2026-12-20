package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardEmojiFastAccessRowAllAppsPatchTest {
    private val extensionType = "Ljkw;"
    private val whitelistDescriptor = "Lobk;->w(Lrbd;Landroid/view/inputmethod/EditorInfo;)Z"
    private val privateFinal = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value
    private val runtimeDescriptor = RuntimeAbiCatalog.abi(RuntimeCallId.EMOJI_FAST_ACCESS_ROW_RUNTIME_WHITELIST_OR_ALL_APPS).reference

    @Test
    fun `stock whitelist verdict is widened by the runtime delegate`() {
        val method = buildStockActivationMethod()
        method.applyAllAppsActivation()
        val insns = method.insnsList()
        assertEquals(1, insns.count { it.isMethodReference(runtimeDescriptor) })
        val dIdx = insns.indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        assertEquals("Lhcp;->A()Landroid/content/Context;", (insns[dIdx - 2] as ReferenceInstruction).reference.toString())
        assertEquals("MOVE_RESULT_OBJECT", insns[dIdx - 1].opcode.name.uppercase().replace('-', '_'))
        assertEquals(0, (insns[dIdx - 1] as OneRegisterInstruction).registerA)
        assertEquals("MOVE_RESULT", insns[dIdx + 1].opcode.name.uppercase().replace('-', '_'))
        assertEquals(2, (insns[dIdx + 1] as OneRegisterInstruction).registerA)
        assertEquals(1, insns.count { it.isMethodReference(whitelistDescriptor) })
    }

    @Test
    fun `reapplying the transformation is idempotent`() {
        val method = buildStockActivationMethod()
        method.applyAllAppsActivation()
        val once = method.insnsList()
        method.applyAllAppsActivation()
        val twice = method.insnsList()
        assertEquals(once.size, twice.size)
        assertEquals(once.map { it.semanticShape() }, twice.map { it.semanticShape() })
        assertEquals(1, twice.count { it.isMethodReference(runtimeDescriptor) })
    }

    @Test
    fun `register count at upper 4-bit boundary sixteen succeeds`() {
        val method = buildStockActivationMethod(16)
        method.applyAllAppsActivation()
        val insns = method.insnsList()
        val dIdx = insns.indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        assertTrue(insns[dIdx - 2].isInvoke("INVOKE_VIRTUAL", "Lhcp;->A()Landroid/content/Context;", 12))
        assertTrue(insns[dIdx].isInvoke("INVOKE_STATIC", runtimeDescriptor, 13, 0))
    }

    @Test
    fun `register count at or below parameter words is refused`() {
        assertThrows(IllegalStateException::class.java) { buildStockActivationMethod(4).applyAllAppsActivation() }
    }

    @Test
    fun `register count above sixteen is refused`() {
        assertThrows(IllegalStateException::class.java) { buildStockActivationMethod(17).applyAllAppsActivation() }
    }

    @Test
    fun `try blocks are refused`() {
        val method = buildStockActivationMethod()
        val impl = checkNotNull(method.implementation)
        impl.addCatch("Ljava/lang/Exception;", impl.newLabelForIndex(0), impl.newLabelForIndex(3), impl.newLabelForIndex(4))
        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    @Test
    fun `wrong parameter types with arity three are refused`() {
        val method = testMethod(
            extensionType, "ai", listOf("Ljava/lang/Object;", "Lqch;", "Landroid/view/inputmethod/EditorInfo;"), "Z", privateFinal, 5,
            "iget-object p1, p0, $extensionType->s:Lrbd;\ninvoke-static {p1, p3}, $whitelistDescriptor\nmove-result p1\nreturn p1",
        )
        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    @Test
    fun `malformed completed state is refused on reapply`() {
        val badVerdict = buildStockActivationMethod().apply { applyAllAppsActivation(); replaceInstruction(2, "move-result v0") }
        assertThrows(IllegalStateException::class.java) { badVerdict.applyAllAppsActivation() }

        val badCtx = buildStockActivationMethod().apply { applyAllAppsActivation(); replaceInstruction(3, "invoke-virtual {v0}, Lhcp;->A()Landroid/content/Context;") }
        assertThrows(IllegalStateException::class.java) { badCtx.applyAllAppsActivation() }

        val badRegs = buildStockActivationMethod().apply { applyAllAppsActivation(); replaceInstruction(5, "invoke-static {v0, v0}, $runtimeDescriptor") }
        assertThrows(IllegalStateException::class.java) { badRegs.applyAllAppsActivation() }
    }

    @Test
    fun `duplicate delegate is refused instead of patched`() {
        val method = buildStockActivationMethod()
        method.addInstructions(3, "invoke-static {p1, v0}, $runtimeDescriptor\nmove-result p1\ninvoke-static {p1, v0}, $runtimeDescriptor\nmove-result p1")
        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    @Test
    fun `missing whitelist check is refused`() {
        val method = testMethod(extensionType, "ai", activationParams(), "Z", privateFinal, 5, "const/4 p1, 0x1\nreturn p1")
        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    @Test
    fun `non-target method is refused`() {
        val method = testMethod(extensionType, "ah", emptyList(), "Z", privateFinal, 4, "const/4 p0, 0x0\nreturn p0")
        assertThrows(IllegalStateException::class.java) { method.applyAllAppsActivation() }
    }

    private fun activationParams() = listOf("Lpev;", "Lqch;", "Landroid/view/inputmethod/EditorInfo;")

    private fun buildStockActivationMethod(registerCount: Int = 5): MutableMethod {
        val body = if (registerCount <= 16) """
            iget-object p1, p0, $extensionType->s:Lrbd;
            invoke-static {p1, p3}, $whitelistDescriptor
            move-result p1
            if-nez p1, :cond_63
            const/4 p0, 0x0
            return p0
            :cond_63
            const/4 p0, 0x1
            return p0
        """ else """
            move-object/from16 v0, p0
            iget-object v1, v0, $extensionType->s:Lrbd;
            move-object/from16 v2, p3
            invoke-static {v1, v2}, $whitelistDescriptor
            move-result v1
            return v1
        """
        return testMethod(extensionType, "ai", activationParams(), "Z", privateFinal, registerCount, body)
    }
}
