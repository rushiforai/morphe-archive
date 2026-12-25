/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

/** The list builder jumps over a throw directly to its only return. Keep that label on the filter. */
internal fun installPersonalRowsFilter(body: MutableMethodImplementation) {
    val code = body.instructions.toList()
    val index = code.indices.single { code[it].opcode == Opcode.RETURN_OBJECT }
    val list = (code[index] as OneRegisterInstruction).registerA
    val filter = ImmutableMethodReference(
        ZAXOR_EXTRAS, "filterPersonalPromotions", listOf("Ljava/util/ArrayList;"), "V",
    )
    body.replaceInstruction(index, BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, list, 1, filter))
    body.addInstruction(index + 1, BuilderInstruction11x(Opcode.RETURN_OBJECT, list))
}
