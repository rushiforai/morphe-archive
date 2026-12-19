/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/LocketCameraPatches.kt
// Kotlin / Morphe Patcher 2.7 / Independent Camera & Capture Studio patches (12 patches) for Locket 2.6.0

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CAMERA
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.installJpegCompressionAndExifHook
import app.zaxor.patches.locket.shared.installMainActivityInputHook
import app.zaxor.patches.locket.shared.installSilentShutterMediaSoundHook
import app.zaxor.patches.locket.shared.markLocketFeatureApplied

@Suppress("unused")
val locketInstantShutterPatch = bytecodePatch(
    name = "Locket Instant Zero-Lag Shutter",
    description = "Reduces camera shutter response delay and guards against accidental double-taps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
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
    name = "Locket Rear Lens Default & True Selfie",
    description = "Defaults viewfinder startup to the rear camera and keeps front-camera selfies unmirrored.",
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
    name = "Locket CameraX Zoom Stops & Bar",
    description = "Adds customizable 0.5x–5x tap zoom stops and smooth CameraX zoom transitions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.ZOOM_BAR)
    }
}

@Suppress("unused")
val locketExposureFocusHudPatch = bytecodePatch(
    name = "Locket Exposure EV & Focus Ring HUD",
    description = "Exposes live exposure compensation controls, focus reticle feedback, and low-light boost.",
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
    description = "Maps hardware volume keys to shutter or zoom and adds 3s/5s/10s self-timer countdowns.",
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
    name = "Locket Landscape Capture & Pocket Lock",
    description = "Allows landscape camera orientation and protects against accidental pocket shutter presses.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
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
    name = "Locket Gallery Photo & Video Importer",
    description = "Imports gallery photos, MP4 clips, and Motion Photo videos with optional no-crop framing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GALLERY_IMPORT)
    }
}
