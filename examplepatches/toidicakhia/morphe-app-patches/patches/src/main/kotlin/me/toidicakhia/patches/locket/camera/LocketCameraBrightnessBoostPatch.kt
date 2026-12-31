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
package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketHomePageContentFingerprint
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val BOOST = "Lme/toidicakhia/extension/locket/camera/LocketBrightnessBoost;"

@Suppress("unused")
val locketCameraBrightnessBoostPatch = patch(
    name = "Auto-Brightness Boost on Camera Open",
    description = "Sets a chosen screen brightness while composing in the camera and restores the previous level on exit.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketSettingsInitPatch, locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, $SETTINGS->markCameraBrightnessBoostPatchApplied()V")
        LocketMainActivityOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static/range {p0 .. p0}, $BOOST->install(Landroid/app/Activity;)V")

        // Lyu7.d boxes isCameraFocused immediately before the Camera page branch.
        // Insert after the following sget so the History bridge's adjacent-instruction
        // check still holds regardless of patch order.
        val method = LocketHomePageContentFingerprint.matchSingle().method
        val insns = method.instructions.toList()
        val branchIndex = insns.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT &&
                (it as? ReferenceInstruction)?.reference?.toString() == "Lyu7;->b:Lct4;"
        }
        if (branchIndex < 2) throw PatchException("Camera focus branch not found in Lyu7.d")
        val boxIndex = (maxOf(0, branchIndex - 4) until branchIndex).lastOrNull {
            insns[it].opcode == Opcode.INVOKE_STATIC &&
                (insns[it] as? ReferenceInstruction)?.reference?.toString() ==
                "Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;"
        } ?: throw PatchException("Camera focus boolean not found in Lyu7.d")
        val focusRegister = (insns[boxIndex] as FiveRegisterInstruction).registerC
        if (focusRegister > 15) throw PatchException("Camera focus register exceeds invoke-static range")
        val branchRegister = (insns[branchIndex] as OneRegisterInstruction).registerA
        if (branchRegister == focusRegister) throw PatchException("Camera focus register overwritten before hook")
        method.addInstruction(branchIndex + 1,
            "invoke-static/range {v$focusRegister .. v$focusRegister}, $BOOST->onCameraFocusChanged(Z)V")
    }
}
