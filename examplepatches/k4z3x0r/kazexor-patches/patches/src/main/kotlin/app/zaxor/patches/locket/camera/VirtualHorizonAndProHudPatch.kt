/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/VirtualHorizonAndProHudPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Leica Virtual Horizon Spirit Level, Live DSLR Telemetry Strip & VisionCamera 5 Debug Overlay

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Adds a zero-permission Leica/iOS-style virtual horizon spirit level (`TYPE_GRAVITY` /
 * `TYPE_ACCELEROMETER`, active only while viewfinder is attached), an optional real-time DSLR
 * telemetry strip (`ISO · Shutter · f/ · mm`), and an optional unlock for Locket's hidden native
 * VisionCamera 5 `CameraDeviceDebugOverlay` (`useCameraDebugOverlayEnabled`).
 */
@Suppress("unused")
val virtualHorizonAndProHudPatch = patch(
    name = "Virtual horizon level & live sensor HUD",
    description = "Draws a zero-permission Leica/iOS tilt horizon spirit level (snaps Gold at 0°/90°), optional live ISO/shutter/aperture HUD strip, and optional VisionCamera 5 native debug overlay unlock. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, cameraExposureAndFocusPatch)

    val showHorizonLevel by booleanOption(
        key = "showHorizonLevel",
        default = true,
        title = "Show virtual horizon spirit level",
        description = "Draws a minimal center tilt line over the viewfinder that snaps Gold when flat (never appears in saved photos).",
        required = false,
    )

    val horizonHapticTick by booleanOption(
        key = "horizonHapticTick",
        default = true,
        title = "Haptic micro-tick on flat level",
        description = "Fires a crisp micro-vibration when the camera snaps within 1.6° of a perfectly flat horizon.",
        required = false,
    )

    val showSensorTelemetryStrip by booleanOption(
        key = "showSensorTelemetryStrip",
        default = false,
        title = "Show live ISO / shutter telemetry HUD",
        description = "Displays real-time ISO, shutter speed, lens f/aperture, and focal length along the top of the viewfinder.",
        required = false,
    )

    val enableNativeCameraDebugOverlay by booleanOption(
        key = "enableNativeCameraDebugOverlay",
        default = false,
        title = "Unlock VisionCamera 5 native debug overlay",
        description = "Enables Locket's hidden full CameraDeviceDebugOverlay HUD (requires app restart when toggled).",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.VIRTUAL_HORIZON_HUD)

        applyPatchDefaultInMainApplication(
            PatchOptionId.HORIZON_LEVEL_VISIBLE,
            (showHorizonLevel ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.HORIZON_LEVEL_HAPTIC,
            (horizonHapticTick ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.SENSOR_TELEMETRY_HUD,
            (showSensorTelemetryStrip ?: false).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.CAMERA_DEBUG_OVERLAY_HUD,
            (enableNativeCameraDebugOverlay ?: false).toString(),
        )

        queueBundleMutations(
            "Virtual horizon level & live sensor HUD",
            HermesMutation.UnlockCameraDebugOverlay(
                configKey = "camera_debug_overlay_enabled",
            ),
        )
    }
}
