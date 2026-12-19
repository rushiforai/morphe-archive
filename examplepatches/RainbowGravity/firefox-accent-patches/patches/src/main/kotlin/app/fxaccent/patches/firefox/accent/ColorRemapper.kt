package app.fxaccent.patches.firefox.accent

/**
 * Maps the purple colors of Firefox to the matching tones of a chosen color.
 *
 * Every tone keeps its OKLCH lightness, so light/dark contrast stays as Firefox designed it.
 * The hue is rotated by the difference between the chosen color and the reference violet,
 * and the saturation (chroma relative to the most the sRGB gamut allows) is scaled by the
 * ratio of their saturations.
 *
 * @param seed The chosen color, 0xRRGGBB.
 * @param includeSurfaces Whether to also recolor the violet-tinted grays.
 * @param includeNeutrals Whether to also match the neutral grays. They keep their color here,
 *                        and are only replaced by system colors.
 * @param includeInformation Whether to also match the blue information colors, kept as they are like the
 *                           neutral grays.
 */
internal class ColorRemapper(
    seed: Int,
    includeSurfaces: Boolean,
    includeNeutrals: Boolean = false,
    includeInformation: Boolean = false,
) {

    private val mapping: Map<Int, Int>

    init {
        val reference = OkLch.fromRgb(PurplePalette.REFERENCE)
        val chosen = OkLch.fromRgb(seed)

        val hueShift = chosen.h - reference.h
        val saturationScale = saturation(chosen) / saturation(reference)

        val colors = PurplePalette.ACCENT + if (includeSurfaces) PurplePalette.SURFACES else emptySet()

        fun recolor(rgb: Int, hue: Double): Int {
            val original = OkLch.fromRgb(rgb)
            val maxChroma = OkLch.maxChroma(original.l, hue)
            val chroma = (saturation(original) * saturationScale).coerceIn(0.0, 1.0) * maxChroma
            return OkLch(original.l, chroma, hue).toRgbOrNull() ?: rgb
        }

        // The purple of Firefox itself: every color stays as it is (the tinted backgrounds would take its hue).
        val original = seed == PurplePalette.REFERENCE

        mapping = colors.associateWith { rgb ->
            if (original) rgb else recolor(rgb, (OkLch.fromRgb(rgb).h + hueShift).mod(360.0))
        } +
            // Not violet: rotating their hue would not land on the chosen one, so they take it as it is.
            (if (includeSurfaces) {
                PurplePalette.TINTED.associateWith { rgb -> if (original) rgb else recolor(rgb, chosen.h) }
            } else {
                emptyMap()
            }) +
            (if (includeNeutrals) PurplePalette.NEUTRALS.associateWith { it } else emptyMap()) +
            (if (includeInformation) PurplePalette.INFORMATION.associateWith { it } else emptyMap())
    }

    /** The recolored color for [argb] with its alpha kept, or null if it is not a purple of Firefox. */
    fun remap(argb: Int): Int? {
        val rgb = mapping[argb and 0xFFFFFF] ?: return null
        return (argb and 0xFF000000.toInt()) or rgb
    }

    /** A readable table of the mapping, for the patch log. */
    fun describe() = mapping.entries.joinToString("\n") { (from, to) -> "  #%06X -> #%06X".format(from, to) }

    private companion object {
        fun saturation(color: OkLch): Double {
            val max = OkLch.maxChroma(color.l, color.h)
            return if (max <= 1e-6) 0.0 else (color.c / max).coerceIn(0.0, 1.0)
        }
    }
}

/**
 * Parses #RRGGBB, #AARRGGBB, #RGB or #ARGB.
 *
 * @return The color as 0xAARRGGBB, or null if [text] is not a color.
 */
internal fun parseColorOrNull(text: String?): Int? {
    val hex = text?.trim()?.removePrefix("#") ?: return null
    if (hex.any { it.lowercaseChar() !in "0123456789abcdef" }) return null

    val expanded = when (hex.length) {
        3 -> "ff" + hex.map { "$it$it" }.joinToString("")
        4 -> hex.map { "$it$it" }.joinToString("")
        6 -> "ff$hex"
        8 -> hex
        else -> return null
    }
    return expanded.toLong(16).toInt()
}

internal fun formatColor(argb: Int) = "#%08x".format(argb)
