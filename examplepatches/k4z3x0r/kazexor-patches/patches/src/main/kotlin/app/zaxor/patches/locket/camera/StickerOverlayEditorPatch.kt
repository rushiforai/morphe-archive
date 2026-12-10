/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/StickerOverlayEditorPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Interactive Film/VN Stickers & SAF Transparent PNG Editor

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Unlocks `LocketStickerEngine` inside `LocketPhotoEditorDialog`: 12 built-in Film & VN badge
 * stickers plus SAF transparent PNG cutout import with interactive 2-finger pinch-to-scale,
 * rotation, drag positioning, and full undo history.
 */
@Suppress("unused")
val stickerOverlayEditorPatch = patch(
    name = "Interactive Sticker & Transparent PNG Editor",
    description = "Upgrades Photo Editor with 12 Film/VN stickers plus SAF transparent PNG cutout import supporting drag, 2-finger pinch scale, and rotation before saving to DCIM/Locket. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, doodleBlurEditorPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.STICKER_OVERLAY_EDITOR)
    }
}
