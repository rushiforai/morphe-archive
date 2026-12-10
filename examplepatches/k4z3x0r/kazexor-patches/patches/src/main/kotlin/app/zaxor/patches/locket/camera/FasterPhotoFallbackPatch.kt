/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/FasterPhotoFallbackPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / VisionCamera live JPEG quality control + opt-in ZSL speed fallback

package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_PATCHES_SETTINGS_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations
import com.android.tools.smali.dexlib2.AccessFlags

private val photoOutputGetQualityFingerprint = Fingerprint(
    definingClass = "Lcom/margelo/nitro/camera/PhotoOutputOptions;",
    name = "getQuality",
    parameters = emptyList(),
    returnType = "D",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Hooks `PhotoOutputOptions.getQuality()` so camera capture JPEG quality can be tuned LIVE from
 * Zaxor Locket Settings (60–100%, default 85%), while keeping VisionCamera's safe `"balanced"`
 * (`CAPTURE_MODE_MINIMIZE_LATENCY`) capture prioritization by default.
 *
 * Opt-in `enableZslCapture` can additionally switch `usePhotoOutput()` fallback `qualityPrioritization`
 * from `"balanced"` to `"speed"` (`CAPTURE_MODE_ZERO_SHUTTER_LAG`); left disabled by default because
 * Android 15–17 multi-lens Camera2 HALs (e.g. OnePlus/ColorOS) can freeze or black out zoomed Photo
 * preview when ZSL attaches a private reprocessing stream to Photo mode (Issue #32).
 *
 * Inspired by toidicakhia/morphe-app-patches (GPL-3.0), upgraded for single-pass HBC v96 + live Settings.
 */
@Suppress("unused")
val fasterPhotoFallbackPatch = patch(
    name = "Faster photo fallback",
    description = "Adds live JPEG quality control (60–100%) on VisionCamera's PhotoOutputOptions while keeping safe low-latency capture by default (opt-in ZSL speed mode available). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val defaultCameraJpegQuality by intOption(
        key = "defaultCameraJpegQuality",
        default = 85,
        values = mapOf(
            "75% (Fastest / smallest)" to 75,
            "85% (Default — balanced)" to 85,
            "92% (High quality)" to 92,
            "100% (Maximum)" to 100,
        ),
        title = "Default camera JPEG quality (%)",
        description = "Initial live JPEG quality returned by PhotoOutputOptions.getQuality() (60–100%).",
        required = false,
    ) { value -> value != null && value in 60..100 }

    val enableZslCapture by booleanOption(
        key = "enableZslCapture",
        default = false,
        title = "Enable ZSL speed-first capture (experimental)",
        description = "Switches VisionCamera photo fallback from 'balanced' (MINIMIZE_LATENCY) to 'speed' (ZERO_SHUTTER_LAG). Keep OFF on Android 15–17 multi-lens devices (e.g. OnePlus/ColorOS) to prevent zoomed Photo preview freezes.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FASTER_PHOTO_FALLBACK)

        val qualityPct = (defaultCameraJpegQuality ?: 85).coerceIn(60, 100)
        applyPatchDefaultInMainApplication(PatchOptionId.CAMERA_JPEG_QUALITY_PCT, qualityPct.toString())

        val getQualityMethod = photoOutputGetQualityFingerprint.method
        if (getQualityMethod.localRegisterCount() < 2) {
            throw PatchException(
                "PhotoOutputOptions.getQuality() needs >= 2 local registers for live JPEG quality hook.",
            )
        }
        getQualityMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $LOCKET_PATCHES_SETTINGS_CLASS->isCameraFallbackJpegQualityOverridden()Z
                move-result v0
                if-eqz v0, :zaxor_stock_photo_quality
                invoke-static {}, $LOCKET_PATCHES_SETTINGS_CLASS->getCameraFallbackJpegQuality()D
                move-result-wide v0
                return-wide v0
                :zaxor_stock_photo_quality
            """.trimIndent(),
        )

        if (enableZslCapture == true) {
            queueBundleMutations(
                "Faster photo fallback",
                HermesMutation.FasterPhotoFallback,
            )
        }
    }
}
