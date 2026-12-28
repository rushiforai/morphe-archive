/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/LocketCameraPatches.kt
// Kotlin / Morphe Patcher 2.7 / Camera & Capture Studio patches (12 patches) for Locket 2.6.0

package app.zaxor.patches.locket.camera

import app.zaxor.patches.locket.shared.cameraBinding
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.settings.locketConfigReaderPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CAMERA
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketConstants.PACKAGE_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.jpegEncodingPolicy
import app.zaxor.patches.locket.shared.installCaptionLimitHook
import app.zaxor.patches.locket.shared.installMainActivityInputHook
import app.zaxor.patches.locket.shared.installPhotoFitHook
import app.zaxor.patches.locket.shared.installSilentShutterMediaSoundHook
import app.zaxor.patches.locket.shared.markLocketFeatureApplied

@Suppress("unused")
val locketInstantShutterPatch = bytecodePatch(
    name = "Locket Shorter Shutter Delay",
    description = "Skip the optional wait before capture. Focus can be less stable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketConfigReaderPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FAST_SHUTTER)
    }
}

@Suppress("unused")
val locketSilentCapturePatch = bytecodePatch(
    name = "Locket Mute Camera Sounds",
    description = "Mute camera sounds played through Android media sound controls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.SILENT_SHUTTER)
        installSilentShutterMediaSoundHook()
    }
}

@Suppress("unused")
val locketRearLensTrueSelfiePatch = bytecodePatch(
    name = "Locket Horizontal Photo Flip",
    description = "Mirror the selected photo horizontally in the studio.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.REAR_UNMIRROR)
    }
}

@Suppress("unused")
val locketCameraXZoomBarPatch = bytecodePatch(
    name = "Locket Ultra-Wide Lens",
    description = "Request the separate ultra-wide lens on supported devices.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketConfigReaderPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.ZOOM_BAR)
    }
}

@Suppress("unused")
val locketCameraZoomStopsPatch = bytecodePatch(
    name = "Locket Camera Zoom Stops",
    description = "Cycle through configured zoom ratios within the camera's available range.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Locket Widget",
        packageName = PACKAGE_LOCKET,
        appIconColor = 0xFFB800,
        targets = listOf(AppTarget(
            version = "2.6.2",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 688),
            minSdk = 32,
        )),
    ))
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        installLocketZoomStops()
        markLocketFeatureApplied(LocketFeatureId.ZOOM_TAP_STOPS)
    }
}

@Suppress("unused")
val locketExposureFocusHudPatch = bytecodePatch(
    name = "Locket Photo Brightness",
    description = "Lighten or darken a copy of a photo in the studio.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.EXPOSURE_FOCUS)
    }
}

@Suppress("unused")
val locketGridHorizonHudPatch = bytecodePatch(
    name = "Locket Camera Grid and Level",
    description = "Show a rule-of-thirds grid and a tilt indicator.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GRID_HORIZON)
    }
}

@Suppress("unused")
val locketSelfieFillLightPatch = bytecodePatch(
    name = "Locket Screen Fill Light",
    description = "Draw a warm light around the edges of the screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.SELFIE_FLASH)
    }
}

/** Shared so both volume-key patches can be applied without hooking the activity twice. */
private val locketVolumeKeyInputPatch = bytecodePatch {
    execute { installMainActivityInputHook() }
}

@Suppress("unused")
val locketVolumeShutterTimerPatch = bytecodePatch(
    name = "Locket Volume Key Countdown",
    description = "Uses either volume key in Locket to display a 3-second countdown without taking a photo.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch, locketVolumeKeyInputPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.VOLUME_TIMER)
    }
}

@Suppress("unused")
val locketLandscapePocketLockPatch = bytecodePatch(
    name = "Locket Viewfinder Rotation",
    description = "Allow the viewfinder to follow screen rotation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketConfigReaderPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.LANDSCAPE_POCKET)
    }
}

@Suppress("unused")
val locketHighClarityJpegPatch = bytecodePatch(
    name = "Locket JPEG Quality",
    description = "Use the JPEG compression quality selected in advanced settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(jpegEncodingPolicy)
    execute {
        markLocketFeatureApplied(LocketFeatureId.HQ_MEDIA)
    }
}

@Suppress("unused")
val locketGalleryMediaImporterPatch = bytecodePatch(
    name = "Locket Gallery Photo Studio",
    description = "Preview a gallery photo and save a JPEG copy up to 2048 px. No automatic posting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GALLERY_IMPORT)
    }
}

@Suppress("unused")
val locketCameraJpegLimitPatch = bytecodePatch(
    name = "Locket Camera JPEG Size Limit",
    description = "Limit camera JPEGs to 1600 pixels on the longest side.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Locket Widget",
        packageName = PACKAGE_LOCKET,
        appIconColor = 0xFFB800,
        targets = listOf(AppTarget(
            version = "2.6.2",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 688),
            minSdk = 32,
        )),
    ))
    category(CATEGORY_CAMERA)
    dependsOn(jpegEncodingPolicy)
    execute {
        installLocketCameraJpegLimit()
        markLocketFeatureApplied(LocketFeatureId.CAMERA_JPEG_LIMIT)
    }
}

@Suppress("unused")
val locketPocketShutterPatch = bytecodePatch(
    name = "Locket Pocket Shutter Protection",
    description = "Block camera taps when the proximity sensor detects a cover.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Locket Widget",
        packageName = PACKAGE_LOCKET,
        appIconColor = 0xFFB800,
        targets = listOf(AppTarget(
            version = "2.6.2",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 688),
            minSdk = 32,
        )),
    ))
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        installLocketPocketShutter()
        markLocketFeatureApplied(LocketFeatureId.POCKET_SHUTTER)
    }
}

@Suppress("unused")
val locketVolumeZoomPatch = bytecodePatch(
    name = "Locket Hardware Button Zoom",
    description = "Zoom the live camera with the phone's volume buttons.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Locket Widget",
        packageName = PACKAGE_LOCKET,
        appIconColor = 0xFFB800,
        targets = listOf(AppTarget(
            version = "2.6.2",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 688),
            minSdk = 32,
        )),
    ))
    category(CATEGORY_CAMERA)
    dependsOn(cameraBinding, locketVolumeKeyInputPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.VOLUME_ZOOM)
    }
}

@Suppress("unused")
val locketFullPhotoFitPatch = bytecodePatch(
    name = "Locket Full Photo Fit",
    description = "Place a gallery photo on a blurred square instead of cropping it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.PHOTO_FIT)
        installPhotoFitHook()
    }
}

@Suppress("unused")
val locketExtendedCaptionsPatch = bytecodePatch(
    name = "Locket Extended Captions",
    description = "Raise the caption limit to 1000 characters and 100 lines. The server may still reject it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.LONG_CAPTIONS)
        installCaptionLimitHook()
    }
}
