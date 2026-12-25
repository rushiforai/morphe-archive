/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PersonalRowsFilterTest {
    @Test fun loopExitRunsFilterBeforeReturningSameList() {
        for (list in listOf(3, 201)) {
            val body = MutableMethodImplementation(202)
            body.addInstruction(BuilderInstruction11x(Opcode.THROW, 2))
            body.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, list))
            val exit = body.newLabelForIndex(1)
            body.addInstruction(0, BuilderInstruction21t(Opcode.IF_EQZ, 1, exit))
            installPersonalRowsFilter(body)
            val code = body.instructions
            val target = exit.location.index
            assertEquals(2, target)
            val hook = code[target] as BuilderInstruction3rc
            assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals("filterPersonalPromotions", (hook.reference as MethodReference).name)
            assertEquals(list, hook.startRegister)
            assertEquals(1, hook.registerCount)
            assertEquals(Opcode.RETURN_OBJECT, code[target + 1].opcode)
            assertEquals(list, (code[target + 1] as BuilderInstruction11x).registerA)
        }
    }

    @Test fun refuseAmbiguousExitBeforeEditing() {
        val body = MutableMethodImplementation(2)
        repeat(2) { body.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, it)) }
        assertFailsWith<IllegalArgumentException> { installPersonalRowsFilter(body) }
        assertEquals(2, body.instructions.size)
    }
}
