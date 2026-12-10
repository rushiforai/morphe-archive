/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/CameraRollHomePreviewPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock live Camera Roll thumbnail preview on home screen

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Enables Locket's hidden `androidCameraRollHomePreviewEnabled` Remote Config gate so the home
 * camera screen displays a live preview thumbnail of the latest photo in your Camera Roll.
 */
@Suppress("unused")
val cameraRollHomePreviewPatch = patch(
    name = "Camera roll home preview",
    description = "Unlocks the live thumbnail preview of your latest Camera Roll photo on Locket's home camera screen. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAMERA_ROLL_HOME_PREVIEW)

        queueBundleMutations(
            "Camera roll home preview",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidCameraRollHomePreviewEnabled",
                configKey = "android_camera_roll_home_preview",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
