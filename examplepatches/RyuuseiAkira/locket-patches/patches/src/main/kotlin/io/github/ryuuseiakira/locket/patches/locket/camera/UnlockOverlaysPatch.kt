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

private val CUSTOM_PRESET_HEX_REGEX = Regex("^#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$")

internal fun isValidCustomPresetsSpec(raw: String): Boolean {
    if (raw.length > 2048) return false
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return true
    val entries = trimmed.split(';').map { it.trim() }.filter { it.isNotEmpty() }
    if (entries.isEmpty() || entries.size > 16) return false
    for (entry in entries) {
        val parts = entry.split('|').map { it.trim() }
        if (parts.size !in 2..6 || parts.size == 3) return false
        if (parts[0].isEmpty() || parts[1].isEmpty()) return false
        for (i in 2 until parts.size) {
            val hex = parts[i]
            if (hex.isNotEmpty() && !CUSTOM_PRESET_HEX_REGEX.matches(hex)) {
                return false
            }
        }
    }
    return true
}

/**
 * Attachment: `androidMusicCaptionSendEnabled`, `isItemEnabled`, `useOverlays` (`fn#54438`) and
 * its `useEffect` mount/cleanup closures (`fn#54439` / `fn#54441`), `OverlaySheet` (`fn#55354`)
 * (Hermes HBC v96), `UniversalFirebaseConfigModule.getAllValuesForApp(String)Map` (`classes4.dex`
 * via `hookRNFBGetAllValuesForCustomCaptions()`), and `MainApplication.onCreate` custom preset seed.
 * Mechanism:
 * - Consolidates Music caption (`PatchFeatureId.MUSIC_CAPTION`, exclusively guarding
 *   `androidMusicCaptionSendEnabled` once under `"android_music_caption_send_enabled"`),
 *   Keep holiday captions (`PatchFeatureId.KEEP_HOLIDAY_CAPTIONS`, guarding `isItemEnabled`
 *   date-windows under `"isItemEnabled"`), and Unlock all caption overlays
 *   (`PatchFeatureId.UNLOCK_OVERLAYS`) into one unified patch while preserving independent
 *   in-app Akira Patches Settings toggles.
 * - Merges user-defined `⭐ Custom` 2-stop and 3-stop gradient caption cards into `overlay_items`
 *   and wires `LiveReloadCaptionOverlays` so edits apply live in `< 16 ms` with zero restart.
 * Constraint: Main patch toggles in `Akira Patches` Settings require Restart; custom card additions,
 * edits, reordering, deletions, and custom-preset toggles apply live without restarting Locket.
 */
@Suppress("unused")
val unlockOverlaysPatch = patch(
    name = "Unlock all caption overlays",
    description = "Unlocks Now Playing Music, Weather, Location, Review, Streak, and seasonal/holiday decorative camera overlays 24/7, plus appends live-apply 2-stop & 3-stop custom gradient caption presets (⭐ Custom) and an Akira Patches shortcut inside Locket's Captions picker. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAPTIONS)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val unlockMusicCaption by booleanOption(
        key = "unlockMusicCaption",
        default = true,
        title = "Unlock Now Playing Music caption",
        description = "Brings back the iOS-gated Now Playing music caption card in the Android caption picker.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val keepHolidayCaptions by booleanOption(
        key = "keepHolidayCaptions",
        default = true,
        title = "Keep holiday & seasonal captions year-round",
        description = "Keeps holiday and dated Remote Config captions available year-round outside their seasonal date and daily hour windows.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val customCaptionPresets by booleanOption(
        key = "customCaptionPresets",
        default = true,
        title = "Enable custom caption presets",
        description = "Appends your custom 2-stop & 3-stop gradient caption cards (⭐ Custom) inside Locket's in-app caption list alongside live Firebase overlays (manage cards live in Tools -> Custom caption presets).",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val customPresets by stringOption(
        key = "customPresets",
        default = "",
        title = "Custom gradient captions (optional)",
        description = "Semicolon-separated custom cards using 'emoji|Text|#fromHex|#toHex[|#midHex|#textColorHex]' (e.g. '🚀|To the moon|#0F2027|#2C5364;☕|Coffee break'). Leave blank to configure live in-app.",
        required = false,
    ) { value -> value == null || isValidCustomPresetsSpec(value) }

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

        val mutations = mutableListOf<HermesMutation>()
        if (unlockMusicCaption ?: true) {
            markFeatureAppliedInMainApplication(PatchFeatureId.MUSIC_CAPTION)
            mutations.add(
                HermesMutation.GuardWithRNFBConfig(
                    functionName = "androidMusicCaptionSendEnabled",
                    configKey = "android_music_caption_send_enabled",
                    stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                    requiredStrings = listOf("android_music_caption_send_enabled"),
                ),
            )
        }
        if (keepHolidayCaptions ?: true) {
            markFeatureAppliedInMainApplication(PatchFeatureId.KEEP_HOLIDAY_CAPTIONS)
            mutations.add(
                HermesMutation.KeepHolidayCaptions(configKey = "isItemEnabled"),
            )
        }
        mutations.add(
            HermesMutation.UnlockAllCaptionOverlays(
                configKey = "android_overlay_items_enabled",
            ),
        )
        mutations.add(HermesMutation.InjectCaptionsPickerShortcuts)
        mutations.add(HermesMutation.LiveReloadCaptionOverlays)

        queueBundleMutations("Unlock all caption overlays", *mutations.toTypedArray())
    }
}
