/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val DEVICE_ID_CLASS = "Lapp/fakh/extension/shared/DeviceId;"

/**
 * Replaces every read of `Build.MANUFACTURER`, `MODEL`, `HARDWARE` and `BOARD` in this class with the random
 * per-install phone or TV profile of [app.fakh.extension.shared.DeviceId]. With [withVersion] the reads of
 * `Build.VERSION.RELEASE` and `SDK_INT` follow. Returns how many reads it replaced.
 */
fun MutableClass.spoofBuildReads(withVersion: Boolean = true): Int {
    var patched = 0
    for (method in methods) {
        val instructions = method.implementation?.instructions?.toList() ?: continue
        val edits = instructions.mapIndexedNotNull { index, instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                ?: return@mapIndexedNotNull null
            val call = when {
                instruction.opcode == Opcode.SGET_OBJECT && reference.definingClass == "Landroid/os/Build;" ->
                    when (reference.name) {
                        "MANUFACTURER" -> "manufacturer()Ljava/lang/String;" to "move-result-object"
                        "MODEL" -> "model()Ljava/lang/String;" to "move-result-object"
                        "HARDWARE" -> "hardware()Ljava/lang/String;" to "move-result-object"
                        "BOARD" -> "board()Ljava/lang/String;" to "move-result-object"
                        else -> null
                    }
                withVersion && instruction.opcode == Opcode.SGET_OBJECT &&
                    reference.definingClass == "Landroid/os/Build\$VERSION;" && reference.name == "RELEASE" ->
                    "release()Ljava/lang/String;" to "move-result-object"
                withVersion && instruction.opcode == Opcode.SGET &&
                    reference.definingClass == "Landroid/os/Build\$VERSION;" && reference.name == "SDK_INT" ->
                    "sdkInt()I" to "move-result"
                else -> null
            } ?: return@mapIndexedNotNull null
            Triple(index, (instruction as OneRegisterInstruction).registerA, call)
        }
        for ((index, register, call) in edits.sortedByDescending { it.first }) {
            method.replaceInstruction(index, "invoke-static {}, $DEVICE_ID_CLASS->${call.first}")
            method.addInstruction(index + 1, "${call.second} v$register")
            patched++
        }
    }
    return patched
}
