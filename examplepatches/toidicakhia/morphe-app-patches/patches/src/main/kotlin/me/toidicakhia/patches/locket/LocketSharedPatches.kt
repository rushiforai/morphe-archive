/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Shared internal Locket patches.

package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val CAMERA_CONTROLS =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraControls;"

internal fun requireLocalRegisters(method: Method, minLocals: Int, label: String): Int {
    val implementation = method.implementation
        ?: throw PatchException("$label has no mutable implementation.")
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val paramRegisters = (if (isStatic) 0 else 1) + method.parameters.sumOf {
        if (it.type == "J" || it.type == "D") 2 else 1
    }
    val localRegisters = implementation.registerCount - paramRegisters
    if (localRegisters < minLocals) {
        throw PatchException(
            "Expected at least $minLocals local registers in $label, found $localRegisters."
        )
    }
    return localRegisters
}

internal fun extractArgRegister(instruction: Instruction, argSlot: Int, label: String): Int =
    when (instruction) {
        is FiveRegisterInstruction -> {
            if (argSlot < 0 || argSlot >= instruction.registerCount) {
                throw PatchException(
                    "Invalid argument slot $argSlot for 35c invoke in $label (registerCount=${instruction.registerCount})."
                )
            }
            when (argSlot) {
                0 -> instruction.registerC
                1 -> instruction.registerD
                2 -> instruction.registerE
                3 -> instruction.registerF
                4 -> instruction.registerG
                else -> throw PatchException("Invalid argument slot $argSlot for 35c invoke in $label.")
            }
        }
        is RegisterRangeInstruction -> {
            if (argSlot < 0 || argSlot >= instruction.registerCount) {
                throw PatchException(
                    "Invalid argument slot $argSlot for 3rc invoke in $label (registerCount=${instruction.registerCount})."
                )
            }
            instruction.startRegister + argSlot
        }
        else -> throw PatchException(
            "Unexpected instruction type ${instruction.javaClass.simpleName} (${instruction.opcode}) in $label."
        )
    }

internal fun lastReturnVoidIndex(method: MutableMethod, label: String): Int {
    val implementation = method.implementation
        ?: throw PatchException("$label has no mutable implementation.")
    val returnIndex = implementation.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnIndex < 0) {
        throw PatchException("$label has no return-void.")
    }
    return returnIndex
}

internal val locketSettingsInitPatch = bytecodePatch(
    description = "Initializes LocketSettings when LocketApplication starts."
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
        }
    }
}

internal val locketCameraControlsPatch = bytecodePatch(
    description = "Forwards camera control visibility updates to LocketCameraControls."
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        LocketCameraControlVisibilityFingerprint.matchSingle().method.apply {
            addInstruction(
                0,
                "invoke-static {p0, p3}, $CAMERA_CONTROLS->onCameraControlVisibility(ZLjava/lang/Object;)V"
            )
        }
    }
}
