/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/ProCameraStudioPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Pro-Mist Halation Bloom, Leica / 35mm Frames & Photobooth Studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensurePhotoPipelineHooked
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private val ALLOWED_PRO_MIST_MODES = setOf("off", "mist_1_8", "mist_1_4", "mist_1_2")
private val ALLOWED_ARCHIVAL_FRAMES = setOf("off", "leica_white", "leica_black", "film_35mm")

/**
 * Attachment: Shares idempotent `ensurePhotoPipelineHooked()` (`LocketPhotoProcessor`) +
 * built-in `LocketPhotoboothDialog` launched from Settings via `LocketResultActivity`.
 * Mechanism:
 * 1. Optional optical highlight-threshold Pro-Mist 1/8, 1/4, 1/2 glow/halation blended via SCREEN.
 * 2. Optional archival Leica White/Black metadata frame or 35mm Kodak Portra sprocket film strip.
 * 3. Built-in 2x2 / 1x2 / 4-Strip / Polaroid Duo Photobooth collage creator exporting 1440x1440px
 *    JPEGs directly to `DCIM/Locket`.
 */
@Suppress("unused")
val proCameraStudioPatch = patch(
    name = "Pro-Mist glow, Leica frames & Photobooth studio",
    description = "Adds optical Pro-Mist highlight bloom (1/8, 1/4, 1/2), Leica archival & 35mm Kodak film frames, and an interactive 2x2 / 4-Strip Photobooth collage studio. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val proMistBloom by stringOption(
        key = "proMistBloom",
        default = "off",
        values = mapOf(
            "Off (Default)" to "off",
            "Pro-Mist 1/8 (Subtle Glow)" to "mist_1_8",
            "Pro-Mist 1/4 (Dreamy)" to "mist_1_4",
            "Pro-Mist 1/2 (Cinema Halation)" to "mist_1_2",
        ),
        title = "Default Pro-Mist bloom",
        description = "Initial highlight halation bloom strength (live configurable in Settings).",
        required = false,
    ) { value -> value in ALLOWED_PRO_MIST_MODES }

    val archivalCameraFrame by stringOption(
        key = "archivalCameraFrame",
        default = "off",
        values = mapOf(
            "Off (Default)" to "off",
            "Leica White Archival" to "leica_white",
            "Leica Darkroom Black" to "leica_black",
            "35mm Kodak Film Strip" to "film_35mm",
        ),
        title = "Default archival camera frame",
        description = "Initial Leica or 35mm film border applied to captured/uploaded photos (live configurable).",
        required = false,
    ) { value -> value in ALLOWED_ARCHIVAL_FRAMES }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.PRO_CAMERA_STUDIO)

        val resolvedMist = (proMistBloom ?: "off").takeIf { it in ALLOWED_PRO_MIST_MODES } ?: "off"
        val resolvedFrame = (archivalCameraFrame ?: "off").takeIf { it in ALLOWED_ARCHIVAL_FRAMES } ?: "off"
        applyPatchDefaultInMainApplication(PatchOptionId.PRO_MIST_BLOOM, resolvedMist)
        applyPatchDefaultInMainApplication(PatchOptionId.ARCHIVAL_CAMERA_FRAME, resolvedFrame)

        ensurePhotoPipelineHooked()
    }
}
