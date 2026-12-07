// patches/src/main/kotlin/app/zaxor/patches/locket/camera/FasterPhotoFallbackPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Speed-first VisionCamera fallback + live JPEG quality control

package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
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
 * Switches VisionCamera's `usePhotoOutput()` fallback `qualityPrioritization` from `"balanced"` to
 * `"speed"` (enabling CameraX ZSL fastest capture) and hooks `PhotoOutputOptions.getQuality()` so
 * camera capture JPEG quality can be tuned LIVE from Zaxor Locket Settings (60–100%, default 85%).
 *
 * Inspired by toidicakhia/morphe-app-patches (GPL-3.0), upgraded for single-pass HBC v96 + live Settings.
 */
@Suppress("unused")
val fasterPhotoFallbackPatch = patch(
    name = "Faster photo fallback",
    description = "Uses speed-first ZSL camera capture when Remote Config omits photo tuning and adds a live JPEG quality control (60–100%) on VisionCamera's PhotoOutputOptions. [Toggle in Settings: Live]",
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

        queueBundleMutations(
            "Faster photo fallback",
            HermesMutation.FasterPhotoFallback,
        )
    }
}
