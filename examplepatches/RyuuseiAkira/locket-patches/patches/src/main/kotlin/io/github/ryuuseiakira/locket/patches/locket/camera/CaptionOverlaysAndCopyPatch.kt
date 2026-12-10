// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/CaptionOverlaysAndCopyPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Consolidated Caption overlays, polls, Zodiac & long-press copy patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (custom gradient caption presets injection concept)
// - k4z3x0r/kazexor-patches (native poll/streak/star_sign overlay injection & getStarSignSeason override)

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

private val ALLOWED_ZODIAC_SIGNS = setOf(
    "auto",
    "aries",
    "taurus",
    "gemini",
    "cancer",
    "leo",
    "virgo",
    "libra",
    "scorpio",
    "sagittarius",
    "capricorn",
    "aquarius",
    "pisces",
)

internal fun isValidCustomPresetsSpec(raw: String): Boolean {
    if (raw.length > 2048) return false
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return true
    val entries = trimmed.split(';').map { it.trim() }.filter { it.isNotEmpty() }
    if (entries.isEmpty() || entries.size > 16) return false
    for (entry in entries) {
        val parts = entry.split('|').map { it.trim() }
        if (parts.size !in 2..6 || parts.size == 3) return false
        if (parts[1].isEmpty()) return false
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
 * Consolidated caption overlays, native Poll/Streak/12-Zodiac cards, custom gradient presets,
 * and long-press caption copy patch.
 *
 * Attachment:
 * - HBC v96: `androidMusicCaptionSendEnabled`, `isItemEnabled`, `useOverlays` (`fn#54438`) and
 *   its `useEffect` mount/cleanup closures (`fn#54439` / `fn#54441`), `OverlaySheet` (`fn#55354`),
 *   `getStarSignSeason()`, and 5 copy-text sites (`OverlayItem`, `Caption`, `DynamicAnimatedText`,
 *   `getBodyText`, `ReplyMomentMessage`).
 * - DEX: `UniversalFirebaseConfigModule.getAllValuesForApp(String)Map` (`classes4.dex` via
 *   `hookRNFBGetAllValuesForCustomCaptions()`), `MainApplication.onCreate` custom preset seed,
 *   and `LocketBridgeDispatcher` (`"locket:copy:"`).
 * Mechanism:
 * 1. Unlocks Music caption (`PatchFeatureId.MUSIC_CAPTION`), Keep holiday captions
 *    (`PatchFeatureId.KEEP_HOLIDAY_CAPTIONS`), and all camera overlays (`PatchFeatureId.UNLOCK_OVERLAYS`),
 *    merges custom 2-stop & 3-stop gradient presets (`⭐ Custom`) with live reload (`< 16 ms`),
 *    and injects an Akira Patches shortcut inside the Captions picker.
 * 2. Unlocks hidden native Poll, Live Streak Flame, and 12-Zodiac Star Sign cards
 *    (`PatchFeatureId.POLL_STREAK_ZODIAC_CAPTIONS`) with year-round `getStarSignSeason()` override.
 * 3. Adds live long-press clipboard copy on sent moment captions and group moment Copy support
 *    (`PatchFeatureId.COPY_TEXT`).
 * Constraint: Main overlay/Zodiac toggles require Restart; custom gradient cards and long-press
 * caption copy apply live without restarting Locket.
 */
@Suppress("unused")
val captionOverlaysAndCopyPatch = patch(
    name = "Caption overlays, polls & copy",
    description = "Unlocks Now Playing Music, Weather, Location, Review, Streak, seasonal/holiday overlays 24/7, native 2-emoji Polls, Live Streak Flame & 12-Zodiac Star Sign cards (year-round selector), live 2-stop/3-stop custom gradient presets (⭐ Custom) with picker shortcut, and live long-press copy on sent moment and Group Chat captions. [Toggle in Settings: Restart for overlays / Live for custom presets & copy]",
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
    )

    val keepHolidayCaptions by booleanOption(
        key = "keepHolidayCaptions",
        default = true,
        title = "Keep holiday & seasonal captions year-round",
        description = "Keeps holiday and dated Remote Config captions available year-round outside their seasonal date and daily hour windows.",
        required = false,
    )

    val customCaptionPresets by booleanOption(
        key = "customCaptionPresets",
        default = true,
        title = "Enable custom caption presets",
        description = "Appends your custom 2-stop & 3-stop gradient caption cards (⭐ Custom) inside Locket's in-app caption list alongside live Firebase overlays (manage cards live in Tools -> Custom caption presets).",
        required = false,
    )

    val customPresets by stringOption(
        key = "customPresets",
        default = "",
        title = "Custom gradient captions (optional)",
        description = "Semicolon-separated custom cards using '[emoji]|Text|#fromHex|#toHex[|#midHex|#textColorHex]' (omit emoji for text-only, e.g. '🚀|To the moon|#0F2027|#2C5364;|Minimal|#FF512F|#F09819'). Leave blank to configure live in-app.",
        required = false,
    ) { value -> value == null || isValidCustomPresetsSpec(value) }

    val includePollCaption by booleanOption(
        key = "includePollCaption",
        default = true,
        title = "Unlock Interactive Poll caption",
        description = "Adds Locket's native 2-emoji interactive voting Poll creator to the caption overlay drawer.",
        required = false,
    )

    val includeStreakCaption by booleanOption(
        key = "includeStreakCaption",
        default = true,
        title = "Unlock Live Streak Flame caption",
        description = "Adds Locket's native live flame streak badge to the caption overlay drawer.",
        required = false,
    )

    val includeStarSignCaption by booleanOption(
        key = "includeStarSignCaption",
        default = true,
        title = "Unlock Zodiac Star Sign caption",
        description = "Adds Locket's seasonal Zodiac star-sign overlay card to the caption overlay drawer.",
        required = false,
    )

    val zodiacOverrideSign by stringOption(
        key = "zodiacOverrideSign",
        default = "auto",
        values = mapOf(
            "Auto (Current Season)" to "auto",
            "Aries" to "aries",
            "Taurus" to "taurus",
            "Gemini" to "gemini",
            "Cancer" to "cancer",
            "Leo" to "leo",
            "Virgo" to "virgo",
            "Libra" to "libra",
            "Scorpio" to "scorpio",
            "Sagittarius" to "sagittarius",
            "Capricorn" to "capricorn",
            "Aquarius" to "aquarius",
            "Pisces" to "pisces",
        ),
        title = "Default Zodiac Star Sign",
        description = "Override the seasonal Star Sign caption card to any of the 12 Zodiac signs year-round.",
        required = false,
    ) { value -> value == null || value in ALLOWED_ZODIAC_SIGNS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_OVERLAYS)
        markFeatureAppliedInMainApplication(PatchFeatureId.POLL_STREAK_ZODIAC_CAPTIONS)
        markFeatureAppliedInMainApplication(PatchFeatureId.COPY_TEXT)

        applyPatchDefaultInMainApplication(
            PatchOptionId.CUSTOM_CAPTION_PRESETS,
            (customCaptionPresets ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.INCLUDE_POLL_CAPTION,
            (includePollCaption ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.INCLUDE_STREAK_CAPTION,
            (includeStreakCaption ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.INCLUDE_STAR_SIGN_CAPTION,
            (includeStarSignCaption ?: true).toString(),
        )
        val resolvedSign = (zodiacOverrideSign ?: "auto").takeIf { it in ALLOWED_ZODIAC_SIGNS } ?: "auto"
        applyPatchDefaultInMainApplication(PatchOptionId.ZODIAC_OVERRIDE_SIGN, resolvedSign)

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
        mutations.add(
            HermesMutation.SpoofZodiacSeason(
                configKey = "star_sign",
                mmddValueKey = "starSignCaptionImageUrl",
            ),
        )
        mutations.add(
            HermesMutation.CopyText(configKey = "getBodyText"),
        )

        queueBundleMutations("Caption overlays, polls & copy", *mutations.toTypedArray())
    }
}
