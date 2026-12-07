// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/AlwaysOnTorchPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Always-on flash (back LED torch & front screen brightness boost) patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (MainActivity screen brightness boost concept)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

internal const val TORCH_HOLD_DELAY_MIN_MS = 200
internal const val TORCH_HOLD_DELAY_MAX_MS = 1000
internal const val TORCH_HOLD_DELAY_DEFAULT_MS = 350

/**
 * Attachment:
 * - HBC (`Home`, `onToggleFlash` + reducer, camera flip timeout, captureStage `useEffect`,
 *   `HomeCameraView`, `CameraOverlayButton` / `CameraOverlayFlashButton`, and `IconButton` /
 *   fallback flash button inside `assets/index.android.bundle`, HBC v96).
 * - Native brightness bridge (`VolumeButtonModule.addListener("locket:brightness:1/0")` +
 *   `VolumeButtonModule.consumeEvents` -> `LocketBridgeDispatcher` -> `LocketLifecycle`).
 * Mechanism: Reuses `Home`'s existing `flashMode` state with a third `"torch"` value driven by
 * long-pressing the camera flash icon (`onLongPress` + `delayLongPress`): on the **back camera**,
 * latches NitroCamera's hardware `torchMode = "on"` across live viewfinder preview, photo capture,
 * and video recording; on the **front (selfie) camera ONLY**, latches continuous 100% screen
 * brightness boost as a live selfie fill-light — both sharing the gold-pill / black-bolt active
 * indicator, automatic pause on review/tab-switch/background, deterministic re-arm on
 * `onPreviewStarted`, and automatic clear on camera flip.
 * Constraint: Reads startup `RNFBConfigModule` snapshot (`torchMode`, `delayLongPress`,
 * `enableTorch`, `useBrightness`); toggleable in `Akira Patches` Settings (Restart).
 */
@Suppress("unused")
val alwaysOnTorchPatch = patch(
    name = "Always-on flash (hold icon)",
    description = "Hold the camera flash icon to latch continuous hardware LED torch on the back camera or continuous full screen brightness boost on the front (selfie) camera, with automatic pause on review/background and 1-tap off. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
        description = "How long to press and hold the camera flash icon to toggle continuous flash/brightness boost (200–1000 ms).",
        required = false,
    ) { value -> value == null || value in TORCH_HOLD_DELAY_MIN_MS..TORCH_HOLD_DELAY_MAX_MS }

    val autoOffAfterCapture by booleanOption(
        key = "autoOffAfterCapture",
        default = false,
        title = "Turn off torch after capture",
        description = "Reset always-on flash back to off after taking a photo or video instead of re-arming automatically on return to the live viewfinder.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val frontBrightnessBoost by booleanOption(
        key = "frontBrightnessBoost",
        default = true,
        title = "Front-camera brightness boost",
        description = "Long-pressing the flash icon on the front (selfie) camera latches 100% screen brightness as a continuous fill-light until tapped off, flipped to the back camera, or leaving the viewfinder.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        val resolvedHoldDelayMs = holdDelayMs ?: TORCH_HOLD_DELAY_DEFAULT_MS
        if (resolvedHoldDelayMs !in TORCH_HOLD_DELAY_MIN_MS..TORCH_HOLD_DELAY_MAX_MS) {
            throw PatchException(
                "holdDelayMs must be within $TORCH_HOLD_DELAY_MIN_MS..$TORCH_HOLD_DELAY_MAX_MS ms (got $resolvedHoldDelayMs).",
            )
        }
        val resolvedAutoOff = autoOffAfterCapture ?: false
        val resolvedFrontBoost = frontBrightnessBoost ?: true

        markFeatureAppliedInMainApplication(PatchFeatureId.ALWAYS_ON_TORCH)
        applyPatchDefaultInMainApplication(PatchOptionId.TORCH_HOLD_DELAY_MS, resolvedHoldDelayMs.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.TORCH_AUTO_OFF_AFTER_CAPTURE, resolvedAutoOff.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.TORCH_FRONT_BRIGHTNESS_BOOST, resolvedFrontBoost.toString())

        queueBundleMutations(
            "Always-on flash (hold icon)",
            HermesMutation.AlwaysOnTorch(
                configKey = "torchMode",
                holdDelayValueKey = "delayLongPress",
                autoOffValueKey = "enableTorch",
                frontBoostValueKey = "useBrightness",
            ),
        )
    }
}
