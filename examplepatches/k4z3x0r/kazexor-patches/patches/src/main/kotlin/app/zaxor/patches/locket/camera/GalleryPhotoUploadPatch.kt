/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/GalleryPhotoUploadPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Clean-room still-photo gallery upload & Flash-button swap patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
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
 * Attachment:
 * - Native extension (`LocketGalleryPhotoUploader` + `LocketResultActivity` + `LocketPhotoProcessor`
 *   staged capture handoff + `LocketBridgeDispatcher` `"locket:gallery:pick"` route).
 * - HBC (`AlwaysOnTorchRewriter`: `onToggleFlash`, `CameraOverlayFlashButton`, `FallbackFlashButton`
 *   guarded by `RNFBConfigModule["ic_photo_library"]`).
 * Mechanism: Lets users pick a local still photo (image MIME types only) via Android's system Photo Picker
 * (zero storage permissions, zero paid/Gold entitlement tampering), applies active No-Crop / Live
 * Filter / LUT / Date Stamp finishing, stages it for Locket's review screen, and optionally
 * repurposes the camera Flash icon into a 1-tap Gallery picker while keeping long-press LED torch
 * intact.
 */
internal val galleryPhotoUploadPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(
        spoofFirebaseCertPatch,
        locketSettingsMenuPatch,
        alwaysOnTorchPatch,
        volumeZoomAndTimerPatch,
        liveCameraFiltersPatch,
    )

    val swapFlashButton by booleanOption(
        key = "swapFlashButton",
        default = false,
        title = "Swap Flash button to Gallery picker",
        description = "Repurpose the camera Flash icon tap into a 1-tap Gallery still-photo picker (long-pressing still toggles continuous LED torch).",
        required = false,
    )

    val autoOpenPreview by booleanOption(
        key = "autoOpenPreview",
        default = true,
        title = "Auto-open preview after picking photo",
        description = "Automatically trigger Locket's capture review screen once a gallery photo is selected.",
        required = false,
    )

    execute {
        val resolvedSwap = swapFlashButton ?: false
        val resolvedAutoShutter = autoOpenPreview ?: true
        markFeatureAppliedInMainApplication(PatchFeatureId.GALLERY_PHOTO_UPLOAD)
        applyPatchDefaultInMainApplication(PatchOptionId.SWAP_FLASH_TO_GALLERY, resolvedSwap.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.GALLERY_UPLOAD_AUTO_SHUTTER, resolvedAutoShutter.toString())
    }
}
