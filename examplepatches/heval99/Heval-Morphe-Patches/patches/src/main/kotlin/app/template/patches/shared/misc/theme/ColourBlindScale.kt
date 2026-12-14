package app.template.patches.shared.misc.theme

/**
 * The rating scale and good/bad pair shared by the "Colour-blind palette" patches (Sofascore, Flashscore,
 * FotMob), as `#aarrggbb`, worst to best. Chosen 2026-12-13 by search over simulated colour blindness
 * (Machado 2009, smallest CIELAB distance between any two steps: deuteranopia 23.7, protanopia 22.5,
 * tritanopia 22.4, normal 37.3) under two accessibility floors: white text on every step reaches 4.5:1
 * (WCAG AA), and every step stands out from a dark card (#171c1f) by 2:1 or more. Warm for poor ratings, cool
 * for good ones, lightest in the middle. Apps with fewer steps use [WORST], [MIDDLE_LOW], [MIDDLE_HIGH] and
 * [BEST]. The good/bad pair (blue/orange) is over 95 apart for every deficiency; day colours reach 4.5:1 on
 * white, night colours over 6:1 on dark cards.
 */
internal object ColourBlindScale {
    const val WORST = "#ff89264f"
    const val LOW = "#ff895733"
    const val MIDDLE_LOW = "#ffc15704"
    const val MIDDLE_HIGH = "#ff1e78ce"
    const val HIGH = "#ff0028e6"
    const val BEST = "#ff6a3489"

    const val GOOD_DAY = "#ff1a73d9"
    const val BAD_DAY = "#ffc25400"
    const val GOOD_NIGHT = "#ff5aa7f0"
    const val BAD_NIGHT = "#fff08a4b"

    /** [colour] (`#ffrrggbb`) with the alpha byte [alpha] (e.g. "40"), for the translucent highlight variants. */
    fun withAlpha(colour: String, alpha: String) = "#$alpha${colour.substring(3)}"

    /** [colour] (`#ffrrggbb`) as a packed Compose sRGB `Color` value (ARGB in the high 32 bits). */
    fun composeColor(colour: String): Long = colour.substring(1).toLong(16) shl 32
}
