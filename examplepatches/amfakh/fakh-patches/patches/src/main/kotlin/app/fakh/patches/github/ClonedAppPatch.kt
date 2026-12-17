/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.shared.methodsWith
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val STOCK_PACKAGE = "com.github.android"

/**
 * Has GitHub name its own components by the package it runs as. It enables and disables its deep link activities
 * through ComponentName("com.github.android", ...) in a dozen places, and a clone made by another patch no longer owns
 * that package, so Android refuses the call and the app crashes.
 */
internal val githubClonedAppPatch = patch {
    execute {
        var replaced = 0
        methodsWith(methodCall(definingClass = "Landroid/content/ComponentName;", name = "<init>")).forEach { (classDef, found) ->
            val method = mutableClassDefBy(classDef.type).methods.first {
                it.name == found.name && it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString)
            }
            val packages = method.implementation!!.instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.CONST_STRING &&
                    ((instruction as Instruction21c).reference as StringReference).string == STOCK_PACKAGE
            }.map { (index, instruction) -> index to (instruction as OneRegisterInstruction).registerA }
            // From the end to the start, so the indexes found stay where they are.
            packages.asReversed().forEach { (index, register) ->
                method.addInstructions(
                    index + 1,
                    """
                        invoke-static/range { v$register .. v$register }, Lapp/fakh/extension/shared/AppRuntime;->packageName(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$register
                    """,
                )
            }
            replaced += packages.size
        }
        if (replaced == 0) throw PatchException("GitHub: the package of its own components not found")
    }
}
