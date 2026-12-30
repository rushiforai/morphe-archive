import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getFreeRegisterProvider
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * What our patches rely on in morphe-patcher's findFreeRegister and getFreeRegisterProvider: a register that a catch
 * handler still reads is not free, although the normal path overwrites it. 2.3.0 ignored handlers and we had our own
 * check; 2.9.0 follows them (2026-12-22: 0 unsafe picks in six apps, judged by a separate path walk). These tests fail
 * if a patcher update loses that.
 */
class FreeRegistersTest {
    /** The registers morphe-patcher says code inserted at [index] must not overwrite. */
    private fun Method.liveRegistersAt(index: Int) = getFreeRegisterProvider(index, 1).getUsedAndUnAvailableRegisters()

    private val m = ImmutableMethodReference("Lprobe/X;", "m", emptyList(), "V")
    private val use = ImmutableMethodReference("Lprobe/X;", "use", listOf("I"), "V")

    //  0 const/4 v0, 1           @0
    //  1 invoke-static {}, m()V  @1   <- try [1, 4), catch-all -> @6
    //  2 const/4 v0, 2           @4   (normal path overwrites v0 before any read)
    //  3 return-void             @5
    //  4 move-exception v1       @6
    //  5 invoke-static {v0}, use @7   (the handler reads v0)
    //  6 return-void             @10
    private fun method(withTry: Boolean = true) = ImmutableMethod(
        "Lprobe/X;", "t", emptyList<ImmutableMethodParameter>(), "V", AccessFlags.STATIC.value, null, null,
        ImmutableMethodImplementation(
            3,
            listOf<Instruction>(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, m),
                ImmutableInstruction11n(Opcode.CONST_4, 0, 2),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
                ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 1),
                ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0, use),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
            if (withTry) listOf(ImmutableTryBlock(1, 3, listOf(ImmutableExceptionHandler(null, 6)))) else null,
            null,
        ),
    )

    @Test
    fun `handler-read register is live at an insertion inside the try`() {
        val live = method().liveRegistersAt(1)
        assertTrue(0 in live, "v0 is read by the handler: $live")
        assertFalse(1 in live, "v1 is written by move-exception before any read: $live")
        assertFalse(2 in live, "v2 is never used: $live")
    }

    @Test
    fun `without the try block v0 is dead at the same point`() {
        assertFalse(0 in method(withTry = false).liveRegistersAt(1))
    }

    @Test
    fun `the pick avoids the handler-live register`() {
        assertTrue(method().findFreeRegister(1) != 0)
        assertEquals(0, method(withTry = false).findFreeRegister(1), "without the try v0 is the first choice")
    }

    @Test
    fun `an insertion at the first instruction after a try counts that try's handlers`() {
        // #2 (const/4 v0, 2) sits at the try's end address. Code inserted there lands inside the try
        // (dexlib2 keeps the end label on the old instruction), so the handler's read of v0 matters.
        val method = method()
        assertTrue(0 in method.liveRegistersAt(2), "v0 is read by the handler of the try ending at #2")
        assertFalse(0 in method(withTry = false).liveRegistersAt(2), "without the try v0 is overwritten at #2")
    }

    //  0 if-eqz v0, +4         @0  -> #3
    //  1 const/4 v1, 0         @2
    //  2 return v1             @3   (must end the path: no fall-through into #3)
    //  3 invoke-static {v2}    @4   (reads v2, reachable only through the branch)
    //  4 return-void           @7
    private fun returnThenRead() = ImmutableMethod(
        "Lprobe/X;", "r", emptyList<ImmutableMethodParameter>(), "I", AccessFlags.STATIC.value, null, null,
        ImmutableMethodImplementation(
            3,
            listOf<Instruction>(
                ImmutableInstruction21t(Opcode.IF_EQZ, 0, 4),
                ImmutableInstruction11n(Opcode.CONST_4, 1, 0),
                ImmutableInstruction11x(Opcode.RETURN, 1),
                ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 2, 0, 0, 0, 0, use),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
            null, null,
        ),
    )

    @Test
    fun `a return ends the path and branches are followed`() {
        val m = returnThenRead()
        assertFalse(2 in m.liveRegistersAt(1), "after the branch, #1..#2 return: v2 is dead there")
        assertTrue(2 in m.liveRegistersAt(0), "the if-eqz branch reaches the read of v2")
    }
}
