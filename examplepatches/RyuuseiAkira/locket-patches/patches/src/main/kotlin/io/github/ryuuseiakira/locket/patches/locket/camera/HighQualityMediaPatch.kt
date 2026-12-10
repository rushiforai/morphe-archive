// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/HighQualityMediaPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget High-resolution media, JPEG uploads & crisp timeline patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (androidUploadUseWebpThumbnail Remote Config guard concept)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.installVideoTransformerAndEncoderHooks
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `androidUploadThumbnailImageQuality`, `androidUploadThumbnailImageSize`,
 * `androidUseThumbnailsInTimeline`, `androidUploadUseWebpThumbnail`,
 * `getAndroidCameraVideoRecordingConfig`, and `takeSnapshot` temp saver.
 * Mechanism: Guards JPEG/WebP upload quality, raises photo upload dimension & camera video
 * capture resolution/duration, forces universal JPEG uploads instead of Android WebP down-conversion,
 * disables timeline thumbnail downscaling, and removes lossy 85% intermediate snapshot compression.
 * Constraint: Values bounded to valid camera/encoder ceilings; toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val highQualityMediaPatch = patch(
    name = "High-quality media & JPEG uploads",
    description = "Uploads high-quality universal JPEG photos (92%, 1440px+; disables Android WebP down-conversion), unlocks 1080p extended camera video recording, and loads full-res photos in History. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val imageUploadSizePx by intOption(
        key = "imageUploadSizePx",
        default = 1440,
        values = mapOf(
            "1020 px (Stock)" to 1020,
            "1440 px (Default)" to 1440,
            "1920 px (Full HD)" to 1920,
            "2160 px (4K — use <= 92% quality)" to 2160,
        ),
        title = "Photo upload size (px)",
        description = "Square upload resolution for captured and gallery Moment photos (1020–2160 px). Note: 2160 px requires <= 92% quality to stay within Locket's storage upload limit.",
        required = true,
    ) { value -> value != null && value in 1020..2160 }

    val imageUploadQualityPercent by intOption(
        key = "imageUploadQualityPercent",
        default = 92,
        values = mapOf(
            "83% (Stock)" to 83,
            "90% (Safe for 2160px / 4K)" to 90,
            "92% (Default)" to 92,
            "95% (High — 1440px–1920px)" to 95,
            "100% (Max — may fail above 1440px)" to 100,
        ),
        title = "Photo upload quality (%)",
        description = "WebP/JPEG compression quality for Moment uploads (80–100%). 100% at 2160px exceeds Locket's storage file-size limit; 90–92% keeps 4K uploads working cleanly.",
        required = true,
    ) { value -> value != null && value in 80..100 }

    val videoResolutionPx by intOption(
        key = "videoResolutionPx",
        default = 1080,
        values = mapOf(
            "720p (Stock)" to 720,
            "1080p (Default)" to 1080,
            "1440p (2K)" to 1440,
            "2160p (4K)" to 2160,
        ),
        title = "Camera video resolution (px)",
        description = "Target resolution for in-app camera video recording (720–2160 px).",
        required = true,
    ) { value -> value != null && value in 720..2160 }

    val maxRecordingSeconds by intOption(
        key = "maxRecordingSeconds",
        default = 15,
        values = mapOf(
            "10 s (Stock Gold)" to 10,
            "15 s (Default)" to 15,
            "30 s" to 30,
            "60 s" to 60,
            "90 s" to 90,
            "120 s" to 120,
        ),
        title = "Max camera video duration (s)",
        description = "Maximum camera video recording length in seconds (3–120 s).",
        required = true,
    ) { value -> value != null && value in 3..120 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HIGH_QUALITY_MEDIA)
        markFeatureAppliedInMainApplication(PatchFeatureId.FORCE_JPEG_UPLOADS)
        installVideoTransformerAndEncoderHooks()

        val imgPx = imageUploadSizePx ?: 1440
        val qualityPct = imageUploadQualityPercent ?: 92
        val vidPx = videoResolutionPx ?: 1080
        val durSec = maxRecordingSeconds ?: 15
        if (imgPx !in 1020..2160) {
            throw PatchException("imageUploadSizePx must be in 1020..2160 (got $imgPx).")
        }
        if (qualityPct !in 80..100) {
            throw PatchException("imageUploadQualityPercent must be in 80..100 (got $qualityPct).")
        }
        if (vidPx !in 720..2160) {
            throw PatchException("videoResolutionPx must be in 720..2160 (got $vidPx).")
        }
        if (durSec !in 3..120) {
            throw PatchException("maxRecordingSeconds must be in 3..120 (got $durSec).")
        }

        applyPatchDefaultInMainApplication(PatchOptionId.HQ_IMAGE_SIZE_PX, imgPx.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.HQ_IMAGE_QUALITY_PCT, qualityPct.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.HQ_VIDEO_RESOLUTION_PX, vidPx.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.HQ_MAX_RECORDING_SEC, durSec.toString())

        queueBundleMutations(
            "High-quality media & JPEG uploads",
            HermesMutation.GuardDoubleWithRNFBConfig(
                functionName = "androidUploadThumbnailImageQuality",
                configKey = "android_use_thumbnails_in_timeline",
                doubleValue = qualityPct / 100.0,
                valueKey = "android_upload_thumbnail_image_quality",
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidUploadThumbnailImageSize",
                configKey = "android_use_thumbnails_in_timeline",
                intValue = imgPx,
                valueKey = "android_upload_thumbnail_image_size",
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidUseThumbnailsInTimeline",
                configKey = "android_use_thumbnails_in_timeline",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidUploadUseWebpThumbnail",
                configKey = "android_upload_use_webp_thumbnail",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.UpgradeCameraQualityAndVideoConfig(
                configKey = "android_use_thumbnails_in_timeline",
                videoResolutionPx = vidPx,
                maxDurationMs = durSec * 1000,
            ),
        )
    }
}
