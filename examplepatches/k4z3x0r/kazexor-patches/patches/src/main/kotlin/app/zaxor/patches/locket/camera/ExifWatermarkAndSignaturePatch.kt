/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/ExifWatermarkAndSignaturePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Real EXIF camera metadata & corner photography signature

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private val ALLOWED_SIGNATURE_STYLES = setOf("off", "minimal_mono", "leica_pill", "film_script")
private val ALLOWED_SIGNATURE_POSITIONS = setOf("bottom_left", "top_left", "top_right")

/**
 * Attachment: Extends `LocketPhotoProcessor` via `proCameraStudioPatch` and mounts
 * `LocketSignatureDialog` inside Settings.
 * Mechanism: Reads genuine Android `ExifInterface` lens/exposure metadata and normalized
 * `Build.MODEL` for Leica/35mm archival frames, plus optional corner-safe custom signatures.
 */
@Suppress("unused")
val exifWatermarkAndSignaturePatch = patch(
    name = "Real EXIF camera metadata & signature",
    description = "Replaces static Leica/35mm header text with real device model & EXIF lens specs (focal length, aperture, ISO) plus optional corner photography signature. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, proCameraStudioPatch)

    val realExifMeta by booleanOption(
        key = "realExifMeta",
        default = true,
        title = "Use real EXIF & device metadata on archival frames",
        description = "Prints real device model, focal length, aperture and ISO on Leica/35mm borders.",
        required = false,
    )

    val signatureStyle by stringOption(
        key = "signatureStyle",
        default = "off",
        values = mapOf(
            "Off (Default)" to "off",
            "Minimal Mono" to "minimal_mono",
            "Leica Red-Dot Pill" to "leica_pill",
            "Film Signature Script" to "film_script",
        ),
        title = "Default corner signature style",
        description = "Optional corner-safe signature overlay rendered even without a frame.",
        required = false,
    ) { value -> value in ALLOWED_SIGNATURE_STYLES }

    val signaturePosition by stringOption(
        key = "signaturePosition",
        default = "top_left",
        values = mapOf(
            "Top Left (Default)" to "top_left",
            "Top Right" to "top_right",
            "Bottom Left (Above Caption)" to "bottom_left",
        ),
        title = "Default signature corner position",
        description = "Corner placement for photo signature (top-left avoids caption bar and date stamp).",
        required = false,
    ) { value -> value in ALLOWED_SIGNATURE_POSITIONS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.EXIF_WATERMARK_SIGNATURE)
        val resolvedStyle = (signatureStyle ?: "off").takeIf { it in ALLOWED_SIGNATURE_STYLES } ?: "off"
        val resolvedPos = (signaturePosition ?: "top_left").takeIf { it in ALLOWED_SIGNATURE_POSITIONS } ?: "top_left"
        applyPatchDefaultInMainApplication(PatchOptionId.EXIF_REAL_DEVICE_META, (realExifMeta ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.PHOTO_SIGNATURE_STYLE, resolvedStyle)
        applyPatchDefaultInMainApplication(PatchOptionId.PHOTO_SIGNATURE_POSITION, resolvedPos)
    }
}
