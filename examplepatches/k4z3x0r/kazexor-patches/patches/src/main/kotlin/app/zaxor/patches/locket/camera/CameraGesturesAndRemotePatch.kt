/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/CameraGesturesAndRemotePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Bluetooth Headset Shutter & Wrist-Shake Camera Gestures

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

private val ALLOWED_SHAKE_ACTIONS = setOf("off", "shutter", "next_filter", "brightness_boost")
private val ALLOWED_SHAKE_SENS = setOf("light", "medium", "strong")

/**
 * Attachment: Shares `VolumeButtonModule.handleKeyEvent(KeyEvent)Z` via `volumeZoomAndTimerPatch`
 * (for Bluetooth headset / remote shutter keycodes) and `LocketLifecycle` foreground callbacks
 * (for zero-background-drain accelerometer wrist-shake gestures).
 */
@Suppress("unused")
val cameraGesturesAndRemotePatch = patch(
    name = "Bluetooth headset shutter & shake gestures",
    description = "Triggers hands-free camera capture via Bluetooth headset / remote buttons and adds foreground-only wrist-shake gestures (shutter, filter cycle, brightness boost). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, volumeZoomAndTimerPatch)

    val headsetRemoteShutter by booleanOption(
        key = "headsetRemoteShutter",
        default = true,
        title = "Enable Bluetooth headset / remote shutter",
        description = "Triggers camera capture when pressing headset hook, play/pause, or camera keys.",
        required = false,
    )

    val shakeAction by stringOption(
        key = "shakeAction",
        default = "off",
        values = mapOf(
            "Off (Default)" to "off",
            "Capture photo (Shutter)" to "shutter",
            "Cycle next live filter" to "next_filter",
            "Toggle selfie brightness boost" to "brightness_boost",
        ),
        title = "Default wrist-shake gesture action",
        description = "Action executed when shaking the device while Locket is in the foreground.",
        required = false,
    ) { value -> value in ALLOWED_SHAKE_ACTIONS }

    val shakeSensitivity by stringOption(
        key = "shakeSensitivity",
        default = "medium",
        values = mapOf(
            "Light" to "light",
            "Medium (Default)" to "medium",
            "Strong" to "strong",
        ),
        title = "Default shake gesture sensitivity",
        description = "Acceleration threshold required to trigger a wrist-shake gesture.",
        required = false,
    ) { value -> value in ALLOWED_SHAKE_SENS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAMERA_GESTURES_REMOTE)
        val resolvedAction = (shakeAction ?: "off").takeIf { it in ALLOWED_SHAKE_ACTIONS } ?: "off"
        val resolvedSens = (shakeSensitivity ?: "medium").takeIf { it in ALLOWED_SHAKE_SENS } ?: "medium"
        applyPatchDefaultInMainApplication(PatchOptionId.HEADSET_REMOTE_SHUTTER, (headsetRemoteShutter ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SHAKE_GESTURE_ACTION, resolvedAction)
        applyPatchDefaultInMainApplication(PatchOptionId.SHAKE_SENSITIVITY, resolvedSens)
    }
}
