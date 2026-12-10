/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/CameraGridOverlayPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Camera composition grid & quick viewfinder toggle patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.MAIN_ACTIVITY_CLASS
import app.zaxor.patches.locket.shared.PREVIEW_VIEW_MANAGER_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureMainActivityTouchHooked
import app.zaxor.patches.locket.shared.ensurePreviewGridDrawableHooked
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Attachment: `HybridPreviewViewManager.createViewInstance(...)View`,
 * `HybridPreviewViewManager.onDropViewInstance(View)V`, and `MainActivity.dispatchTouchEvent(MotionEvent)Z`.
 * Mechanism: Attaches `LocketGridDrawable` to `PreviewView.getOverlay()` so the composition guide
 * and bottom-right quick-toggle button survive CameraX `removeAllViews()` re-inits, hide behind
 * post-capture/sheets, and never appear in captured photos or `PixelCopy`/`getBitmap()` snapshots.
 * `MainActivity.dispatchTouchEvent` intercepts taps/holds on the button before RNGH so toggling
 * never triggers tap-to-focus or double-tap flip.
 * Constraint: Detaches cleanly on `onDropViewInstance`; live toggleable via `Locket Patches` Settings.
 */
@Suppress("unused")
val cameraGridOverlayPatch = patch(
    name = "Camera grid overlay",
    description = "Draws a live composition grid (Rule of Thirds, 4x4, Golden Ratio, or Crosshair) and a quick toggle button on the viewfinder without appearing in captured photos. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val gridStyle by stringOption(
        key = "gridStyle",
        default = "thirds",
        values = mapOf(
            "Rule of thirds (3x3)" to "thirds",
            "4x4 grid" to "grid4",
            "Golden ratio (phi)" to "golden",
            "Center crosshair" to "crosshair",
        ),
        title = "Default grid layout",
        description = "Composition guide style drawn over the live camera preview (can be changed live in Locket Patches settings).",
        required = false,
    ) { value -> value in setOf("thirds", "grid4", "golden", "crosshair") }

    val gridOpacityPct by intOption(
        key = "gridOpacityPct",
        default = 40,
        title = "Default grid opacity (%)",
        description = "Initial grid line opacity over the camera preview (15-90%, live customizable in settings).",
        required = false,
    ) { value -> value in 15..90 }

    val showQuickToggle by booleanOption(
        key = "showQuickToggle",
        default = true,
        title = "Show viewfinder quick toggle button",
        description = "Displays a compact grid toggle button in the bottom-right corner of the camera viewfinder (tap to toggle, hold to switch style).",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAMERA_GRID_OVERLAY)

        val resolvedStyle = (gridStyle ?: "thirds").takeIf {
            it in setOf("thirds", "grid4", "golden", "crosshair")
        } ?: "thirds"
        val resolvedOpacity = (gridOpacityPct ?: 40).coerceIn(15, 90)
        val resolvedQuickToggle = showQuickToggle ?: true
        applyPatchDefaultInMainApplication(PatchOptionId.GRID_STYLE, resolvedStyle)
        applyPatchDefaultInMainApplication(PatchOptionId.GRID_OPACITY_PCT, resolvedOpacity.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.GRID_QUICK_TOGGLE, resolvedQuickToggle.toString())

        // 1. Attach & detach LocketGridDrawable on HybridPreviewViewManager (idempotent).
        ensurePreviewGridDrawableHooked(mutableClassDefBy(PREVIEW_VIEW_MANAGER_CLASS))

        // 2. Intercept viewfinder quick-toggle button touches in MainActivity.dispatchTouchEvent (idempotent).
        ensureMainActivityTouchHooked(mutableClassDefBy(MAIN_ACTIVITY_CLASS))
    }
}
