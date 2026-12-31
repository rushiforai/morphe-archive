/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.splitwise.patches.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val WRAPPERS = setOf("Landroidx/appcompat/view/ContextThemeWrapper;", "Landroid/view/ContextThemeWrapper;")

/** The register holding the new wrapper, where this instruction constructs one with a theme; null otherwise. */
private fun wrapperRegister(instruction: Any): Int? {
    val method = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (method.name != "<init>" || method.definingClass !in WRAPPERS || method.parameterTypes.size != 2) return null
    return when (instruction) {
        is Instruction35c -> instruction.registerC
        is Instruction3rc -> instruction.startRegister
        else -> null
    }
}

private fun Method.wraps() = implementation?.instructions?.any { wrapperRegister(it) != null } == true

/**
 * Splitwise's group and friend pages inflate inside a fresh copy of the app's theme, so the colours layered on the
 * activity never reach them (issue #15). Each such wrapper gets the same layers right after it is made.
 */
internal val themeWrappersPatch = bytecodePatch {
    execute {
        val found = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { def ->
            if (def.type.startsWith("Lcom/Splitwise/") && def.methods.any { it.wraps() }) found += def
        }
        var hooked = 0
        found.forEach { def ->
            mutableClassDefBy(def).methods.filter { it.wraps() }.forEach { method ->
                val sites = method.implementation!!.instructions.withIndex()
                    .mapNotNull { (index, instruction) -> wrapperRegister(instruction)?.let { index to it } }
                sites.asReversed().forEach { (index, register) ->
                    method.addInstructions(
                        index + 1,
                        "invoke-static/range { v$register .. v$register }, " +
                            "Lapp/loki/extension/LokiSwitches;->themed(Landroid/content/Context;)V",
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) throw PatchException("Splitwise: no themed screens were found - unsupported version")
    }
}
