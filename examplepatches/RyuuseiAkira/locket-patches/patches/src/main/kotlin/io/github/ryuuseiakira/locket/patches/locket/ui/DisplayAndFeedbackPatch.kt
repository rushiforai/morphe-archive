// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/DisplayAndFeedbackPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Consolidated Display, blur & haptics patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Display.Mode preferredDisplayModeId / refresh rate unlock & androidGalleryFlashListEnabled Remote Config guard concepts)

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_APPEARANCE
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

internal val ALLOWED_HIGH_REFRESH_RATE_MODES = setOf("max", "120", "90", "system")

/**
 * Consolidated display refresh rate, FlashList gallery recycler, frosted background blur, and
 * haptic feedback control patch.
 *
 * Attachment:
 * - `LocketLifecycle.onActivityResumed` -> `LocketDisplayRefresh.applyTo(Activity)`.
 * - `androidBackgroundBlurEnabled`, `androidHapticsEnabled`, and `androidGalleryFlashListEnabled`
 *   inside `assets/index.android.bundle` (HBC v96).
 * Mechanism:
 * 1. Frosted background blur (`PatchFeatureId.BACKGROUND_BLUR`): enables frosted glass blur across
 *    navigation bars, reply bars, and sheets.
 * 2. Disable haptic feedback (`PatchFeatureId.DISABLE_HAPTICS`): disables vibration and haptic
 *    feedback across camera, tabs, and buttons (defaults OFF in Settings).
 * 3. High refresh rate & fast gallery (`PatchFeatureId.HIGH_REFRESH_RATE`): locks Locket's window
 *    to the selected `Display.Mode` (`max`, `120`, `90`, `system`) to prevent OEM 60Hz throttling
 *    and forces `androidGalleryFlashListEnabled()` to return `true` for smoother History scrolling.
 */
@Suppress("unused")
val displayAndFeedbackPatch = patch(
    name = "Display, blur & haptics",
    description = "Locks Locket to your display's highest refresh rate (Max, 120 Hz, 90 Hz, or System) with FlashList fast gallery scrolling, enables frosted glass background blur across bars and sheets, and lets you disable camera/UI haptic feedback (defaults OFF). [Toggle in Settings: Live for refresh rate / Restart for blur, haptics & FlashList]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val refreshMode by stringOption(
        key = "refreshMode",
        default = "max",
        values = mapOf(
            "Max available (Default)" to "max",
            "120 Hz" to "120",
            "90 Hz" to "90",
            "System default" to "system",
        ),
        title = "Default target refresh rate",
        description = "Preferred display refresh rate mode requested on MainActivity (live customizable in Akira Patches Settings).",
        required = false,
    ) { value -> value == null || value in ALLOWED_HIGH_REFRESH_RATE_MODES }

    val flashListGallery by booleanOption(
        key = "flashListGallery",
        default = true,
        title = "FlashList fast gallery",
        description = "Enables Locket's high-performance FlashList gallery grid recycler for smoother 120Hz scrolling in History (applies on restart).",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.BACKGROUND_BLUR)
        markFeatureAppliedInMainApplication(PatchFeatureId.DISABLE_HAPTICS)
        markFeatureAppliedInMainApplication(PatchFeatureId.HIGH_REFRESH_RATE)

        val resolvedMode = (refreshMode ?: "max")
            .takeIf { it in ALLOWED_HIGH_REFRESH_RATE_MODES } ?: "max"
        applyPatchDefaultInMainApplication(PatchOptionId.HIGH_REFRESH_RATE_MODE, resolvedMode)
        applyPatchDefaultInMainApplication(
            PatchOptionId.FLASHLIST_FAST_GALLERY,
            (flashListGallery ?: true).toString(),
        )

        queueBundleMutations(
            "Display, blur & haptics",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidBackgroundBlurEnabled",
                configKey = "android_background_blur_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidHapticsEnabled",
                configKey = "android_haptics_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidGalleryFlashListEnabled",
                configKey = "android_gallery_flash_list_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
