package app.morphe.util

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.ExceptionHandler
import com.android.tools.smali.dexlib2.iface.TryBlock
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutablePackedSwitchPayload
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableSwitchElement
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The one answer every patch asks before a plain insert: does anything other than falling through
 * reach this instruction, or does a try block start or end there.
 */
class JumpTargetTest {
    private val note = ImmutableMethodReference("Lcom/example/Log;", "note", listOf("Ljava/lang/Object;"), "V")
    private val risky = ImmutableMethodReference("Lcom/example/Io;", "risky", emptyList<String>(), "V")

    @Test
    fun `a switch arm lands on its case through the payload, not on the instruction after the switch`() {
        val method = switched()
        assertEquals(listOf(3, 5), method.instructionIndices().filter { method.isJumpTarget(it) })
        assertEquals(listOf(3, 5), method.instructionIndices().filter { method.isBranchTarget(it) })
        val flow = ControlFlow.of(method)
        assertTrue("the fall-through arm is only fallen into", flow.straight(1))
        assertFalse(flow.straight(3))
    }

    @Test
    fun `a handler start and both edges of its try count, the inside of the try does not`() {
        val method = guarded()
        assertEquals(listOf(1, 3, 4), method.instructionIndices().filter { method.isJumpTarget(it) })
        assertEquals("no branch lands anywhere", emptyList<Int>(), method.instructionIndices().filter { method.isBranchTarget(it) })
        val flow = ControlFlow.of(method)
        assertEquals(setOf(4), flow.handlerStarts)
        assertEquals(setOf(1, 3), flow.tryEdges)
        assertFalse("the handler is reached by a throw", flow.straight(4))
        assertTrue("a try edge is still only fallen into", flow.straight(3))
        assertTrue(flow.straight(5))
        assertFalse("nothing comes before the first instruction", flow.straight(0))
        assertFalse("there's no instruction past the end", flow.straight(7))
    }

    @Test
    fun `every instruction dexlib2 keeps a label on is a jump target, and no other`() {
        for (method in listOf(switched(), guarded())) {
            val code = method.implementation!!.instructions
            // A payload carries its own label for the switch that names it, and is never an insert point.
            val labeled = code.indices.filter { !it.isPayloadAt(code) && (code[it] as BuilderInstruction).location.labels.isNotEmpty() }
            assertEquals(labeled, code.indices.filter { !it.isPayloadAt(code) && method.isJumpTarget(it) })
        }
    }

    @Test
    fun `a plain insert at a handler start is skipped by the throw, which is why it counts`() {
        val method = method(
            registers = 3,
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, risky),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
            ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 0),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
            tryBlocks = listOf(ImmutableTryBlock(0, 3, listOf(ImmutableExceptionHandler("Ljava/lang/Exception;", 4)))),
        )
        assertTrue(method.isJumpTarget(2))
        method.addInstructions(2, "const/4 v1, 0x1")
        val handler = method.implementation!!.tryBlocks.single().exceptionHandlers.single().handlerCodeAddress
        val addresses = method.implementation!!.instructions.runningFold(0) { address, it -> address + it.codeUnits }
        assertEquals("the handler still starts at the move-exception, past the inserted const", 3, addresses.indexOf(handler))
    }

    @Test
    fun `a branch to the very next instruction still lands there`() {
        // 0: if-eqz v0, +2   (2 code units) lands on index 1, the instruction it would fall into
        // 1: return-void
        val method = method(
            registers = 1,
            ImmutableInstruction21t(Opcode.IF_EQZ, 0, 2),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        )
        assertTrue(method.isJumpTarget(1))
        assertTrue(method.isBranchTarget(1))
        assertFalse(ControlFlow.of(method).straight(1))
    }

    // Code units: packed-switch 3, then invoke 3 and return 1 three times, then the payload at 15.
    // Case 0 is at 7 (index 3), case 1 at 11 (index 5).
    private fun switched() = method(
        registers = 4,
        ImmutableInstruction31t(Opcode.PACKED_SWITCH, 0, 15),
        call(1), ImmutableInstruction10x(Opcode.RETURN_VOID),
        call(2), ImmutableInstruction10x(Opcode.RETURN_VOID),
        call(3), ImmutableInstruction10x(Opcode.RETURN_VOID),
        ImmutablePackedSwitchPayload(listOf(ImmutableSwitchElement(0, 7), ImmutableSwitchElement(1, 11))),
    )

    // 0: const/4 v1, 0         address 0
    // 1: invoke-static risky   address 1, the try starts here
    // 2: const/4 v2, 0         address 4, the last one the try covers
    // 3: return-void           address 5, right after the try
    // 4: move-exception v0     address 6, the handler
    // 5: invoke-static note    address 7
    // 6: return-void           address 10
    private fun guarded() = method(
        registers = 3,
        ImmutableInstruction11n(Opcode.CONST_4, 1, 0),
        ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, risky),
        ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
        ImmutableInstruction10x(Opcode.RETURN_VOID),
        ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 0),
        call(2),
        ImmutableInstruction10x(Opcode.RETURN_VOID),
        tryBlocks = listOf(ImmutableTryBlock(1, 4, listOf(ImmutableExceptionHandler("Ljava/lang/Exception;", 6)))),
    )

    private fun Int.isPayloadAt(code: List<Instruction>) = code[this].opcode.format.isPayloadFormat

    private fun call(register: Int) = ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, register, 0, 0, 0, 0, note)

    private fun method(
        registers: Int,
        vararg instructions: Instruction,
        tryBlocks: List<TryBlock<out ExceptionHandler>>? = null,
    ) = MutableMethod(ImmutableMethod(
        "Lcom/example/Host;", "run", emptyList(), "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
        ImmutableMethodImplementation(registers, instructions.toList(), tryBlocks, null),
    ))

    private fun MutableMethod.instructionIndices() = implementation!!.instructions.indices
}
