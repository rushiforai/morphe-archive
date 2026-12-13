/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-27.
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.patches.music.interaction.downloads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterLivenessTest {
    private fun code(body: String): List<Instruction> = ImmutableMethod(
        "LCallback;", "run", emptyList(), "V", AccessFlags.PUBLIC.value,
        null, null, MutableMethodImplementation(8)
    ).toMutable().apply { addInstructions(0, body) }.implementation!!.instructions.toList()

    private fun List<Instruction>.deadAt(index: Int, register: Int) = isRegisterDeadAt(index, register)

    @Test fun registerAssignedBeforeAnyReadIsDead() {
        val code = code("""
            const/4 v1, 0x0
            invoke-static {v1}, LCallback;->use(I)V
            return-void
        """)

        assertTrue(code.deadAt(0, 1))
    }

    @Test fun registerReadBeforeAssignmentIsAlive() {
        val code = code("""
            invoke-static {v1}, LCallback;->use(I)V
            const/4 v1, 0x0
            return-void
        """)

        assertFalse(code.deadAt(0, 1))
    }

    @Test fun registerReadOnOneBranchIsAlive() {
        val code = code("""
            if-eqz v0, :skip
            const/4 v1, 0x0
            return-void
            :skip
            invoke-static {v1}, LCallback;->use(I)V
            return-void
        """)

        assertFalse(code.deadAt(0, 1))
        assertTrue(code.deadAt(1, 1))
    }

    @Test fun registerAssignedOnEveryBranchIsDead() {
        val code = code("""
            if-eqz v0, :other
            const/4 v1, 0x0
            goto :done
            :other
            const/4 v1, 0x1
            :done
            return-void
        """)

        assertTrue(code.deadAt(0, 1))
    }

    @Test fun registerThatIsNeverTouchedIsDead() {
        val code = code("""
            invoke-static {v0}, LCallback;->use(I)V
            return-void
        """)

        assertTrue(code.deadAt(0, 2))
        assertFalse(code.deadAt(0, 0))
    }

    @Test fun twoAddressOperationReadsItsDestination() {
        val code = code("""
            xor-int/2addr v1, v0
            return-void
        """)

        assertFalse(code.deadAt(0, 1))
    }

    @Test fun typeTestReadsItsSourceAndAssignsItsDestination() {
        val code = code("""
            instance-of v2, v1, LCallback;
            const/4 v1, 0x0
            return-void
        """)

        assertFalse(code.deadAt(0, 1))
        assertTrue(code.deadAt(0, 2))
    }

    @Test fun wideAssignmentCoversBothHalvesAndWideReadCoversBothHalves() {
        val code = code("""
            move-wide v0, v2
            return-void
        """)

        assertFalse(code.deadAt(0, 2))
        assertFalse(code.deadAt(0, 3))
        assertTrue(code.deadAt(0, 1))
    }

    @Test fun checkCastReadsItsOperand() {
        val code = code("""
            check-cast v1, LCallback;
            const/4 v1, 0x0
            return-void
        """)

        assertFalse(code.deadAt(0, 1))
    }

    @Test fun rangeInvokeReadsEveryRegisterOfItsRange() {
        val code = code("""
            invoke-static/range {v1 .. v3}, LCallback;->use(III)V
            const/4 v2, 0x0
            return-void
        """)

        assertFalse(code.deadAt(0, 2))
        assertTrue(code.deadAt(0, 4))
    }

    @Test fun switchFollowsEveryCase() {
        val code = code("""
            packed-switch v0, :cases
            return-void
            :one
            invoke-static {v1}, LCallback;->use(I)V
            return-void
            :two
            const/4 v1, 0x0
            return-void
            :cases
            .packed-switch 0x0
                :one
                :two
            .end packed-switch
        """)

        assertFalse(code.deadAt(0, 1))
    }

    @Test fun handlerOfThrowingInstructionSeesTheRegisterUnassigned() {
        val use = ImmutableMethodReference("LCallback;", "use", listOf("I"), "V")
        val code = listOf<Instruction>(
            ImmutableInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference("LCallback;")),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 1, 0, 0, 0, 0, use),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        )
        val handler = ImmutableTryBlock(0, 2, listOf(ImmutableExceptionHandler(null, 3)))

        assertEquals(2, code[0].codeUnits)
        assertFalse(code.isRegisterDeadAt(0, 1, listOf(handler)))
        assertTrue(code.isRegisterDeadAt(0, 1))
    }

    /** The tab loop of YouTube Music 9.50: the highest local register holds the list iterator across the loop. */
    private val tabLoop = """
        invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
        move-result-object v7
        :next
        invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z
        move-result v2
        if-eqz v2, :done
        invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;
        move-result-object v3
        check-cast v3, LCallback;
        iget-object v4, v3, LCallback;->id:Ljava/lang/String;
        invoke-static {v4}, LCallback;->use(Ljava/lang/Object;)V
        goto :next
        :done
        return-void
    """

    @Test fun loopIteratorRegisterIsNotFreeInsideTheLoop() {
        val code = code(tabLoop)
        val afterCast = code.indexOfFirst { it.opcode == Opcode.CHECK_CAST } + 1

        assertFalse(code.deadAt(afterCast, 7))
        assertTrue(code.deadAt(afterCast, 4))
    }

    @Test fun scratchSearchSkipsTheLiveIteratorEvenWhenItIsPreferredOrTheHighestRegister() {
        val code = code(tabLoop)
        val afterCast = code.indexOfFirst { it.opcode == Opcode.CHECK_CAST } + 1
        val exclude = listOf(3, 4)

        val scratch = code.findDeadRegisterAt(afterCast, limit = 8, exclude = exclude, preferred = 7)

        assertEquals(0, scratch)
        assertTrue(code.deadAt(afterCast, scratch!!))
        assertEquals(null, code.findDeadRegisterAt(afterCast, limit = 8, exclude = (0..6).toList(), preferred = 7))
    }

    @Test fun preferredRegisterIsUsedOnlyWhenDead() {
        val code = code(tabLoop)
        val afterCast = code.indexOfFirst { it.opcode == Opcode.CHECK_CAST } + 1

        assertEquals(5, code.findDeadRegisterAt(afterCast, limit = 8, exclude = emptyList(), preferred = 5))
        assertEquals(0, code.findDeadRegisterAt(afterCast, limit = 8, exclude = emptyList(), preferred = 7))
    }
}
