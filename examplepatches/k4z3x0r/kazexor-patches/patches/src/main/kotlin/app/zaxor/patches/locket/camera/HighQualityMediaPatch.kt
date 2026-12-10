/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/HighQualityMediaPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget High-resolution media & crisp timeline patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.installVideoTransformerAndEncoderHooks
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Attachment: `androidUploadThumbnailImageQuality`, `androidUploadThumbnailImageSize`,
 * `androidUseThumbnailsInTimeline`, `getAndroidCameraVideoRecordingConfig`, and `takeSnapshot` temp saver.
 * Mechanism: Guards JPEG/WebP upload quality at 1.0, raises photo upload dimension & camera video
 * capture resolution/duration, disables timeline thumbnail downscaling, and removes lossy 85%
 * intermediate snapshot compression.
 * Constraint: Values bounded to valid camera/encoder ceilings; toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val highQualityMediaPatch = patch(
    name = "High-quality media",
    description = "Uploads high-quality photos (92% WebP/JPEG, 1440px+), unlocks 1080p extended camera video recording, and loads full-res photos in History. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val imageUploadSizePx by intOption(
        key = "imageUploadSizePx",
        default = 2160,
        values = mapOf(
            "1020 px (Stock)" to 1020,
            "1440 px (HD+)" to 1440,
            "1920 px (Full HD)" to 1920,
            "2160 px (4K XL — Default, <= 92% quality)" to 2160,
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
        ),
        title = "Max camera video duration (s)",
        description = "Maximum camera video recording length in seconds (3–60 s).",
        required = true,
    ) { value -> value != null && value in 3..60 }

    val videoBitrateKbps by intOption(
        key = "videoBitrateKbps",
        default = 0,
        values = mapOf(
            "Auto (Adaptive)" to 0,
            "600 kbps (Tiny / 60s)" to 600,
            "1000 kbps (Balanced)" to 1000,
            "1500 kbps (Crisp)" to 1500,
            "2500 kbps (High)" to 2500,
            "4000 kbps (Ultra)" to 4000,
        ),
        title = "Video upload bitrate (kbps)",
        description = "0 = Smart adaptive upload budget (default), or 600–6000 kbps custom Media3 encoder target (live customizable in Settings).",
        required = false,
    ) { value -> value == null || value == 0 || value in 600..6000 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HIGH_QUALITY_MEDIA)
        installVideoTransformerAndEncoderHooks()

        val imgPx = imageUploadSizePx ?: 1440
        val qualityPct = imageUploadQualityPercent ?: 92
        val vidPx = videoResolutionPx ?: 1080
        val durSec = maxRecordingSeconds ?: 15
        val bitrateKbps = (videoBitrateKbps ?: 0).let { if (it == 0) 0 else it.coerceIn(600, 6000) }
        if (imgPx !in 1020..2160) {
            throw PatchException("imageUploadSizePx must be in 1020..2160 (got $imgPx).")
        }
        if (qualityPct !in 80..100) {
            throw PatchException("imageUploadQualityPercent must be in 80..100 (got $qualityPct).")
        }
        if (vidPx !in 720..2160) {
            throw PatchException("videoResolutionPx must be in 720..2160 (got $vidPx).")
        }
        if (durSec !in 3..60) {
            throw PatchException("maxRecordingSeconds must be in 3..60 (got $durSec).")
        }

        applyPatchDefaultInMainApplication(PatchOptionId.HQ_IMAGE_SIZE_PX, imgPx.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.HQ_IMAGE_QUALITY_PCT, qualityPct.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.HQ_VIDEO_RESOLUTION_PX, vidPx.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.HQ_MAX_RECORDING_SEC, durSec.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.HQ_VIDEO_BITRATE_KBPS, bitrateKbps.toString())

        queueBundleMutations(
            "High-quality media",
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
            HermesMutation.UpgradeCameraQualityAndVideoConfig(
                configKey = "android_use_thumbnails_in_timeline",
                videoResolutionPx = vidPx,
                maxDurationMs = durSec * 1000,
            ),
        )
    }
}
