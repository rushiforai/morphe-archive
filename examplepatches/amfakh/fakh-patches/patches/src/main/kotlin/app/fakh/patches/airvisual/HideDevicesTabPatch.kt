/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.airvisual

import app.fakh.patches.airvisual.shared.Constants.COMPATIBILITY_AIRVISUAL
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The My Air pager counts the entries in its Places and Devices map. */
private val pageCountFingerprint = Fingerprint(
    definingClass = "Ldy3;",
    name = "a",
    returnType = "I",
    parameters = emptyList(),
)

private val defaultTabFingerprint = Fingerprint(
    definingClass = "Lcom/airvisual/ui/myair/MyAirFragment;",
    name = "setDefaultSelected",
    returnType = "V",
)

private val setupTabFingerprint = Fingerprint(
    definingClass = "Lcom/airvisual/ui/myair/MyAirFragment;",
    name = "setupTab",
    returnType = "V",
)

private val tabBindingFingerprint = Fingerprint(
    definingClass = "Lj82;",
    name = "b",
    returnType = "V",
    parameters = emptyList(),
)

@Suppress("unused")
val hideDevicesTabPatch = patch(
    name = "Hide Devices tab",
    description = "Removes the Devices tab and hides the tab bar in My Air, keeping Places selected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_AIRVISUAL)
    category("Navigation bar")

    execute {
        pageCountFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x1
                return p0
            """,
        )

        val selection = defaultTabFingerprint.method
        val instructions = selection.instructions.toList()
        val getter = instructions.withIndex().singleOrNull { (_, instruction) ->
            val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == "Lcom/airvisual/database/realm/Pref;" && call.name == "getMainTab"
        }?.index ?: throw PatchException("AirVisual: saved My Air tab not found.")
        val result = instructions.getOrNull(getter + 1)
        if (result?.opcode != Opcode.MOVE_RESULT || result !is OneRegisterInstruction) {
            throw PatchException("AirVisual: saved My Air tab result not found.")
        }
        selection.replaceInstruction(getter + 1, "const/4 v${result.registerA}, 0x0")

        val setup = setupTabFingerprint.method
        val tabLayout = setup.instructions.withIndex().singleOrNull { (_, instruction) ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IGET_OBJECT && field?.definingClass == "Lj82;" &&
                field.type == "Lcom/google/android/material/tabs/TabLayout;"
        } ?: throw PatchException("AirVisual: My Air tab layout not found.")
        // The layout is loaded into v0 and v1 is overwritten by the following binding lookup.
        setup.addInstructions(
            tabLayout.index + 1,
            """
                const/16 v1, 0x8
                invoke-virtual { v0, v1 }, Landroid/view/View;->setVisibility(I)V
            """,
        )

        // The profile binding otherwise makes the tab layout visible again.
        val binding = tabBindingFingerprint.method
        val visibility = binding.instructions.withIndex().singleOrNull { (_, instruction) ->
            val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == "Lhd7;" && call.name == "h" &&
                call.parameterTypes.map { it.toString() } == listOf("Landroid/view/View;", "Z")
        } ?: throw PatchException("AirVisual: My Air tab visibility binding not found.")
        binding.replaceInstruction(visibility.index, "nop")
    }
}
