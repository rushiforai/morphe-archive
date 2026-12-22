package app.hushmessenger.patches.controls

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction12x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction23x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BytecodeAnalysisTest {
    private val field = ImmutableFieldReference("LX/A;", "a", "Ljava/lang/Object;")
    private val method = ImmutableMethodReference("LX/A;", "b", listOf("J", "I"), "V")

    /** The registers v0 to v12 this instruction writes, by asking each one, and the same list as writtenRegisters gives. */
    private fun Instruction.written() =
        (0..12).filter { writesRegister(it) }.also { assertEquals(it, writtenRegisters(), "$opcode") }

    @Test fun aWideWriteTakesTheRegisterAfterItsOwnToo() {
        // The opcodes whose names don't say wide: a check that looked for WIDE in the name missed these.
        assertEquals(listOf(4, 5), ImmutableInstruction23x(Opcode.ADD_LONG, 4, 6, 8).written())
        assertEquals(listOf(6, 7), ImmutableInstruction12x(Opcode.INT_TO_LONG, 6, 1).written())
        assertEquals(listOf(2, 3), ImmutableInstruction12x(Opcode.LONG_TO_DOUBLE, 2, 0).written())
        assertEquals(listOf(2, 3), ImmutableInstruction12x(Opcode.MOVE_WIDE, 2, 0).written())
        assertEquals(listOf(8, 9), ImmutableInstruction11x(Opcode.MOVE_RESULT_WIDE, 8).written())
    }

    @Test fun aNarrowWriteTakesOnlyItsOwnRegister() {
        assertEquals(listOf(5), ImmutableInstruction11n(Opcode.CONST_4, 5, 1).written())
        assertEquals(listOf(1), ImmutableInstruction12x(Opcode.LONG_TO_INT, 1, 2).written())
        assertEquals(listOf(3), ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3).written())
    }

    @Test fun anInstructionThatOnlyReadsItsFirstRegisterWritesNothing() {
        // registerA is the value an iput stores and the one a branch tests: a read, never a write.
        assertEquals(emptyList(), ImmutableInstruction22c(Opcode.IPUT_OBJECT, 3, 0, field).written())
        assertEquals(emptyList(), ImmutableInstruction22c(Opcode.IPUT_WIDE, 3, 0, field).written())
        assertEquals(emptyList(), ImmutableInstruction21t(Opcode.IF_EQZ, 3, 4).written())
        assertEquals(emptyList(), ImmutableInstruction11x(Opcode.RETURN_WIDE, 4).written())
        assertFalse(ImmutableInstruction11x(Opcode.THROW, 2).writesRegister(2))
    }

    @Test fun anInvokesArgumentsAreItsRegistersInOrderAndNothingElseHasAny() {
        assertEquals(listOf(1, 2, 3), ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 1, 2, 3, 0, 0, method).invokeArgs())
        assertEquals(listOf(10, 11, 12, 13), ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, 10, 4, method).invokeArgs())
        assertTrue(ImmutableInstruction23x(Opcode.ADD_LONG, 4, 6, 8).invokeArgs().isEmpty())
    }
}
