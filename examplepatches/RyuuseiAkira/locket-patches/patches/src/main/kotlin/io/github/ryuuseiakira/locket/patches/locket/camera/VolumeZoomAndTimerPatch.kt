// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/VolumeZoomAndTimerPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Volume zoom rocker & camera self-timer patch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_BRIDGE_DISPATCHER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.MAIN_ACTIVITY_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PREVIEW_VIEW_MANAGER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.VOLUME_BUTTON_MODULE_CLASS
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.ensureMainActivityTouchHooked
import io.github.ryuuseiakira.locket.patches.shared.ensurePreviewGridDrawableHooked
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `VolumeButtonModule.handleKeyEvent(KeyEvent)Z`, `HybridPreviewViewManager` overlay
 * attachment (shared idempotently with `CameraGridOverlayPatch`), and `useVolumeKeys` / `Home` /
 * `CaptureSendButton` volume & capture closures inside `assets/index.android.bundle` (HBC v96).
 * Mechanism: Makes Volume Up / Down while the camera is active configurable — defaulting to
 * stock shutter with live switching to your custom zoom stops, smooth ±0.5x zoom, or normal
 * Android system volume — and adds a live customizable 1–60 s camera self-timer for both Photo
 * capture and Video tap-to-record with a 60 fps countdown ring drawn on
 * `PreviewView.getOverlay()` (re-tap shutter or switch mode to cancel; stopping video stays instant).
 * Constraint: Both volume mode and timer duration are 100% live in `Locket Patches` Settings.
 */
@Suppress("unused")
val volumeZoomAndTimerPatch = patch(
    name = "Volume zoom & self-timer",
    description = "Makes camera volume keys configurable (Stock shutter default, or switch live to zoom stops, smooth ±0.5x zoom, or system volume), and adds a live customizable 1–60 s photo & video self-timer with viewfinder countdown HUD. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val volumeKeyAction by stringOption(
        key = "volumeKeyAction",
        default = "shutter",
        values = mapOf(
            "Stock shutter (Default)" to "shutter",
            "Zoom stops (custom)" to "zoom_stops",
            "Smooth zoom (±0.5x)" to "zoom_smooth",
            "System volume" to "system",
        ),
        title = "Default volume rocker action",
        description = "Controls what Volume Up / Down do on the live camera screen (live customizable in settings).",
        required = false,
    ) { value -> value == null || value in setOf("zoom_stops", "zoom_smooth", "shutter", "system") }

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
    ) { value -> value == null || value in 0..60 }

    val showTimerQuickToggle by booleanOption(
        key = "showTimerQuickToggle",
        default = true,
        title = "Show viewfinder timer button",
        description = "Displays a compact self-timer button inside the collapsible viewfinder drawer (tap to cycle presets & custom timer, hold to reset).",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        val resolvedAction = (volumeKeyAction ?: "shutter").takeIf {
            it in setOf("zoom_stops", "zoom_smooth", "shutter", "system")
        } ?: "shutter"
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
        val handleKeySmali = if (handleKeyMethod.localRegisterCount() >= 3) {
            """
                move-object/from16 v0, p0
                iget-boolean v2, v0, $VOLUME_BUTTON_MODULE_CLASS->shouldConsumeEvent:Z
                move-object/from16 v1, p1
                invoke-static {v0, v1, v2}, $LOCKET_BRIDGE_DISPATCHER_CLASS->handleVolumeKeyEvent(Ljava/lang/Object;Landroid/view/KeyEvent;Z)I
                move-result v1
                if-eqz v1, :cond_vk_stock
                const/4 v0, 0x1
                if-ne v1, v0, :cond_vk_consume
                const/4 v0, 0x0
                return v0
                :cond_vk_consume
                move-object/from16 v0, p0
                iget-boolean v0, v0, $VOLUME_BUTTON_MODULE_CLASS->shouldConsumeEvent:Z
                return v0
                :cond_vk_stock
            """.trimIndent()
        } else {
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
            """.trimIndent()
        }
        handleKeyMethod.addInstructions(0, handleKeySmali)

        // 3. Hermes bytecode rewrites for live Volume Zoom, timer config sync, self-timer capture, and drawer stage sync.
        queueBundleMutations(
            "Volume zoom & self-timer",
            HermesMutation.VolumeZoomAndTimer(),
            HermesMutation.ViewfinderDrawerStageSync,
        )
    }
}
