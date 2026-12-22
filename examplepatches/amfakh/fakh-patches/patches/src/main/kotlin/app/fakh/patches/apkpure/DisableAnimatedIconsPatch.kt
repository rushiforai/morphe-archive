/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.shared.methodsWith
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.fakh.patches.apkpure.shared.Constants.COMPATIBILITY_APKPURE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Glide's image view target starts an animated Drawable (GIF or animated WebP) in two places: when the resource is set
 * and when the view starts. It is the one class of the app with an `onStart` that calls `Animatable.start()`.
 */
internal val disableAnimatedImagesPatch = patch {
    execute {
        val targets = methodsWith(methodCall(definingClass = "Landroid/graphics/drawable/Animatable;", name = "start")) { method, _ ->
            method.name == "onStart"
        }
        if (targets.size != 1) throw PatchException("APKPure: expected 1 image target that starts animations, found ${targets.size}")
        var stopped = 0
        mutableClassDefBy(targets.single().first).methods.forEach { method ->
            if (method.implementation == null) return@forEach
            method.instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_INTERFACE &&
                    (instruction as ReferenceInstruction).reference.toString() == "Landroid/graphics/drawable/Animatable;->start()V"
            }.map { it.index }.forEach {
                method.replaceInstruction(it, "nop")
                stopped++
            }
        }
        if (stopped != 3) throw PatchException("APKPure: expected 3 Animatable.start() calls in the image target, found $stopped")
    }
}

@Suppress("unused")
val disableAnimatedIconsPatch = patch(
    name = "Disable animated icons",
    description = "Shows the first frame of animated images, such as the shining icons of sponsored apps, and keeps the share icon on the app detail page fixed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APKPURE)
    category("Appearance")
    dependsOn(disableAnimatedImagesPatch, disableShareIconAnimationPatch)
}
