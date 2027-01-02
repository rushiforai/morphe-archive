/*
 * Copyright (C) 2027 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2027-01-01.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.utils.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import org.junit.Assert.assertEquals
import org.junit.Test

class BrowseEndpointHookTest {
    /** More than 16 registers, so the parameters are out of reach of short forms. */
    private val registers = 20
    private val endpointRegister = registers - 1

    private fun Instruction.target() = (this as ReferenceInstruction).reference.toString()

    @Test
    fun endpointIsPublishedRightAfterTheWriteAheadOfAnEarlierHook() {
        val setter = ImmutableMethod(
            "LBrowse;", "setEndpoint", listOf(ImmutableMethodParameter("LEndpoint;", null, null)), "V",
            AccessFlags.FINAL.value, null, null, MutableMethodImplementation(registers),
        ).toMutable()
        // Channel search can hook the setter first, so publishing must not need a register of its own.
        setter.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                iput-object v1, v0, LBrowse;->endpoint:LEndpoint;
                invoke-static/range { p1 .. p1 }, LChannelSearch;->publish(LEndpoint;)V
                return-void
            """,
        )

        setter.publishEndpointAfterWrite(
            ImmutableFieldReference("LBrowse;", "endpoint", "LEndpoint;"),
            "LBrowse;->publishBrowseId(LEndpoint;)V",
        )

        val instructions = setter.implementation!!.instructions.toList()
        val published = instructions[3]
        assertEquals(6, instructions.size)
        assertEquals(Opcode.IPUT_OBJECT, instructions[2].opcode)
        assertEquals("LBrowse;->publishBrowseId(LEndpoint;)V", published.target())
        assertEquals(endpointRegister, (published as RegisterRangeInstruction).startRegister)
        assertEquals("LChannelSearch;->publish(LEndpoint;)V", instructions[4].target())
    }

    @Test
    fun idCallbacksGetTheReadIdWithTheNewestFirst() {
        val helper = ImmutableMethod(
            "LBrowse;", "publishBrowseId", listOf(ImmutableMethodParameter("LEndpoint;", null, null)), "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(2),
        ).toMutable()
        helper.addInstructions(0, browseIdHelperSmali("LExtractor;->browseId(LEndpoint;)Ljava/lang/String;"))

        helper.addBrowseIdCallback("LFirst;->setBrowseId(Ljava/lang/String;)V")
        helper.addBrowseIdCallback("LSecond;->setBrowseId(Ljava/lang/String;)V")

        // Nothing comes between the call that reads the id and the move of its result.
        val instructions = helper.implementation!!.instructions.toList()
        assertEquals(
            listOf(
                Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC,
                Opcode.RETURN_VOID,
            ),
            instructions.map { it.opcode },
        )
        assertEquals("LSecond;->setBrowseId(Ljava/lang/String;)V", instructions[2].target())
        assertEquals("LFirst;->setBrowseId(Ljava/lang/String;)V", instructions[3].target())

        val idRegister = (instructions[1] as OneRegisterInstruction).registerA
        assertEquals(idRegister, (instructions[2] as FiveRegisterInstruction).registerC)
        assertEquals(idRegister, (instructions[3] as FiveRegisterInstruction).registerC)
    }
}
