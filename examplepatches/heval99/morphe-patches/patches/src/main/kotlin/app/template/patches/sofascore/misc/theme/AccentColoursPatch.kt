package app.template.patches.sofascore.misc.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.misc.theme.Accent
import app.template.patches.shared.misc.theme.CLUB_COLOURS
import app.template.patches.shared.misc.theme.accent
import app.template.patches.shared.misc.theme.addColours
import app.template.patches.shared.misc.theme.argb
import app.template.patches.shared.misc.theme.deriveAccent
import app.template.patches.shared.misc.theme.opaqueColor
import app.template.patches.shared.misc.theme.parseHex
import app.template.patches.shared.misc.theme.recolourFile
import app.template.patches.shared.misc.theme.writeNewResource

// Accent colours (2026-12-01, static only on 26.11.16, runtime NOT_RUN). Sofascore's palette is plain
// `@color` tokens (values/colors.xml, night overrides in values-night/colors.xml) read by XML views and
// by Compose (colorResource), so a resource-only change reaches both. The brand accent family is
// `primary_default` (#374df5 day, #7a84ff night), its alpha variants (_0, _10, _40, _60), `primary_highlight`,
// `accent_bg_primary_tonal` and the darker `primary_variant` (day #2c3ec4; its night value #272c32 is a
// grey surface, not an accent, and stays). Left alone on purpose: the surfaces (surface_*, "AMOLED black"
// and "Material You backgrounds" own them), away_primary* (the same blue, but it is the away team's colour), ad_label_text, the
// launcher background and every meaning colour (home green, live, error, rating, promotion, heatmap).
// Club and custom colours write computed values; Material You adds values-v31 and values-night-v31
// entries (system_accent1) and, for the alpha tokens, colour state lists with android:alpha.

private const val DAY_COLORS = "res/values/colors.xml"
private const val NIGHT_COLORS = "res/values-night/colors.xml"

internal const val SCHEME_MATERIAL_YOU = "Material You (Android 12+)"
internal const val SCHEME_CUSTOM = "Custom colour"
internal const val MATERIAL_YOU_NIGHT_TONE = 400

private val SCHEME_VALUES: Map<String, String> = CLUB_COLOURS.associate { it.name to it.name } +
    mapOf(SCHEME_MATERIAL_YOU to SCHEME_MATERIAL_YOU, SCHEME_CUSTOM to SCHEME_CUSTOM)

/** One accent token: its stock day and night values, checked before it is changed. */
internal class AccentToken(val name: String, val dayStock: String, val nightStock: String?, val variant: Boolean = false) {
    /** The alpha byte of the stock value (0xff for `#rrggbb`); the recoloured value keeps it. */
    val dayAlpha get() = alphaOf(dayStock)
    val nightAlpha get() = nightStock?.let(::alphaOf)

    private fun alphaOf(stock: String): Int =
        stock.removePrefix("#").let { if (it.length == 8) it.substring(0, 2).toInt(16) else 0xFF }
}

internal val ACCENT_TOKENS = listOf(
    AccentToken("primary_default", "#ff374df5", "#ff7a84ff"),
    AccentToken("primary_default_0", "#00374df5", null),
    AccentToken("primary_default_10", "#1a374df5", "#1a7a84ff"),
    AccentToken("primary_default_40", "#66374df5", "#667a84ff"),
    AccentToken("primary_default_60", "#99374df5", "#997a84ff"),
    AccentToken("primary_highlight", "#26374df5", "#407a84ff"),
    AccentToken("accent_bg_primary_tonal", "#14374df5", "#147a84ff"),
    // Day only: the night value is a grey surface colour.
    AccentToken("primary_variant", "#ff2c3ec4", null, variant = true),
)

private val schemeOption = stringOption(
    key = "scheme",
    default = SCHEME_MATERIAL_YOU,
    values = SCHEME_VALUES,
    title = "Colour scheme",
    description = "A club's colours, the Material You colours of the phone's wallpaper (Android 12 and newer; " +
        "older phones keep the stock blue), or the colour entered below.",
    required = true,
) { it != null } // Not restricted to SCHEME_VALUES here: a rejected option value is only a warning in the patcher
// and the option silently falls back to its default (Material You), so execute (accentForScheme) fails loudly
// on an unknown, case-sensitive value instead. Manager's choice list comes from `values` and cannot send one.

