/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/ForceJpegUploadsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Force pure JPEG uploads instead of Android WebP down-conversion

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.LocketPolicyKernel

/**
 * Attachment: `androidUploadUseWebpThumbnail` (`func#16905`, referenced by Moment image upload,
 * thumbnail generation, and profile picture upload).
 * Mechanism: Guards `androidUploadUseWebpThumbnail()` behind `RNFBConfigModule` flag
 * `"android_upload_use_webp_thumbnail"` returning `false` when active so Locket Android uses
 * `ImageManipulator.SaveFormat.JPEG` (`.jpg`) matching iOS Locket instead of lossy WebP.
 */
internal val forceJpegUploadsPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindHermesPolicy(
            featureId = PatchFeatureId.FORCE_JPEG_UPLOADS,
            label = "High-clarity JPEG upload encoder",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidUploadUseWebpThumbnail",
                configKey = "android_upload_use_webp_thumbnail",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
        )
    }
}
