package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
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

class GboardEmojiFastAccessRowPatchTest {
    private val peerType = "Ljlh;"
    private val controllerType = "Ljlc;"
    private val keyboardViewType =
        "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
    private val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
    private val runtimeDescriptor = RuntimeAbiCatalog
        .abi(RuntimeCallId.EMOJI_FAST_ACCESS_ROW_RUNTIME_CLOSE_UNLESS_KEYBOARD_VISIBLE)
        .reference

    @Test
    fun `stock close is replaced by the guarded runtime collapse`() {
        val method = buildStockCloseMethod()

        method.applyStableRowClose()

        val instructions = checkNotNull(method.implementation).instructions.toList()
        assertEquals(1, instructions.count { it.isMethodReference(runtimeDescriptor) })
        assertTrue(
            instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                    "$controllerType->close()V"
            },
        )
        val delegateIndex = instructions.indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        assertTrue(instructions[delegateIndex].isInvoke("INVOKE_STATIC", runtimeDescriptor, 0, 1))
        val viewRead = instructions[delegateIndex - 1]
        assertTrue(viewRead.isOpcode("IGET_OBJECT"))
        assertEquals(
            "$peerType->r:$keyboardViewType",
            (viewRead as? ReferenceInstruction)?.reference?.toString(),
        )
        assertEquals(1, (viewRead as TwoRegisterInstruction).registerA)
        assertEquals(2, viewRead.registerB)
        assertTrue(
            "Expected const/4 v1, 0x0 after delegate",
            instructions[delegateIndex + 1].isLiteralWrite(1, 0L),
        )
        assertEquals(3, checkNotNull(method.implementation).registerCount)
    }

    @Test
    fun `stock field reset and pending loader teardown survive the patch`() {
        val method = buildStockCloseMethod()

        method.applyStableRowClose()

        val instructions = checkNotNull(method.implementation).instructions.toList()
        assertTrue(
            "row controller field reset was dropped",
            instructions.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString() ==
                    "$peerType->i:$controllerType" &&
                    instruction.opcode.name.startsWith("iput")
            },
        )
        assertTrue(
            "pending loader cancel was dropped",
            instructions.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString() ==
                    "$peerType->v:Loot;"
            },
        )
        assertEquals("RETURN_VOID", instructions.last().opcode.name.uppercase().replace('-', '_'))
        assertEquals(11, instructions.size)
    }

    @Test
    fun `reapplying the transformation is idempotent`() {
        val method = buildStockCloseMethod()

        method.applyStableRowClose()
        val once = checkNotNull(method.implementation).instructions.toList()
        method.applyStableRowClose()
        val twice = checkNotNull(method.implementation).instructions.toList()

        assertEquals(once.size, twice.size)
        assertEquals(
            once.map { instruction -> instruction.semanticShape() },
            twice.map { instruction -> instruction.semanticShape() },
        )
        assertEquals(1, twice.count { it.isMethodReference(runtimeDescriptor) })
    }

    @Test
    fun `branch targeting stock close stays attached to replaced delegate`() {
        val method = ImmutableMethod(
            peerType,
            "h",
            emptyList(),
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(3),
        ).toMutable()
        method.addInstructions(
            0,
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
            """.trimIndent(),
        )

        method.applyStableRowClose()

        val instructions = checkNotNull(method.implementation).instructions.toList()
        val branch = instructions[2] as BuilderOffsetInstruction
        val delegateIndex = instructions.indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        assertEquals(
            instructions[delegateIndex - 1].location.codeAddress,
            branch.target.location.codeAddress,
        )
    }

    @Test
    fun `non-zero v1 literal in stock or patched body is refused`() {
        val stockNonZero = buildStockCloseMethod()
        stockNonZero.replaceInstruction(0, "const/4 v1, 0x1")
        assertThrows(IllegalStateException::class.java) { stockNonZero.applyStableRowClose() }

        val patchedNonZero = buildStockCloseMethod()
        patchedNonZero.applyStableRowClose()
        val delegateIndex = checkNotNull(patchedNonZero.implementation).instructions
            .indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        patchedNonZero.replaceInstruction(delegateIndex + 1, "const/4 v1, 0x1")
        assertThrows(IllegalStateException::class.java) { patchedNonZero.applyStableRowClose() }
    }

    @Test
    fun `try blocks in stock method are refused`() {
        val method = buildStockCloseMethod()
        val impl = checkNotNull(method.implementation)
        impl.addCatch(
            "Ljava/lang/Exception;",
            impl.newLabelForIndex(0),
            impl.newLabelForIndex(4),
            impl.newLabelForIndex(5),
        )

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `missing immediate controller field write is refused`() {
        val method = ImmutableMethod(
            peerType,
            "h",
            emptyList(),
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(3),
        ).toMutable()
        method.addInstructions(
            0,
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
            """.trimIndent(),
        )

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `duplicate runtime delegate is refused`() {
        val method = buildStockCloseMethod()
        method.applyStableRowClose()
        val delegateIndex = checkNotNull(method.implementation).instructions
            .indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        method.addInstructions(
            delegateIndex + 1,
            "invoke-static {v0, v1}, $runtimeDescriptor",
        )

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `double stock close is refused instead of patched`() {
        val method = buildStockCloseMethod()
        method.addInstructions(
            2,
            """
                invoke-virtual {v0}, $controllerType->close()V
            """.trimIndent(),
        )

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `unexpected register count is refused`() {
        val method = buildStockCloseMethod(registerCount = 4)

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `non-target method is refused`() {
        val method = ImmutableMethod(
            peerType,
            "e",
            emptyList(),
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(3),
        ).toMutable()
        method.addInstructions(0, "return-void")

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    private fun buildStockCloseMethod(registerCount: Int = 3): MutableMethod {
        val method = ImmutableMethod(
            peerType,
            "h",
            emptyList(),
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(registerCount),
        ).toMutable()
        method.addInstructions(
            0,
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
            """.trimIndent(),
        )
        return method
    }
}
