// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/UnlockOverlaysPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Unlock all caption overlays & custom caption presets patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (custom gradient caption presets injection concept)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAPTIONS
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hookRNFBGetAllValuesForCustomCaptions
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations
import io.github.ryuuseiakira.locket.patches.shared.setPatchCustomPresetsInMainApplication

/**
 * Attachment: `androidMusicCaptionSendEnabled` and `isItemEnabled` inside `useOverlays` (Hermes
 * HBC v96), `UniversalFirebaseConfigModule.getAllValuesForApp(String)Map` (`classes4.dex` via
 * `hookRNFBGetAllValuesForCustomCaptions()`), and `MainApplication.onCreate` custom preset seed.
 * Mechanism: Enables Music caption sending, bypasses Remote Config allowlists and time-window
 * (`startDate`/`endDate`/`dailyStartHour`) gates while keeping client-side local component checks,
 * and merges user-defined `⭐ Custom` gradient caption cards live into the `overlay_items` `Bundle`
 * returned by `UniversalFirebaseConfigModule.getAllValuesForApp(String)` (running right after
 * `RemoteConfigExplorerPatch`'s override hook so cold start, live `fetchAndActivate()`, live
 * Firebase holiday captions, and Remote Config Explorer overrides are all preserved, while leaving
 * stock `overlay_items` untouched when no custom cards are configured).
 * Constraint: Toggleable via `Akira Patches` Settings (Restart); manage custom cards anytime in
 * `Tools -> Custom caption presets` or directly from the `Akira Patches` section in Locket's
 * in-app Captions picker.
 */
@Suppress("unused")
val unlockOverlaysPatch = patch(
    name = "Unlock all caption overlays",
    description = "Unlocks Music, Weather, Location, Review, Streak, and all time-locked decorative camera overlays 24/7, plus appends your custom gradient caption presets (⭐ Custom) and an Akira Patches shortcut inside Locket's Captions picker. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAPTIONS)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val customCaptionPresets by booleanOption(
        key = "customCaptionPresets",
        default = true,
        title = "Enable custom caption presets",
        description = "Appends your custom gradient caption cards (⭐ Custom) inside Locket's in-app caption list alongside live Firebase overlays (manage cards in Tools -> Custom caption presets).",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val customPresets by stringOption(
        key = "customPresets",
        default = "",
        title = "Custom gradient captions (optional)",
        description = "Semicolon-separated custom cards using 'emoji|Text|#fromHex|#toHex' (e.g. '🚀|To the moon|#0F2027|#2C5364;☕|Coffee break'). Leave blank to configure in-app.",
        required = false,
    ) { value -> value == null || value.length <= 2048 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_OVERLAYS)
        applyPatchDefaultInMainApplication(
            PatchOptionId.CUSTOM_CAPTION_PRESETS,
            (customCaptionPresets ?: true).toString(),
        )

        val custom = customPresets?.trim().orEmpty()
        if (custom.isNotEmpty()) {
            setPatchCustomPresetsInMainApplication(custom)
        }

        hookRNFBGetAllValuesForCustomCaptions()

        queueBundleMutations(
            "Unlock all caption overlays",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidMusicCaptionSendEnabled",
                configKey = "android_overlay_items_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.UnlockAllCaptionOverlays(
                configKey = "android_overlay_items_enabled",
            ),
            HermesMutation.InjectCaptionsPickerShortcuts,
        )
    }
}
