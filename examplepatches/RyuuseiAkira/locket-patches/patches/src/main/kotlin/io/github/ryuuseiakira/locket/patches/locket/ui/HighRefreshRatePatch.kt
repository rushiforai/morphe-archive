// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/HighRefreshRatePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget High Refresh Rate (120Hz) & FlashList Fast Gallery patch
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
 * Attachment:
 * - `LocketLifecycle.onActivityResumed` -> `LocketDisplayRefresh.applyTo(Activity)`.
 * - `androidGalleryFlashListEnabled` inside `assets/index.android.bundle` (HBC v96).
 * Mechanism: Selects the matching physical-resolution `Display.Mode` (`preferredDisplayModeId` +
 * `preferredRefreshRate`) so Android OEM skins (HyperOS, MIUI, OneUI) keep Locket rendering at
 * the requested refresh rate (max available, 120 Hz, 90 Hz, or system default) instead of
 * throttling React Native surfaces to 60 Hz, and forces `androidGalleryFlashListEnabled()` to
 * return `true` behind `RNFBConfigModule` flag `"android_gallery_flash_list_enabled"` so History
 * gallery grids use FlashList view recycling for smoother high-refresh-rate scrolling.
 * Constraint: Display refresh rate is live toggleable/switchable in Akira Patches Settings
 * (default ON, `"max"`); FlashList gallery toggle applies on restart (default ON).
 */
@Suppress("unused")
val highRefreshRatePatch = patch(
    name = "High refresh rate & fast gallery",
    description = "Locks Locket's display window to your screen's highest supported refresh rate (Max available, 120 Hz, 90 Hz, or System default) to prevent OEM 60Hz throttling, and enables Locket's FlashList gallery grid recycler for smoother History scrolling. [Toggle in Settings: Live / Restart for FlashList]",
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
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HIGH_REFRESH_RATE)
        val resolvedMode = (refreshMode ?: "max")
            .takeIf { it in ALLOWED_HIGH_REFRESH_RATE_MODES } ?: "max"
        applyPatchDefaultInMainApplication(PatchOptionId.HIGH_REFRESH_RATE_MODE, resolvedMode)
        applyPatchDefaultInMainApplication(
            PatchOptionId.FLASHLIST_FAST_GALLERY,
            (flashListGallery ?: true).toString(),
        )

        queueBundleMutations(
            "High refresh rate & fast gallery",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidGalleryFlashListEnabled",
                configKey = "android_gallery_flash_list_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
