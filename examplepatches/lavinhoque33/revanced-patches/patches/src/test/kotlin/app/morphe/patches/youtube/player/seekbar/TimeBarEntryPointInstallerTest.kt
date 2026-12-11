/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-11.
 */

package app.morphe.patches.youtube.player.seekbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The tails of the visibility method of the button beside the timestamp in YouTube 21.39 and 21.45: the result
 * of the check for chapters is kept in a register while the visibility of the button is chosen, and every path
 * ends in the one call that sets it.
 */
class TimeBarEntryPointInstallerTest {
    private val hook = "Lapp/morphe/extension/youtube/patches/TimeBarEntryPointPatch;->showTimeBarEntryPoint(ZZ)Z"

    private fun method(smali: String, registers: Int = 12): MutableMethod = ImmutableMethod(
        "LTest;", "test", emptyList(), "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null, null, MutableMethodImplementation(registers)
    ).toMutable().apply { addInstructions(0, smali) }

    private val modern2139Tail = """
        invoke-virtual {v9, v10}, LTest;->L(Z)Z
        move-result v1
        iget-object v9, v9, LTest;->B:LButton;
        if-nez v0, :apply
        if-eqz v1, :hidden
        goto :apply
        :hidden
        move v4, v5
        :apply
        invoke-virtual {v9, v4, v10}, LButton;->k(ZZ)V
        return-void
    """

    private val modern2145Tail = """
        invoke-virtual {v10, v11}, LTest;->L(Z)Z
        move-result v1
        iget-object v10, v10, LTest;->B:LButton;
        if-nez v0, :apply
        if-nez v1, :apply
        move v5, v6
        :apply
        invoke-virtual {v10, v5, v11}, LButton;->k(ZZ)V
        return-void
    """

    private fun MutableMethod.opcodes() = implementation!!.instructions.map { it.opcode }

    private fun MutableMethod.branchTargets() = implementation!!.instructions
        .filterIsInstance<BuilderOffsetInstruction>().map { it.target.location.index }

    private fun MutableMethod.assertHookedBeforeTheCall(hookIndex: Int, showRegister: Int, isChapterRegister: Int) {
        val instructions = implementation!!.instructions.toList()

        assertEquals(Opcode.INVOKE_STATIC, instructions[hookIndex].opcode)
        assertEquals(hook, instructions[hookIndex].getReference<MethodReference>()?.toString())
        assertEquals(
            listOf(showRegister, isChapterRegister),
            (instructions[hookIndex] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) }
        )
        assertEquals(Opcode.MOVE_RESULT, instructions[hookIndex + 1].opcode)
        assertEquals(showRegister, (instructions[hookIndex + 1] as OneRegisterInstruction).registerA)
        assertEquals("LButton;->k(ZZ)V", instructions[hookIndex + 2].getReference<MethodReference>()?.toString())
    }

    @Test
    fun youtube2139DecidesTheVisibilityRightBeforeTheCallForEveryPathThatReachesIt() {
        val method = method(modern2139Tail)

        assertTrue(method.hookTimeBarEntryPointVisibility(isChapterResultIndex = 1, setVisibilityIndex = 7))

        method.assertHookedBeforeTheCall(hookIndex = 7, showRegister = 4, isChapterRegister = 1)
        // The branch that skips the move and the goto reach the hook, and the other branch the move before it.
        assertEquals(listOf(7, 6, 7), method.branchTargets())
    }

    @Test
    fun youtube2145DecidesTheVisibilityRightBeforeTheCall() {
        val method = method(modern2145Tail)

        assertTrue(method.hookTimeBarEntryPointVisibility(isChapterResultIndex = 1, setVisibilityIndex = 6))

        method.assertHookedBeforeTheCall(hookIndex = 6, showRegister = 5, isChapterRegister = 1)
        assertEquals(listOf(6, 6), method.branchTargets())
    }

    @Test
    fun resultRegisterThatAnInvokeStaticCannotAddressLeavesTheMethodAsItWas() {
        val method = method(
            modern2139Tail.replace("move-result v1", "move-result v16").replace("if-eqz v1", "if-eqz v16"),
            registers = 20
        )
        val before = method.opcodes()

        assertFalse(method.hookTimeBarEntryPointVisibility(isChapterResultIndex = 1, setVisibilityIndex = 7))
        assertEquals(before, method.opcodes())
    }

    @Test
    fun resultThatIsOverwrittenBeforeTheCallLeavesTheMethodAsItWas() {
        val method = method(modern2139Tail.replace("move v4, v5", "const/4 v1, 0x0"))
        val before = method.opcodes()

        assertFalse(method.hookTimeBarEntryPointVisibility(isChapterResultIndex = 1, setVisibilityIndex = 7))
        assertEquals(before, method.opcodes())
    }

    private val hideHook = "Lapp/morphe/extension/youtube/patches/TimeBarEntryPointPatch;->showTimeBarChapterTitle(Z)Z"

    /** The tail of the chapter title of YouTube 20.05: a branch that skips the text jumps to the visibility call. */
    private val legacyTitleTail = """
        if-nez v2, :set
        if-eqz v0, :apply
        :set
        invoke-virtual {v3, v0}, LTest;->text(Z)V
        :apply
        invoke-virtual {v3, v2, v4}, LWrapper;->m(ZZ)V
        return-void
    """

    @Test
    fun legacyTextFlagIsDecidedRightBeforeTheVisibilityCallForEveryPathThatReachesIt() {
        val method = method(legacyTitleTail)

        assertTrue(method.hookShownFlag(index = 3, shownRegister = 2, hook = hideHook))

        val instructions = method.implementation!!.instructions.toList()
        assertEquals(Opcode.INVOKE_STATIC, instructions[3].opcode)
        assertEquals(hideHook, instructions[3].getReference<MethodReference>()?.toString())
        assertEquals(2, (instructions[3] as FiveRegisterInstruction).registerC)
        assertEquals(Opcode.MOVE_RESULT, instructions[4].opcode)
        assertEquals(2, (instructions[4] as OneRegisterInstruction).registerA)
        assertEquals("LWrapper;->m(ZZ)V", instructions[5].getReference<MethodReference>()?.toString())
        // The branch that skips the text must reach the hook, not the call behind it.
        assertEquals(listOf(2, 3), method.branchTargets())
    }

    @Test
    fun legacyTextFlagInARegisterThatAnInvokeStaticCannotAddressLeavesTheMethodAsItWas() {
        val method = method(legacyTitleTail.replace("v2", "v16"), registers = 20)
        val before = method.opcodes()

        assertFalse(method.hookShownFlag(index = 3, shownRegister = 16, hook = hideHook))
        assertEquals(before, method.opcodes())
    }
}
