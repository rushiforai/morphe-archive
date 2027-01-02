/*
 * Copyright (C) 2027 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2027-01-01.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.utils.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Test

class BrowsePageBackgroundHookTest {
    /** A background method of more than 16 registers, so its parameters are out of reach of short forms. */
    private val registers = 20
    private val fragmentRegister = registers - 2
    private val responseRegister = registers - 1

    private fun hookedBackgroundMethod(): List<Instruction> {
        val method = ImmutableMethod(
            "LBrowse;", "drawBackground", listOf(ImmutableMethodParameter("LResponse;", null, null)), "V",
            AccessFlags.FINAL.value, null, null, MutableMethodImplementation(registers),
        ).toMutable()
        method.addInstruction(0, "return-void")

        method.withholdResponseIf("LBrowse;->isPlainPage(LBrowse;)Z")

        return method.implementation!!.instructions.toList()
    }

    @Test
    fun theDrawingFragmentIsAskedAboutItsOwnPage() {
        val call = hookedBackgroundMethod().first() as RegisterRangeInstruction

        assertEquals(fragmentRegister, call.startRegister)
        assertEquals(1, call.registerCount)
    }

    @Test
    fun responseIsWithheldFromAPlainPageAndKeptForEveryOtherPage() {
        val instructions = hookedBackgroundMethod()
        val branch = instructions.filterIsInstance<BuilderInstruction21t>().single()
        val branchIndex = instructions.indexOf(branch)
        val cleared = instructions[branchIndex + 1]

        // A plain page falls through and loses its response, any other page jumps to the untouched method.
        assertEquals(Opcode.IF_EQZ, branch.opcode)
        assertEquals(responseRegister, (cleared as OneRegisterInstruction).registerA)
        assertEquals(0, (cleared as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.RETURN_VOID, instructions[branch.target.location.index].opcode)
        assertEquals(branchIndex + 2, branch.target.location.index)
    }
}
