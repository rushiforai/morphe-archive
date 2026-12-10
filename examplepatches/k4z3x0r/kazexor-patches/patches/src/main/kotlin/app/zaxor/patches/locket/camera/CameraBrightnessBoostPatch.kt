/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/CameraBrightnessBoostPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live max screen brightness boost + viewfinder sun toggle

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.MAIN_ACTIVITY_CLASS
import app.zaxor.patches.locket.shared.PREVIEW_VIEW_MANAGER_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.ensureMainActivityTouchHooked
import app.zaxor.patches.locket.shared.ensurePreviewGridDrawableHooked
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Adds a 1-tap max screen brightness boost (night selfie fill-light / QR scanner helper) inside
 * both Zaxor Locket Settings and the frosted camera viewfinder drawer (`^` -> Sun icon).
 */
@Suppress("unused")
val cameraBrightnessBoostPatch = patch(
    name = "Camera brightness boost",
    description = "Adds a 1-tap max screen brightness boost (selfie fill-light / QR helper) in Settings and the camera viewfinder drawer. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAMERA_BRIGHTNESS_BOOST)

        ensurePreviewGridDrawableHooked(mutableClassDefBy(PREVIEW_VIEW_MANAGER_CLASS))
        ensureMainActivityTouchHooked(mutableClassDefBy(MAIN_ACTIVITY_CLASS))
    }
}
