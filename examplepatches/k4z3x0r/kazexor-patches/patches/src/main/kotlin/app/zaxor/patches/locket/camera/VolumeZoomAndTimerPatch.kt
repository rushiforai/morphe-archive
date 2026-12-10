/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/VolumeZoomAndTimerPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Volume zoom rocker & camera self-timer patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_BRIDGE_DISPATCHER_CLASS
import app.zaxor.patches.locket.shared.MAIN_ACTIVITY_CLASS
import app.zaxor.patches.locket.shared.PREVIEW_VIEW_MANAGER_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.VOLUME_BUTTON_MODULE_CLASS
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureMainActivityTouchHooked
import app.zaxor.patches.locket.shared.ensurePreviewGridDrawableHooked
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Attachment: `VolumeButtonModule.handleKeyEvent(KeyEvent)Z`, `HybridPreviewViewManager` overlay
 * attachment (shared idempotently with `CameraGridOverlayPatch`), and `useVolumeKeys` / `Home` /
 * `CaptureSendButton` volume & capture closures inside `assets/index.android.bundle` (HBC v96).
 * Mechanism: Repurposes Volume Up / Down while the camera is active into live zoom controls
 * (stepping through your custom zoom stops or smooth ±0.5x, with live switching back to stock
 * shutter or normal Android system volume), and adds a live 3/5/10 s camera self-timer for both
 * Photo capture and Video tap-to-record with a 60 fps countdown ring drawn on
 * `PreviewView.getOverlay()` (re-tap shutter or switch mode to cancel; stopping video stays instant).
 * Constraint: Both volume mode and timer duration are 100% live in `Locket Patches` Settings.
 */
@Suppress("unused")
val volumeZoomAndTimerPatch = patch(
    name = "Volume zoom & self-timer",
    description = "Repurposes volume keys on the camera screen to step zoom stops or zoom smoothly ±0.5x (or restore stock shutter / system volume), and adds a live customizable 1–60 s photo & video self-timer with viewfinder countdown HUD. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val volumeKeyAction by stringOption(
        key = "volumeKeyAction",
        default = "zoom_stops",
        values = mapOf(
            "Zoom stops (custom)" to "zoom_stops",
            "Smooth zoom (±0.5x)" to "zoom_smooth",
            "Stock shutter" to "shutter",
            "System volume" to "system",
        ),
        title = "Default volume rocker action",
        description = "Controls what Volume Up / Down do on the live camera screen (live customizable in settings).",
        required = false,
    ) { value -> value != null && value in setOf("zoom_stops", "zoom_smooth", "shutter", "system") }

    val selfTimerSec by intOption(
        key = "selfTimerSec",
        default = 0,
        values = mapOf(
            "Off (0 s)" to 0,
            "2 seconds" to 2,
            "3 seconds" to 3,
            "5 seconds" to 5,
            "10 seconds" to 10,
            "15 seconds" to 15,
        ),
        title = "Default camera self-timer (seconds)",
        description = "Initial photo & video countdown duration in seconds (0 = Off, or 1–60 s; live customizable in settings).",
        required = false,
    ) { value -> value != null && value in 0..60 }

    val showTimerQuickToggle by booleanOption(
        key = "showTimerQuickToggle",
        default = true,
        title = "Show viewfinder timer button",
        description = "Displays a compact self-timer button inside the collapsible viewfinder drawer (tap to cycle presets & custom timer, hold to reset).",
        required = false,
    )

    execute {
        val resolvedAction = (volumeKeyAction ?: "zoom_stops").takeIf {
            it in setOf("zoom_stops", "zoom_smooth", "shutter", "system")
        } ?: "zoom_stops"
        val resolvedTimer = (selfTimerSec ?: 0).coerceIn(0, 60)
        val resolvedTimerQuickToggle = showTimerQuickToggle ?: true

        markFeatureAppliedInMainApplication(PatchFeatureId.VOLUME_ZOOM_AND_TIMER)
        applyPatchDefaultInMainApplication(PatchOptionId.VOLUME_KEY_ACTION, resolvedAction)
        applyPatchDefaultInMainApplication(PatchOptionId.CAMERA_SELF_TIMER_SEC, resolvedTimer.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.TIMER_QUICK_TOGGLE, resolvedTimerQuickToggle.toString())

        // 1. Ensure LocketGridDrawable is attached to PreviewView and MainActivity touch dispatch is
        //    hooked so the self-timer icon & countdown HUD work even if CameraGridOverlayPatch is unselected.
        ensurePreviewGridDrawableHooked(mutableClassDefBy(PREVIEW_VIEW_MANAGER_CLASS))
        ensureMainActivityTouchHooked(mutableClassDefBy(MAIN_ACTIVITY_CLASS))

        // 2. Hook VolumeButtonModule.handleKeyEvent(KeyEvent)Z for live Volume Zoom / System Volume.
        val volumeModuleClass = mutableClassDefBy(VOLUME_BUTTON_MODULE_CLASS)
        val handleKeyMethod = volumeModuleClass.methods.firstOrNull { method ->
            method.name == "handleKeyEvent" &&
                method.returnType == "Z" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Landroid/view/KeyEvent;" &&
                method.implementation != null
        } ?: throw PatchException(
            "Could not locate handleKeyEvent(KeyEvent)Z on $VOLUME_BUTTON_MODULE_CLASS.",
        )
        if (handleKeyMethod.localRegisterCount() < 2) {
            throw PatchException(
                "$VOLUME_BUTTON_MODULE_CLASS->handleKeyEvent needs >= 2 local registers.",
            )
        }
        handleKeyMethod.addInstructions(
            0,
            """
                iget-boolean v0, p0, $VOLUME_BUTTON_MODULE_CLASS->shouldConsumeEvent:Z
                invoke-static {p0, p1, v0}, $LOCKET_BRIDGE_DISPATCHER_CLASS->handleVolumeKeyEvent(Ljava/lang/Object;Landroid/view/KeyEvent;Z)I
                move-result v1
                if-eqz v1, :cond_vk_stock
                const/4 v0, 0x1
                if-ne v1, v0, :cond_vk_consume
                const/4 v0, 0x0
                return v0
                :cond_vk_consume
                iget-boolean v0, p0, $VOLUME_BUTTON_MODULE_CLASS->shouldConsumeEvent:Z
                return v0
                :cond_vk_stock
            """.trimIndent(),
        )

        // 3. Hermes bytecode rewrites for live Volume Zoom, timer config sync, and self-timer capture.
        queueBundleMutations(
            "Volume zoom & self-timer",
            HermesMutation.VolumeZoomAndTimer(),
        )
    }
}
