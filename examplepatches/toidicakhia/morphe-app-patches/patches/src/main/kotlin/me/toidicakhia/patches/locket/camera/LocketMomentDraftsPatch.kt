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
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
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
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch, locketCameraControlsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markMomentDraftsPatchApplied()V")
            addInstruction(2, "invoke-static/range {p0 .. p0}, $DRAFT_STORE->init(Landroid/content/Context;)V")
        }

        LocketMainActivityOnResumeFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static/range {p0 .. p0}, $DRAFT_OVERLAY->attach(Landroid/app/Activity;)V")

        // Lfn2.<init>: use invoke-static/range {p0 .. p0} so register indices stay safe
        // across versions without requiring any scratch register.
        LocketCaptureViewModelInitFingerprint.matchSingle().method.apply {
            val returnIndex = lastReturnVoidIndex(this, "CaptureViewModel.<init>")
            addInstruction(returnIndex,
                "invoke-static/range {p0 .. p0}, $DRAFT_CONTROLLER->onCaptureViewModelCreated(Ljava/lang/Object;)V")
        }

        // Lum2.<init>: hook right before return-void after all fields (including d:Lsb9;) are initialized.
        LocketCaptureStateInitFingerprint.matchSingle().method.apply {
            val returnIndex = lastReturnVoidIndex(this, "CaptureState.<init>")
            addInstruction(returnIndex,
                "invoke-static/range {p0 .. p0}, $DRAFT_CONTROLLER->onCaptureStateUpdated(Ljava/lang/Object;)V")
        }
    }
}
