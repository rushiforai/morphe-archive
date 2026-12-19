package app.fxaccent.patches.firefox.accent

/**
 * The purple colors of Firefox 162 that this patch recolors, as 0xRRGGBB.
 *
 * The colors are matched by RGB only, and the alpha of every use is kept,
 * so alpha variants such as novaViolet10A50 (#80E5D6FF) are covered by their base color.
 *
 * Source: mobile/android/android-components/components/ui/colors (nova_colors.xml, NovaColors.kt,
 * photon_colors.xml, PhotonColors.kt) and compose/base theme/AcornColors.kt.
 */
internal object PurplePalette {

    /** Reference tone. The hue and saturation of the chosen color replace those of this color. */
    const val REFERENCE = 0x764EDD // novaViolet50

    /** The accent: buttons, switches, links, selection, focus, icons of the private mode. */
    val ACCENT = setOf(
        // Nova Violet 0..90
        0xF5ECFF, 0xE5D6FF, 0xCDB7FF, 0xB393FF, 0x956EFF,
        0x764EDD, 0x5939A8, 0x3E2976, 0x271C48, 0x161423,
        // Photon Violet 05..90 (overscroll glow, text cursor, add-ons, reader view, notification)
        0xE7DFFF, 0xD9BFFF, 0xCB9EFF, 0xC689FF, 0xAB71FF,
        0x9059FF, 0x7542E5, 0x592ACB, 0x45278D, 0x321C64,
        // Protection panel banner gradient (ProtectionPanelBanner.kt)
        0xE9DAFB,
        // Background of the mobile device icon (synced tabs, send tab)
        0xD4C1FA,
    )

    /**
     * Violet-tinted grays: surfaces and text of the light/dark themes and the dark violet
     * background of the private mode.
     */
    val SURFACES = setOf(
        // Nova Violet Desaturated 0..90
        0xF2F0F8, 0xE2DCF2, 0xCAC1E4, 0xB0A3D2, 0x9484BD,
        0x75669F, 0x584A7D, 0x3E315F, 0x281D44, 0x180E30,
        // Private color scheme literals (AcornColors.kt) and their XML twins
        0x332752, 0x0D0321, 0x20163A, 0x11042B,
        // Photon Ink 05..90 (light theme overscroll, text)
        0x393473, 0x342F6D, 0x312A64, 0x2E255D, 0x2B2156,
        0x291D4F, 0x271948, 0x241541, 0x20123A, 0x1D1133,
        // Dark splash screen background
        0x210340,
        // Protections dashboard chip (dark and private themes), private toolbar outline on the homepage
        0x3D3264, 0xD9D0F5, 0x564A75,
    )

    /**
     * Tinted backgrounds of other hues: the gradient of the homepage ("edge to edge" wallpaper, the default
     * since 162), pink in the light theme and navy in the dark theme. They take the hue of the chosen color,
     * not a rotated one, and follow the same system palette as the other backgrounds.
     */
    val TINTED = setOf(
        // homepage_edge_to_edge_gradient_start / _end, light theme
        0xF7EAE8, 0xF8F3F4,
        // homepage_edge_to_edge_gradient_start / _end, dark theme
        0x0A1A3B, 0x293564,
    )

    /**
     * Nova Gray 0..90: backgrounds, surfaces and containers of the light and dark themes.
     * Only replaced by the system palette (Android 12+), never by the static accent color.
     * Black and white (OLED theme, lowest surface) are not in it and stay as they are.
     */
    val NEUTRALS = setOf(
        0xFCFBFF, 0xF7F6FB, 0xEFEDF2, 0xE3E2E7, 0xD6D5DA,
        0xC7C6CB, 0xB7B6BA, 0xA6A4A9, 0x949297, 0x817F84,
        0x67666A, 0x515054, 0x3F3E42, 0x312F33, 0x252428,
        0x1D1B1F, 0x171519, 0x131215, 0x121114,
    )

    /**
     * The "information" blue of AcornColors (novaBlue50 in the light theme, novaBlue30 in the dark and private
     * themes): the notification dot of the main menu button and the badges of menu items.
     * Only replaced by the system accent palette (Android 12+); without system colors it stays blue.
     */
    val INFORMATION = setOf(0x455FE7, 0x70ABFF)
}
