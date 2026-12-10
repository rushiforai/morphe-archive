package app.morphed.patches.twitch.ad.client

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The decline path of the ad trigger starts after the check that jumps past the declined log call, whatever
 * checks the decline path holds itself.
 */
class DeclinePathTest {
    // Code units: const-string 2, invoke-static 3, if-* 2, goto 1, return-void 1.
    private fun string(text: String) = ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(text))
    private val log = ImmutableInstruction35c(
        Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0,
        ImmutableMethodReference("Lexample/Tracker;", "log", emptyList(), "V"),
    )
    private fun ifZero(offset: Int) = ImmutableInstruction21t(Opcode.IF_EQZ, 0, offset)
    private fun ifNotZero(offset: Int) = ImmutableInstruction21t(Opcode.IF_NEZ, 1, offset)
    private fun goto(offset: Int) = ImmutableInstruction10t(Opcode.GOTO, offset)
    private val returnVoid = ImmutableInstruction10x(Opcode.RETURN_VOID)

    private fun start(instructions: List<Instruction>) = declinePathStart(
        instructions,
        instructions.indexOfFirst { (it as? ImmutableInstruction21c)?.reference == ImmutableStringReference("received") },
        instructions.indexOfFirst { (it as? ImmutableInstruction21c)?.reference == ImmutableStringReference("declined") },
    )

    @Test
    fun theCheckBeforeAPlainDeclinePathIsFound() {
        // 31.8.0's shape. Addresses: 0 received, 2 log, 5 if (to 12, the request path), 7 declined, 9 log,
        // 12 return (declined), 13 return (requested).
        val instructions = listOf(string("received"), log, ifZero(8), string("declined"), log, returnVoid, returnVoid)
        assertEquals(3, start(instructions))
    }

    @Test
    fun aLoopInTheDeclinePathIsSkipped() {
        // 32.x's shape: the declined reasons are put in a JSON object in a loop before they're logged.
        // Addresses: 0 received, 2 log, 5 if (to 16, the request path), 7 loop: if (to 10, its exit),
        // 9 goto 7, 10 declined, 12 log, 15 return (declined), 16 return (requested).
        val instructions = listOf(
            string("received"), log, ifZero(11), ifZero(3), goto(-2), string("declined"), log, returnVoid, returnVoid,
        )
        // The loop's own check would put the decline path's start inside the loop.
        assertEquals(3, start(instructions))
    }

    @Test
    fun aBackwardCheckInTheDeclinePathIsSkipped() {
        // Addresses: 0 received, 2 log, 5 if (to 14, the request path), 7 loop body: if back to 7,
        // 9 declined, 11 log, 14 return (requested).
        val instructions = listOf(string("received"), log, ifZero(9), ifNotZero(0), string("declined"), log, returnVoid)
        assertEquals(3, start(instructions))
    }

    @Test
    fun noCheckJumpingPastTheDeclinedLogMeansNoDeclinePath() {
        // Addresses: 0 received, 2 log, 5 if (to 7, still before the declined log), 7 declined, 9 log, 12 return.
        val instructions = listOf(string("received"), log, ifZero(2), string("declined"), log, returnVoid)
        assertNull(start(instructions))
    }
}
