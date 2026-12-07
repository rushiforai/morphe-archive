// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/CameraGridOverlayPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Camera composition grid & quick viewfinder toggle patch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.MAIN_ACTIVITY_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PREVIEW_VIEW_MANAGER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.ensureMainActivityTouchHooked
import io.github.ryuuseiakira.locket.patches.shared.ensurePreviewGridDrawableHooked
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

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

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
        description = "Composition guide style drawn over the live camera preview (can be changed live in Akira Patches settings).",
        required = false,
    ) { value -> value == null || value in setOf("thirds", "grid4", "golden", "crosshair") }

    val gridOpacityPct by intOption(
        key = "gridOpacityPct",
        default = 40,
        title = "Default grid opacity (%)",
        description = "Initial grid line opacity over the camera preview (15-90%, live customizable in settings).",
        required = false,
    ) { value -> value == null || value in 15..90 }

    val showQuickToggle by booleanOption(
        key = "showQuickToggle",
        default = true,
        title = "Show viewfinder quick toggle button",
        description = "Displays a compact grid toggle button in the bottom-right corner of the camera viewfinder (tap to toggle, hold to switch style).",
        required = false,
    ) { value -> value == null || value == true || value == false }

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

        // 3. Sync Home captureStage to LocketGridDrawable so the arrow drawer hides over selected/captured media.
        queueBundleMutations(
            "Camera grid overlay",
            HermesMutation.ViewfinderDrawerStageSync,
        )
    }
}
