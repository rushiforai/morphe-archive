/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 *
 * Ported from Morphe's "Hold gesture":
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches/pull/5099
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.youtube.interaction.holdgesture

import app.morphe.patcher.util.getReference
import app.morphe.util.fingerprint.legacyFingerprint
import app.morphe.util.indexOfFirstInstruction
import app.morphe.util.indexOfFirstInstructionReversed
import app.morphe.util.or
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The runnable of the long press on the player, which plays at the tap and hold speed (2x) while the press lasts.
 * On YouTube 21.45 it is one case of a packed switch in a larger `run()`.
 *
 * Other patches add code to this method (the speed overlay patch skips the tap and hold behavior and sets its
 * speed), so the target is found by what the app wrote: the long press handler removes its callback, asks whether
 * the long press may play faster, checks a flag, and then reads the speed 2.0f.
 */
internal val tapAndHoldRunnableFingerprint = legacyFingerprint(
    name = "tapAndHoldRunnableFingerprint",
    returnType = "V",
    accessFlags = AccessFlags.PUBLIC or AccessFlags.FINAL,
    parameters = emptyList(),
    customFingerprint = { method, _ -> method.name == "run" && indexOfAlreadyFasterCheck(method) >= 0 }
)

/**
 * @return The index of the `if-nez` that is the last check of the app before it plays faster, which is
 * "already playing faster". It follows the removal of the callback and an `iget-boolean`, and comes
 * before the speed 2.0f is read. -1 if this method is not the runnable of the long press.
 */
internal fun indexOfAlreadyFasterCheck(method: Method): Int {
    val speedIndex = method.indexOfFirstInstruction {
        opcode == Opcode.CONST_HIGH16 && (this as NarrowLiteralInstruction).narrowLiteral == 2.0f.toRawBits()
    }
    if (speedIndex < 0) return -1

    val removeCallbacksIndex = method.indexOfFirstInstructionReversed(speedIndex) {
        getReference<MethodReference>().let { it?.name == "removeCallbacks" && it.definingClass == "Landroid/os/Handler;" }
    }
    if (removeCallbacksIndex < 0) return -1

    val flagIndex = method.indexOfFirstInstruction(removeCallbacksIndex) {
        opcode == Opcode.IGET_BOOLEAN
    }
    if (flagIndex < 0 || flagIndex + 1 >= speedIndex) return -1

    val ifIndex = flagIndex + 1
    val instruction = method.implementation!!.instructions.elementAt(ifIndex)
    return if (instruction.opcode == Opcode.IF_NEZ) ifIndex else -1
}
