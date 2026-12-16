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
// Moment drafts.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import me.toidicakhia.patches.locket.LocketCaptureStateInitFingerprint
import me.toidicakhia.patches.locket.LocketCaptureViewModelInitFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnResumeFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketCameraControlsPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val DRAFT_STORE = "Lme/toidicakhia/extension/locket/camera/LocketDraftStore;"
private const val DRAFT_CONTROLLER =
    "Lme/toidicakhia/extension/locket/camera/LocketDraftController;"
private const val DRAFT_OVERLAY =
    "Lme/toidicakhia/extension/locket/camera/LocketDraftOverlay;"

@Suppress("unused")
val locketMomentDraftsPatch = bytecodePatch(
    name = "Moment drafts",
    description = "Saves captured photo and video moments locally so you can reload them into " +
        "the post-capture composer later. Manage saved drafts in Locket Extra.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch, locketCameraControlsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markMomentDraftsPatchApplied()V")
            addInstruction(2, "invoke-static {p0}, $DRAFT_STORE->init(Landroid/content/Context;)V")
        }

        LocketMainActivityOnResumeFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static {p0}, $DRAFT_OVERLAY->attach(Landroid/app/Activity;)V"
        )

        // Lpm2.<init>: regs=17, locals=11, paramRegs=6, p0=v11.
        // Use invoke-static/range {p0 .. p0} so register indices stay safe across versions
        // without requiring any scratch register.
        LocketCaptureViewModelInitFingerprint.matchSingle().method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (returnIndex < 0) {
                throw PatchException("CaptureViewModel constructor has no return-void.")
            }
            addInstruction(
                returnIndex,
                "invoke-static/range {p0 .. p0}, $DRAFT_CONTROLLER->onCaptureViewModelCreated(Ljava/lang/Object;)V"
            )
        }

        // Lem2.<init>: regs=20, locals=0, paramRegs=20, p0=v0.
        // Hook right before return-void after all fields (including d:Lma9;) are initialized.
        LocketCaptureStateInitFingerprint.matchSingle().method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (returnIndex < 0) {
                throw PatchException("CaptureState constructor has no return-void.")
            }
            addInstruction(
                returnIndex,
                "invoke-static/range {p0 .. p0}, $DRAFT_CONTROLLER->onCaptureStateUpdated(Ljava/lang/Object;)V"
            )
        }
    }
}
