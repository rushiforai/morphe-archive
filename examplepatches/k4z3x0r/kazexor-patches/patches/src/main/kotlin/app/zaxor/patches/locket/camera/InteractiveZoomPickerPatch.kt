/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/InteractiveZoomPickerPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Interactive floating Quick Zoom Picker Bar + smooth VisionCamera 5 zoom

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

/**
 * Adds an interactive floating 1-tap focal-length bar (`0.5× | 1× | 2× | 3× | 5×`) over Locket's
 * camera viewfinder that drives VisionCamera 5's native `startZoomAnimation` / `setZoom` hardware
 * controller smoothly without repeated pill cycling.
 */
@Suppress("unused")
val interactiveZoomPickerPatch = patch(
    name = "Camera zoom quick picker bar",
    description = "Adds a floating 1-tap focal-length bar (0.5× / 1× / 2× / 3× / 5×) over the camera viewfinder with smooth VisionCamera 5 hardware zoom transitions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, cameraExposureAndFocusPatch)

    val quickZoomStops by stringOption(
        key = "quickZoomStops",
        default = "0.5, 1, 2, 3, 5",
        values = mapOf(
            "0.5× · 1× · 2× · 3× · 5× (Default)" to "0.5, 1, 2, 3, 5",
            "0.5× · 1× · 2× · 3×" to "0.5, 1, 2, 3",
            "1× · 2× · 3× · 5× (No ultrawide)" to "1, 2, 3, 5",
        ),
        title = "Quick zoom picker stops",
        description = "Comma-separated focal-length stops displayed on the floating quick zoom bar (2–6 stops, 0.5×–10×).",
        required = false,
    )

    val smoothZoomAnimation by booleanOption(
        key = "smoothZoomAnimation",
        default = true,
        title = "Smooth zoom animation",
        description = "Uses VisionCamera 5 startZoomAnimation for cinematic focal-length transitions instead of abrupt jumps.",
        required = false,
    )

    val showZoomPickerButton by booleanOption(
        key = "showZoomPickerButton",
        default = true,
        title = "Show viewfinder Zoom Picker icon",
        description = "Displays a compact 'Z' button inside the viewfinder drawer to expand or collapse the quick zoom bar.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.INTERACTIVE_ZOOM_PICKER)

        val resolvedStops = (quickZoomStops ?: "0.5, 1, 2, 3, 5").trim().ifEmpty { "0.5, 1, 2, 3, 5" }
        applyPatchDefaultInMainApplication(PatchOptionId.ZOOM_PICKER_STOPS, resolvedStops)
        applyPatchDefaultInMainApplication(
            PatchOptionId.ZOOM_PICKER_SMOOTH_ANIM,
            (smoothZoomAnimation ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.ZOOM_PICKER_QUICK_TOGGLE,
            (showZoomPickerButton ?: true).toString(),
        )
    }
}
