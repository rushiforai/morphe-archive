package app.template.patches.flashscore.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.flashscore.controls.FLASHSCORE_EXTENSION
import app.template.patches.shared.Constants.COMPATIBILITY_FLASHSCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.theme.ColourBlindScale.BAD_DAY
import app.template.patches.shared.misc.theme.ColourBlindScale.BEST
import app.template.patches.shared.misc.theme.ColourBlindScale.GOOD_DAY
import app.template.patches.shared.misc.theme.ColourBlindScale.HIGH
import app.template.patches.shared.misc.theme.ColourBlindScale.LOW
import app.template.patches.shared.misc.theme.ColourBlindScale.MIDDLE_HIGH
import app.template.patches.shared.misc.theme.ColourBlindScale.MIDDLE_LOW
import app.template.patches.shared.misc.theme.ColourBlindScale.WORST
import app.template.patches.shared.misc.theme.recolourFile

// Colour-blind palette (2026-12-13, 26.12.1). Player ratings use six `@color` tokens: rating_best (blue),
// rating_A (dark green) down to rating_E (red); rating_nan (grey, "no rating") is kept. The only code
// reference is the Compose colour table that resolves every token by resource id (no hard-coded copies), so
// recolouring the resources reaches the View screens. None of these tokens has a night value. The Compose match
// screens (lineup pitch, player stats, rating badges) do NOT read them: they take hex strings from a rating scale
// object (best colour, "no rating" grey, threshold -> colour map). The server sends one scale per sport
// (BadgesRatingScalesProviderImpl) and a static fallback pairs 8.0 / 7.0 / 6.5 / 6.0 / 0 with "0B7929" /
// "76B100" / "F3A000" / "EC6B07" / "DC0000", best "0033FF", grey "555E61". Both go through the scale's one
// constructor, so its best colour and map are passed through the extension's RatingScale, which swaps the stock
// palette colours and leaves anything else alone (found 2026-12-13: the emulator still showed stock colours on
// the lineup pitch after the resource edit, and again after rewriting only the fallback strings). Under simulated
// colour blindness (Machado 2009, CIELAB distance) the stock scale has near-identical pairs: smallest distance
// 6.1 for deuteranopia and 1.2 for protanopia (dark green A vs red E). The replacement is the same six-step
// scale as Sofascore's palette: warm for poor grades, cool for good ones, lightness falling away from the
// middle on both sides, so every pair is at least 22.4 apart for deuteranopia, protanopia and tritanopia,
// and white text on every badge reaches 4.5:1 (WCAG AA; stock C has 2.1:1). `functional_positive` /
// `functional_negative` (green/red feedback colours, no aliases) become blue/orange. Left alone: live red
// (`background_live`), team and sport colours, `status_win`.

private const val DAY_COLORS = "res/values/colors.xml"

/** Stock value -> replacement, per token. */
internal val FLASHSCORE_COLOUR_BLIND: Map<String, Pair<String, String>> = mapOf(
    "rating_best" to ("#ff0033ff" to BEST),
    "rating_A" to ("#ff0b7929" to HIGH),
    "rating_B" to ("#ff76b100" to MIDDLE_HIGH),
    "rating_C" to ("#fff3a000" to MIDDLE_LOW),
    "rating_D" to ("#ffec6b07" to LOW),
    "rating_E" to ("#ffdc0000" to WORST),
    "functional_positive" to ("#ff1ab546" to GOOD_DAY),
    "functional_negative" to ("#ffdc0000" to BAD_DAY),
)

private val colourBlindResourcePatch = resourcePatch {
    compatibleWith(COMPATIBILITY_FLASHSCORE)

    execute {
        // Every stock value is checked first: a palette rework fails the patch instead of half-applying.
        recolourFile(DAY_COLORS, FLASHSCORE_COLOUR_BLIND)
    }
}

/** Stock hex string of the rating scale -> replacement (`RRGGBB`); the extension's RatingScale.TABLE mirrors it. */
internal val FLASHSCORE_RATING_CONFIG: Map<String, String> = mapOf(
    "0B7929" to HIGH, "76B100" to MIDDLE_HIGH, "F3A000" to MIDDLE_LOW, "EC6B07" to LOW, "DC0000" to WORST, "0033FF" to BEST,
).mapValues { (_, colour) -> colour.substring(3).uppercase() }

internal const val FLASHSCORE_RATING_SCALE = "Lapp/template/extension/flashscore/RatingScale;"

/** The rating scale's static initializer (the built-in fallback): every stock colour string plus the "no rating" grey. */
internal object RatingConfigFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = FLASHSCORE_RATING_CONFIG.keys.toList() + "555E61",
)

/** The scale's constructor: (best colour, "no rating" colour, threshold -> colour map). */
internal val RATING_SCALE_INIT_PARAMETERS = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;")

@Suppress("unused")
val colourBlindPalettePatch = bytecodePatch(
    name = "Colour-blind palette",
    description = "Recolours ratings and good or bad marks so they are easier to tell apart with colour blindness.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FLASHSCORE)
    dependsOn(colourBlindResourcePatch)
    extendWith(FLASHSCORE_EXTENSION)

    execute {
        val scale = RatingConfigFingerprint.classDef
        val init = mutableClassDefBy(scale).methods.singleOrNull { m ->
            m.name == "<init>" && m.parameterTypes.map { it.toString() } == RATING_SCALE_INIT_PARAMETERS
        } ?: throw PatchException("${scale.type} has no (String, String, Map) constructor")
        // Before anything reads them: the best colour (p1) and the threshold map (p3); "no rating" (p2) stays.
        init.addInstructionsChecked(
            0,
            """
                invoke-static {p1}, $FLASHSCORE_RATING_SCALE->colour(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
                invoke-static {p3}, $FLASHSCORE_RATING_SCALE->scale(Ljava/util/Map;)Ljava/util/Map;
                move-result-object p3
            """.trimIndent(),
        )
    }
}
