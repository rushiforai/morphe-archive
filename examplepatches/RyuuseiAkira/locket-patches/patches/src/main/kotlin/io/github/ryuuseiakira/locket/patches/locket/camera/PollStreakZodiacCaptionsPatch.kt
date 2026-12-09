// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/PollStreakZodiacCaptionsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock native Poll, Live Streak & 12-Zodiac Star Sign captions + Zodiac spoofer
//
// Upstream concept & attribution (GPL-3.0):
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
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hookRNFBGetAllValuesForCustomCaptions
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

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

/**
 * Attachment:
 * - DEX (`UniversalFirebaseConfigModule.getAllValuesForApp` via `LocketCaptionPresets`): merges
 *   enabled native `poll`, `streak`, and `star_sign` local caption entries into `overlay_items`.
 * - HBC v96 (`getStarSignSeason()`): overrides the computed `month * 100 + day` season selector
 *   behind `RNFBConfigModule["star_sign"]` so any of the 12 Zodiac signs can be displayed year-round.
 * Constraint: Depends on `unlockOverlaysPatch`; restart required after changing caption toggles or Zodiac sign.
 */
@Suppress("unused")
val pollStreakZodiacCaptionsPatch = patch(
    name = "Poll, Streak & 12-Zodiac captions",
    description = "Unlocks Locket's hidden native 2-emoji interactive Poll creator, Live Flame Streak pill, and Zodiac Star Sign caption cards, plus lets you pick any of the 12 Zodiac signs all year round. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAPTIONS)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch, unlockOverlaysPatch)

    val includePollCaption by booleanOption(
        key = "includePollCaption",
        default = true,
        title = "Unlock Interactive Poll caption",
        description = "Adds Locket's native 2-emoji interactive voting Poll creator to the caption overlay drawer.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val includeStreakCaption by booleanOption(
        key = "includeStreakCaption",
        default = true,
        title = "Unlock Live Streak Flame caption",
        description = "Adds Locket's native live flame streak badge to the caption overlay drawer.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val includeStarSignCaption by booleanOption(
        key = "includeStarSignCaption",
        default = true,
        title = "Unlock Zodiac Star Sign caption",
        description = "Adds Locket's seasonal Zodiac star-sign overlay card to the caption overlay drawer.",
        required = false,
    ) { value -> value == null || value == true || value == false }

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
        markFeatureAppliedInMainApplication(PatchFeatureId.POLL_STREAK_ZODIAC_CAPTIONS)

        applyPatchDefaultInMainApplication(PatchOptionId.INCLUDE_POLL_CAPTION, (includePollCaption ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.INCLUDE_STREAK_CAPTION, (includeStreakCaption ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.INCLUDE_STAR_SIGN_CAPTION, (includeStarSignCaption ?: true).toString())

        val resolvedSign = (zodiacOverrideSign ?: "auto").takeIf { it in ALLOWED_ZODIAC_SIGNS } ?: "auto"
        applyPatchDefaultInMainApplication(PatchOptionId.ZODIAC_OVERRIDE_SIGN, resolvedSign)

        hookRNFBGetAllValuesForCustomCaptions()

        queueBundleMutations(
            "Poll, Streak & 12-Zodiac captions",
            HermesMutation.SpoofZodiacSeason(
                configKey = "star_sign",
                mmddValueKey = "starSignCaptionImageUrl",
            ),
        )
    }
}
