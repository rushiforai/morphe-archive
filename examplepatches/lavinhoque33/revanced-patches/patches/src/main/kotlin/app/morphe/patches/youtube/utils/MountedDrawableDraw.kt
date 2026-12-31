/*
 * Copyright 2026 Morphe.
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.utils

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.litho.relayout.COMPONENT_HOST_CLASS
import app.morphe.patches.youtube.utils.extension.Constants.PATCHES_PATH
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DRAW = "Landroid/graphics/drawable/Drawable;->draw(Landroid/graphics/Canvas;)V"
internal const val DRAW_WITH_OPACITY =
    "$PATCHES_PATH/QuickActionsOpacity;->draw(Landroid/graphics/drawable/Drawable;Landroid/graphics/Canvas;)V"

private object HostDrawFingerprint : Fingerprint(
    definingClass = COMPONENT_HOST_CLASS,
    name = "dispatchDraw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
)

// Feed card tinting can run before or after the fullscreen patch replaces the draw call.
private fun Instruction.isMountedDraw() = when (opcode) {
    Opcode.INVOKE_VIRTUAL -> getReference<MethodReference>()?.toString() == DRAW
    Opcode.INVOKE_STATIC -> getReference<MethodReference>()?.toString() == DRAW_WITH_OPACITY
    else -> false
}

/** Follow ComponentHost's canvas helper rather than its obfuscated name. */
internal fun BytecodePatchContext.hookMountedDrawables(
    hook: MutableMethod.(index: Int, drawable: Int, canvas: Int) -> Unit,
): Boolean {
    val hostDraw = HostDrawFingerprint.methodOrNull ?: return false
    val helper = hostDraw.implementation?.instructions?.firstNotNullOfOrNull { instruction ->
        val field = instruction.getReference<FieldReference>() ?: return@firstNotNullOfOrNull null
        if (field.definingClass != COMPONENT_HOST_CLASS) return@firstNotNullOfOrNull null

        classDefByOrNull(field.type)?.takeIf { candidate ->
            candidate.fields.any { it.type == "Landroid/graphics/Canvas;" } &&
                    candidate.fields.any { it.type == COMPONENT_HOST_CLASS }
        }
    } ?: return false

    if (helper.methods.none { method ->
            method.implementation?.instructions?.any { it.isMountedDraw() } == true
        }) return false

    for (type in listOf(COMPONENT_HOST_CLASS, helper.type)) {
        mutableClassDefBy(type).methods.forEach { method ->
            val indices = method.implementation?.instructions?.withIndex()
                ?.filter { it.value.isMountedDraw() }?.map { it.index }.orEmpty()

            indices.asReversed().forEach { index ->
                val draw = method.getInstruction<FiveRegisterInstruction>(index)
                method.hook(index, draw.registerC, draw.registerD)
            }
        }
    }
    return true
}
