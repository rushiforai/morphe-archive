/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/AlwaysShowZoomButtonPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Always show camera zoom overlay button on every device
// Clean-room dynamic patch inspired by toidicakhia/morphe-app-patches PR #69 (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Attachment: `Home`'s `minZoom < neutralZoom` zoom-overlay visibility gate in HBC v96.
 * Mechanism: Guards the comparison result behind `RNFBConfigModule["minZoom"]` so devices whose
 * camera reports `minZoom == neutralZoom` (no ultra-wide lens) still display the camera zoom pill,
 * pairing cleanly with `Extended zoom tap stops` (`1x / 2x / 3x / 5x`).
 */
@Suppress("unused")
val alwaysShowZoomButtonPatch = patch(
    name = "Always show camera zoom button",
    description = "Shows Locket's camera zoom button on every Android device, even without an ultra-wide lens (pairs with Extended zoom tap stops). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.ALWAYS_SHOW_ZOOM_BUTTON)

        queueBundleMutations(
            "Always show camera zoom button",
            HermesMutation.AlwaysShowZoomButton(
                configKey = "minZoom",
            ),
        )
    }
}
