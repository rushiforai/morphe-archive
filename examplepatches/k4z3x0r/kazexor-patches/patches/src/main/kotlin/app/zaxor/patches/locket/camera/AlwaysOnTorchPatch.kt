/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/AlwaysOnTorchPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Always-on flash (hold icon) continuous LED torch patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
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

internal const val TORCH_HOLD_DELAY_MIN_MS = 200
internal const val TORCH_HOLD_DELAY_MAX_MS = 1000
internal const val TORCH_HOLD_DELAY_DEFAULT_MS = 350

/**
 * Attachment:
 * - HBC (`Home`, `onToggleFlash` + reducer, camera flip timeout, captureStage `useEffect`,
 *   `HomeCameraView`, `CameraOverlayButton` / `CameraOverlayFlashButton`, and `IconButton` /
 *   fallback flash button inside `assets/index.android.bundle`, HBC v96).
 * Mechanism: Reuses `Home`'s existing `flashMode` state with a third `"torch"` value driven by
 * long-pressing the camera flash icon (`onLongPress` + `delayLongPress`), latching NitroCamera's
 * hardware `torchMode = "on"` across live viewfinder preview, photo capture, and video recording,
 * with a distinct gold-pill / black-bolt active indicator, automatic pause on review/tab-switch/
 * background, deterministic re-arm on `onPreviewStarted`, and automatic clear on back-to-front flip.
 * Constraint: Reads startup `RNFBConfigModule` snapshot (`torchMode`, `delayLongPress`, `enableTorch`);
 * toggleable in `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val alwaysOnTorchPatch = patch(
    name = "Always-on flash (hold icon)",
    description = "Hold the camera flash icon to latch continuous hardware LED torch on across live preview, photo capture, and video recording, with automatic pause on review/background and 1-tap off. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val holdDelayMs by intOption(
        key = "holdDelayMs",
        default = TORCH_HOLD_DELAY_DEFAULT_MS,
        values = mapOf(
            "250 ms (Quick)" to 250,
            "350 ms (Default)" to 350,
            "500 ms (Standard)" to 500,
            "750 ms (Long)" to 750,
        ),
        title = "Flash icon hold delay (ms)",
        description = "How long to press and hold the camera flash icon to toggle continuous LED torch (200–1000 ms).",
        required = false,
    ) { value -> value != null && value in TORCH_HOLD_DELAY_MIN_MS..TORCH_HOLD_DELAY_MAX_MS }

    val autoOffAfterCapture by booleanOption(
        key = "autoOffAfterCapture",
        default = false,
        title = "Turn off torch after capture",
        description = "Reset always-on flash back to off after taking a photo or video instead of re-arming automatically on return to the live viewfinder.",
        required = false,
    )

    execute {
        val resolvedHoldDelayMs = holdDelayMs ?: TORCH_HOLD_DELAY_DEFAULT_MS
        if (resolvedHoldDelayMs !in TORCH_HOLD_DELAY_MIN_MS..TORCH_HOLD_DELAY_MAX_MS) {
            throw PatchException(
                "holdDelayMs must be within $TORCH_HOLD_DELAY_MIN_MS..$TORCH_HOLD_DELAY_MAX_MS ms (got $resolvedHoldDelayMs).",
            )
        }
        val resolvedAutoOff = autoOffAfterCapture ?: false

        markFeatureAppliedInMainApplication(PatchFeatureId.ALWAYS_ON_TORCH)
        applyPatchDefaultInMainApplication(PatchOptionId.TORCH_HOLD_DELAY_MS, resolvedHoldDelayMs.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.TORCH_AUTO_OFF_AFTER_CAPTURE, resolvedAutoOff.toString())

        queueBundleMutations(
            "Always-on flash (hold icon)",
            HermesMutation.AlwaysOnTorch(
                configKey = "torchMode",
                holdDelayValueKey = "delayLongPress",
                autoOffValueKey = "enableTorch",
            ),
        )
    }
}
