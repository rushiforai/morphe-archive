// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/FasterPhotoFallbackPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Speed-first VisionCamera fallback + live JPEG quality control
//
// Upstream inspiration & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (VisionCamera speed-first qualityPrioritization fallback concept)
// - k4z3x0r/kazexor-patches (single-pass HBC v96 + live PhotoOutputOptions.getQuality() control)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_PATCHES_SETTINGS_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private val photoOutputGetQualityFingerprint = Fingerprint(
    definingClass = "Lcom/margelo/nitro/camera/PhotoOutputOptions;",
    name = "getQuality",
    parameters = emptyList(),
    returnType = "D",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Attachment:
 * - VisionCamera `usePhotoOutput()` fallback `qualityPrioritization` inside HBC v96.
 * - `com.margelo.nitro.camera.PhotoOutputOptions.getQuality()D` (native DEX hook).
 * Mechanism: Guards VisionCamera's fallback `qualityPrioritization` (`"balanced"` -> `"speed"`,
 * enabling CameraX ZSL fastest capture) behind `RNFBConfigModule["qualityPrioritization"]` (live
 * synced via `CommandChannel` on toggle / Master Pause) and hooks `PhotoOutputOptions.getQuality()`
 * so camera capture JPEG quality can be tuned live from Locket Patches Settings (60–100%, default 85%).
 * Constraint: Requires `>= 2` local registers on `PhotoOutputOptions.getQuality()`; live toggleable
 * in Locket Patches Settings (default ON).
 */
@Suppress("unused")
val fasterPhotoFallbackPatch = patch(
    name = "Faster photo fallback",
    description = "Uses speed-first ZSL camera capture when Remote Config omits photo tuning and adds a live JPEG quality control (60–100%) on VisionCamera's PhotoOutputOptions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
    ) { value -> value == null || value in 60..100 }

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
        getQualityMethod.addInstructions(
            0,
            """
                invoke-static {}, $LOCKET_PATCHES_SETTINGS_CLASS->isCameraFallbackJpegQualityOverridden()Z
                move-result v0
                if-eqz v0, :lp_stock_photo_quality
                invoke-static {}, $LOCKET_PATCHES_SETTINGS_CLASS->getCameraFallbackJpegQuality()D
                move-result-wide v0
                return-wide v0
                :lp_stock_photo_quality
            """.trimIndent(),
        )

        queueBundleMutations(
            "Faster photo fallback",
            HermesMutation.FasterPhotoFallback(configKey = "qualityPrioritization"),
        )
    }
}
