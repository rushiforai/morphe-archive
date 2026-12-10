/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/DoodleBlurEditorPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Interactive Doodle, Privacy Mosaic Blur & Stamp Studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Attachment: Mounts `LocketPhotoEditorDialog` in Settings and Drafts Studio using
 * `LocketResultActivity` for Android 15-safe SAF gallery picking.
 * Mechanism: Native Canvas touch editor offering 8-color freehand doodle brush, real block-average
 * mosaic privacy blur brush (for faces/plates), text stamps, undo stack, and DCIM/Locket export.
 */
@Suppress("unused")
val doodleBlurEditorPatch = patch(
    name = "Doodle & privacy mosaic blur studio",
    description = "Built-in touch photo editor to freehand draw, mosaic-blur sensitive faces or license plates, add text stamps & save straight to DCIM/Locket. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val mosaicBlockPx by intOption(
        key = "mosaicBlockPx",
        default = 24,
        title = "Default privacy mosaic block size (px)",
        description = "Pixelation block size for the privacy blur brush (12..48 px).",
        required = false,
    ) { value -> value != null && value in 12..48 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.DOODLE_BLUR_EDITOR)
        val resolvedBlock = (mosaicBlockPx ?: 24).coerceIn(12, 48)
        applyPatchDefaultInMainApplication(PatchOptionId.EDITOR_MOSAIC_BLOCK_PX, resolvedBlock.toString())
    }
}