private val customColourOption = stringOption(
    key = "customColour",
    default = null,
    title = "Custom colour",
    description = "A colour as #RRGGBB, for example #2E7D32. Used only when the scheme is \"Custom colour\". " +
        "It is darkened in the light theme and lightened in the dark theme where it would be hard to read.",
    required = false,
) { true } // Checked in execute, which can say what is wrong.

/** The colours the patch writes for one scheme, or null for Material You. */
internal fun accentForScheme(scheme: String, customColour: String?): Accent? = when (scheme) {
    SCHEME_MATERIAL_YOU -> null
    SCHEME_CUSTOM -> {
        val rgb = parseHex(customColour)
            ?: throw PatchException(
                "\"Custom colour\" is not a colour: \"${customColour.orEmpty().trim()}\". Use #RRGGBB, for example #2E7D32.",
            )
        deriveAccent(rgb)
    }
    else -> (CLUB_COLOURS.singleOrNull { it.name == scheme }
        ?: throw PatchException("Unknown colour scheme \"$scheme\"; use a listed club, \"$SCHEME_MATERIAL_YOU\" or \"$SCHEME_CUSTOM\"."))
        .accent()
}

/** The computed `<color>` text of [token] for [rgb], keeping the stock alpha. */
internal fun AccentToken.dayValue(accent: Accent): String =
    argb(dayAlpha, if (variant) accent.dayVariant else accent.day).opaqueColor()

internal fun AccentToken.nightValue(accent: Accent): String? =
    nightAlpha?.let { argb(it, accent.night).opaqueColor() }

/**
 * Day tone 600 is Material 3's primary and 700 the darker day variant. Night is tone 400, not M3's tone 80
 * (system_accent1_200): the label on the accent (`on_color_primary`, #fcfcfe) needs contrast too. With the
 * framework's default palette (#7a90c8) tone 400 gives the label 3.1:1 and reads 4.46:1 against the night
 * surface (#272c32); tone 200 would give the label only 1.7:1. The 4.46:1 against the surface (just under
 * 4.5) is accepted as the compromise. Tones follow the wallpaper, the ratios stay about the same.
 */
private fun ResourcePatchContext.materialYou() {
    // The stock tokens must still be there (a palette rework fails the patch instead of changing nothing).
    recolourFile(DAY_COLORS, ACCENT_TOKENS.associate { it.name to (it.dayStock to null) })
    recolourFile(NIGHT_COLORS, ACCENT_TOKENS.filter { it.nightStock != null }
        .associate { it.name to (it.nightStock!! to null) })

    fun system(tone: Int) = "@android:color/system_accent1_$tone"
    fun alphaList(tone: Int, alpha: Int) =
        "<selector xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
            "    <item android:alpha=\"${"%.3f".format(java.util.Locale.ROOT, alpha / 255.0)}\" android:color=\"${system(tone)}\" />\n" +
            "</selector>\n"

    val day = linkedMapOf<String, String>()
    val night = linkedMapOf<String, String>()
    for (token in ACCENT_TOKENS) {
        val opaque = token.dayAlpha == 0xFF
        if (opaque) {
            day[token.name] = system(if (token.variant) 700 else 600)
            if (token.nightStock != null) night[token.name] = system(MATERIAL_YOU_NIGHT_TONE)
        } else {
            // A <color> cannot carry an alpha on a reference; a colour state list can (API 23+).
            writeNewResource("res/color-v31/${token.name}.xml", alphaList(600, token.dayAlpha))
            token.nightAlpha?.let { writeNewResource("res/color-night-v31/${token.name}.xml", alphaList(MATERIAL_YOU_NIGHT_TONE, it)) }
        }
    }
    addColours("res/values-v31/colors.xml", day)
    addColours("res/values-night-v31/colors.xml", night)
}

@Suppress("unused")
val accentColoursPatch = resourcePatch(
    name = "Accent colours",
    description = "Recolours the app's accent with your club's colours, Material You or a colour you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    schemeOption()
    customColourOption()

    execute {
        val scheme = schemeOption.value?.trim().orEmpty().ifEmpty { SCHEME_MATERIAL_YOU }
        val accent = accentForScheme(scheme, customColourOption.value)
        if (accent == null) {
            materialYou()
            return@execute
        }
        recolourFile(DAY_COLORS, ACCENT_TOKENS.associate { it.name to (it.dayStock to it.dayValue(accent)) })
        recolourFile(NIGHT_COLORS, ACCENT_TOKENS.filter { it.nightStock != null }
            .associate { it.name to (it.nightStock!! to it.nightValue(accent)!!) })
    }
}
