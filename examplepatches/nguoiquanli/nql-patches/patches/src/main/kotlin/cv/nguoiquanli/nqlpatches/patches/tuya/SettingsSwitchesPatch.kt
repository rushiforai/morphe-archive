/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package cv.nguoiquanli.nqlpatches.patches.tuya

import cv.nguoiquanli.nqlpatches.patches.tuya.shared.Feature
import cv.nguoiquanli.nqlpatches.patches.tuya.shared.featuresPatch
import cv.nguoiquanli.nqlpatches.patches.tuya.shared.register
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
/** A patch that lists the switch [feature] on the NQL Patches page in Settings. */
internal fun switchRow(feature: Feature) = patch {
    dependsOn(settingsSwitchesPatch)

    execute {
        register(feature)
    }
}

/** Smali that asks the extension whether the switch [key] is on, into [register]. */
internal fun switchOn(key: String, register: String) = """
    const-string $register, "$key"
    invoke-static { $register }, Lcv/nguoiquanli/nqlpatches/extension/tuya/Switches;->on(Ljava/lang/String;)Z
    move-result $register
"""

/**
 * Runs [smali] at the start of this method while the switch [key] is on, and the method as it was while it is off.
 * The check needs a register the method's own code doesn't read before writing: a local one when there is any, else
 * the last parameter when the method writes it before ever reading it. [smali] gets it as `v0`.
 */
internal fun MutableMethod.whenSwitchOn(key: String, smali: String) {
    val implementation = implementation!!
    val parameters = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2L else 1L }.toInt() +
        if (accessFlags and 0x8 == 0) 1 else 0
    val register = if (implementation.registerCount > parameters) 0 else (implementation.registerCount - 1).takeIf { last ->
        val first = implementation.instructions.firstOrNull { last in it.registers() }
        // The first instruction that touches it writes it, and reads nothing from it.
        first is OneRegisterInstruction && first.opcode.setsRegister() && first.registerA == last &&
            first.registers().drop(1).none { it == last }
    } ?: throw PatchException("Tuya Smart: $definingClass->$name has no free register")
    addInstructionsWithLabels(
        0,
        """
            ${switchOn(key, "v$register")}
            if-eqz v$register, :off
            ${smali.replace("v0", "v$register")}
        """,
        ExternalLabel("off", getInstruction(0)),
    )
}

/** The registers [this] instruction reads or writes. */
private fun Instruction.registers(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}
