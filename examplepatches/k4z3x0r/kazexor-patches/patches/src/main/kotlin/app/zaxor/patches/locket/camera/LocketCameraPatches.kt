/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/LocketCameraPatches.kt
// Kotlin / Morphe Patcher 2.7 / Camera & Capture Studio patches (12 patches) for Locket 2.6.0

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.settings.locketConfigReaderPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CAMERA
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.installJpegCompressionAndExifHook
import app.zaxor.patches.locket.shared.installMainActivityInputHook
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
    name = "Locket Silent Capture & Shutter Sounds",
    description = "Intercepts MediaActionSound shutter tones so captures stay silent or use subtle click profiles.",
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
    name = "Locket Viewfinder Grid & Horizon Level",
    description = "Overlays 3x3 / golden-ratio composition grids and a real-time tilt horizon indicator.",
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
val locketTorchMicControlPatch = bytecodePatch(
    name = "Locket Torch Hold & Viewfinder Mic Mute",
    description = "Keeps the rear LED torch on while framing and provides a quick microphone mute switch for video.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.TORCH_MIC)
    }
}

@Suppress("unused")
val locketSelfieFillLightPatch = bytecodePatch(
    name = "Locket Selfie Screen Fill Light",
    description = "Adds warm front-screen fill light for night selfies and boosts outdoor viewfinder brightness.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.SELFIE_FLASH)
    }
}

@Suppress("unused")
val locketVolumeShutterTimerPatch = bytecodePatch(
    name = "Locket Volume Shutter & Self-Timer",
    description = "Uses either volume key in Locket to display a 3-second countdown without taking a photo.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.VOLUME_TIMER)
        installMainActivityInputHook()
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
    name = "Locket High-Clarity 92% JPEG Pipeline",
    description = "Raises capture photo clarity and preserves crisp 92% JPEG upload encoding.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.HQ_MEDIA)
        installJpegCompressionAndExifHook()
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
