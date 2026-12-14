package app.template.patches.sofascore.misc.theme

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.misc.theme.ColourBlindScale.BAD_DAY
import app.template.patches.shared.misc.theme.ColourBlindScale.BAD_NIGHT
import app.template.patches.shared.misc.theme.ColourBlindScale.BEST
import app.template.patches.shared.misc.theme.ColourBlindScale.GOOD_DAY
import app.template.patches.shared.misc.theme.ColourBlindScale.GOOD_NIGHT
import app.template.patches.shared.misc.theme.ColourBlindScale.HIGH
import app.template.patches.shared.misc.theme.ColourBlindScale.LOW
import app.template.patches.shared.misc.theme.ColourBlindScale.MIDDLE_HIGH
import app.template.patches.shared.misc.theme.ColourBlindScale.MIDDLE_LOW
import app.template.patches.shared.misc.theme.ColourBlindScale.WORST
import app.template.patches.shared.misc.theme.ColourBlindScale.withAlpha
import app.template.patches.shared.misc.theme.recolourFile

// Colour-blind palette (2026-12-13, 26.11.30). The rating scale is plain `@color` tokens read by XML views,
// custom graph views and Compose (colorResource) alike: rating_10 (below 6.0) red, rating_60 orange,
// rating_65 yellow, rating_70 green, rating_80 teal, rating_90 (9.0 and up) blue, rating_00 grey for "no
// rating" (kept). Under simulated colour blindness (Machado 2009, CIELAB distance) the stock scale has pairs
// that look almost the same: smallest distance 7.7 for deuteranopia and 1.7 for protanopia (red 10 vs
// green 70, orange vs yellow). The replacement runs warm for poor ratings and cool for good ones, with
// lightness falling away from the 6.5-7.0 middle on both sides: smallest distance 23.7 (deuteranopia), 22.5
// (protanopia), 22.4 (tritanopia), 37.3 (normal). Every badge also passes WCAG AA for its white text
// (4.5:1 or more; stock goes down to 2.1:1 on yellow) and stands out from the night card (#171c1f) by 2:1
// or more. The rating colours have no night values in the app, so one set serves both themes.
// The good/bad pairs (`success`/`error`, used for penalties scored/missed and form-like marks, and
// `sentiment_positive`/`sentiment_negative`) become blue/orange: the stock green/red sentiment pair is
// 13.8 apart for deuteranopia, blue/orange over 100; the day orange and blue reach 4.5:1 on white. Left alone: the team colours (home green and away blue
// already differ for colour-blind people), live red, heatmaps (an intensity scale read by lightness), and a
// few Compose colour constants that are not rating colours. Seen on the emulator 2026-12-13: the box score
// rating badges show the new scale.

private const val DAY_COLORS = "res/values/colors.xml"
private const val NIGHT_COLORS = "res/values-night/colors.xml"

/** Stock day value -> replacement, per token. */
internal val COLOUR_BLIND_DAY: Map<String, Pair<String, String>> = mapOf(
    "rating_10" to ("#ffdc0c00" to WORST),
    "rating_60" to ("#ffed7e07" to LOW),
    "rating_65" to ("#ffd9af00" to MIDDLE_LOW),
    "rating_70" to ("#ff00c424" to MIDDLE_HIGH),
    "rating_80" to ("#ff00adc4" to HIGH),
    "rating_90" to ("#ff374df5" to BEST),
    "success" to ("#ff15b168" to GOOD_DAY),
    "error" to ("#ffc7361f" to BAD_DAY),
    "sentiment_positive" to ("#ff0bb32a" to GOOD_DAY),
    "sentiment_positive_highlight" to ("#400bb32a" to withAlpha(GOOD_DAY, "40")),
    "sentiment_negative" to ("#ffcb1818" to BAD_DAY),
    "sentiment_negative_highlight" to ("#40cb1818" to withAlpha(BAD_DAY, "40")),
)

/** Night overrides that exist in the app: the lighter blue/orange keep their contrast on dark surfaces. */
internal val COLOUR_BLIND_NIGHT: Map<String, Pair<String, String>> = mapOf(
    "success" to ("#ff39b57a" to GOOD_NIGHT),
    "error" to ("#ffe35c47" to BAD_NIGHT),
    "sentiment_positive" to ("#ff46c252" to GOOD_NIGHT),
    "sentiment_positive_highlight" to ("#4046c252" to withAlpha(GOOD_NIGHT, "40")),
    "sentiment_negative" to ("#ffe73b3b" to BAD_NIGHT),
    "sentiment_negative_highlight" to ("#40e73b3b" to withAlpha(BAD_NIGHT, "40")),
)

@Suppress("unused")
val colourBlindPalettePatch = resourcePatch(
    name = "Colour-blind palette",
    description = "Recolours ratings and good or bad marks so they are easier to tell apart with colour blindness.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    execute {
        // Every stock value is checked first: a palette rework fails the patch instead of half-applying.
        recolourFile(DAY_COLORS, COLOUR_BLIND_DAY)
        recolourFile(NIGHT_COLORS, COLOUR_BLIND_NIGHT)
    }
}
