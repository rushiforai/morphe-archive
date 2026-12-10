/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/CapCameraPhotoResolutionPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Cap VisionCamera default photo resolution fallback to FHD_4_3 (1440x1920)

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
 * VisionCamera's `usePhotoOutput()` falls back to `CommonResolutions.UHD_4_3` (3024x4032, 12MP+)
 * whenever Remote Config leaves `photo.resolution` unset. Replacing that fallback with
 * `CommonResolutions.FHD_4_3` (1440x1920) keeps the exact 4:3 framing while cutting intermediate
 * capture latency and bitmap RAM ~4x (explicit camera-config resolutions still take precedence).
 *
 * Inspired by toidicakhia/morphe-app-patches (GPL-3.0), integrated into Zaxor's single-pass HBC v96 session.
 */
@Suppress("unused")
val capCameraPhotoResolutionPatch = patch(
    name = "Cap camera photo resolution",
    description = "Caps VisionCamera's default photo output fallback at 1440x1920 (FHD_4_3) instead of 12MP+ UHD_4_3 for ~4x faster photo capture and lower RAM usage. [Patch-time only]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAP_CAMERA_PHOTO_RESOLUTION)

        queueBundleMutations(
            "Cap camera photo resolution",
            HermesMutation.CapCameraPhotoResolution,
        )
    }
}
