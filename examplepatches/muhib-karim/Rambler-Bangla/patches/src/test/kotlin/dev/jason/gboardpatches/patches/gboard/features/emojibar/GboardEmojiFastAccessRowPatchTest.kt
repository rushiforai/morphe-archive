package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardEmojiFastAccessRowPatchTest {
    private val peerType = "Ljlh;"
    private val controllerType = "Ljlc;"
    private val keyboardViewType = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
    private val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
    private val runtimeDescriptor = RuntimeAbiCatalog.abi(RuntimeCallId.EMOJI_FAST_ACCESS_ROW_RUNTIME_CLOSE_UNLESS_KEYBOARD_VISIBLE).reference

    @Test
    fun `stock close is replaced by the guarded runtime collapse`() {
        val method = buildStockCloseMethod()
        method.applyStableRowClose()
        val insns = method.insnsList()
        assertEquals(1, insns.count { it.isMethodReference(runtimeDescriptor) })
        assertTrue(insns.none { (it as? ReferenceInstruction)?.reference?.toString() == "$controllerType->close()V" })
        val dIdx = insns.indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        assertTrue(insns[dIdx].isInvoke("INVOKE_STATIC", runtimeDescriptor, 0, 1))
        val viewRead = insns[dIdx - 1]
        assertTrue(viewRead.isOpcode("IGET_OBJECT"))
        assertEquals("$peerType->r:$keyboardViewType", (viewRead as? ReferenceInstruction)?.reference?.toString())
        assertEquals(1, (viewRead as TwoRegisterInstruction).registerA)
        assertEquals(2, viewRead.registerB)
        assertTrue("Expected const/4 v1, 0x0 after delegate", insns[dIdx + 1].isLiteralWrite(1, 0L))
        assertEquals(3, checkNotNull(method.implementation).registerCount)
    }

    @Test
    fun `stock field reset and pending loader teardown survive the patch`() {
        val method = buildStockCloseMethod()
        method.applyStableRowClose()
        val insns = method.insnsList()
        assertTrue("row controller field reset was dropped", insns.any { (it as? ReferenceInstruction)?.reference?.toString() == "$peerType->i:$controllerType" && it.opcode.name.startsWith("iput") })
        assertTrue("pending loader cancel was dropped", insns.any { (it as? ReferenceInstruction)?.reference?.toString() == "$peerType->v:Loot;" })
        assertEquals("RETURN_VOID", insns.last().opcode.name.uppercase().replace('-', '_'))
        assertEquals(11, insns.size)
    }

    @Test
    fun `reapplying the transformation is idempotent`() {
        val method = buildStockCloseMethod()
        method.applyStableRowClose()
        val once = method.insnsList()
        method.applyStableRowClose()
        val twice = method.insnsList()
        assertEquals(once.size, twice.size)
        assertEquals(once.map { it.semanticShape() }, twice.map { it.semanticShape() })
        assertEquals(1, twice.count { it.isMethodReference(runtimeDescriptor) })
    }

    @Test
    fun `branch targeting stock close stays attached to replaced delegate`() {
        val method = testMethod(
            peerType, "h", emptyList(), "V", publicFinal, 3,
            """
                const/4 v1, 0x0
                iget-object v0, p0, $peerType->i:$controllerType
                if-nez v0, :do_close
                goto :cond_d
                :do_close
                invoke-virtual {v0}, $controllerType->close()V
                iput-object v1, p0, $peerType->i:$controllerType
                :cond_d
                iget-object v0, p0, $peerType->v:Loot;
                invoke-static {v0}, Lopg;->f(Ljava/util/concurrent/Future;)V
                iput-object v1, p0, $peerType->v:Loot;
                return-void
            """,
        )
        method.applyStableRowClose()
        val insns = method.insnsList()
        val dIdx = insns.indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        assertEquals((insns[dIdx - 1] as BuilderInstruction).location.codeAddress, (insns[2] as BuilderOffsetInstruction).target.location.codeAddress)
    }

    @Test
    fun `non-zero v1 literal in stock or patched body is refused`() {
        val stockNonZero = buildStockCloseMethod().apply { replaceInstruction(0, "const/4 v1, 0x1") }
        assertThrows(IllegalStateException::class.java) { stockNonZero.applyStableRowClose() }

        val patchedNonZero = buildStockCloseMethod().apply {
            applyStableRowClose()
            val dIdx = insnsList().indexOfFirst { it.isMethodReference(runtimeDescriptor) }
            replaceInstruction(dIdx + 1, "const/4 v1, 0x1")
        }
        assertThrows(IllegalStateException::class.java) { patchedNonZero.applyStableRowClose() }
    }

    @Test
    fun `try blocks in stock method are refused`() {
        val method = buildStockCloseMethod()
        val impl = checkNotNull(method.implementation)
        impl.addCatch("Ljava/lang/Exception;", impl.newLabelForIndex(0), impl.newLabelForIndex(4), impl.newLabelForIndex(5))
        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `missing immediate controller field write is refused`() {
        val method = testMethod(
            peerType, "h", emptyList(), "V", publicFinal, 3,
            """
                const/4 v1, 0x0
                iget-object v0, p0, $peerType->i:$controllerType
                if-eqz v0, :cond_d
                invoke-virtual {v0}, $controllerType->close()V
                :cond_d
                iget-object v0, p0, $peerType->v:Loot;
                invoke-static {v0}, Lopg;->f(Ljava/util/concurrent/Future;)V
                iput-object v1, p0, $peerType->v:Loot;
                return-void
            """,
        )
        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `duplicate runtime delegate is refused`() {
        val method = buildStockCloseMethod().apply {
            applyStableRowClose()
            val dIdx = insnsList().indexOfFirst { it.isMethodReference(runtimeDescriptor) }
            addInstructions(dIdx + 1, "invoke-static {v0, v1}, $runtimeDescriptor")
        }
        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `double stock close is refused instead of patched`() {
        val method = buildStockCloseMethod().apply { addInstructions(2, "invoke-virtual {v0}, $controllerType->close()V") }
        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `unexpected register count is refused`() {
        assertThrows(IllegalStateException::class.java) { buildStockCloseMethod(4).applyStableRowClose() }
    }

    @Test
    fun `non-target method is refused`() {
        assertThrows(IllegalStateException::class.java) { testMethod(peerType, "e", emptyList(), "V", publicFinal, 3, "return-void").applyStableRowClose() }
    }

    private fun buildStockCloseMethod(registerCount: Int = 3): MutableMethod = testMethod(
        peerType, "h", emptyList(), "V", publicFinal, registerCount,
        """
            const/4 v1, 0x0
            iget-object v0, p0, $peerType->i:$controllerType
            if-eqz v0, :cond_d
            invoke-virtual {v0}, $controllerType->close()V
            iput-object v1, p0, $peerType->i:$controllerType
            :cond_d
            iget-object v0, p0, $peerType->v:Loot;
            invoke-static {v0}, Lopg;->f(Ljava/util/concurrent/Future;)V
            iput-object v1, p0, $peerType->v:Loot;
            return-void
        """,
    )
}
