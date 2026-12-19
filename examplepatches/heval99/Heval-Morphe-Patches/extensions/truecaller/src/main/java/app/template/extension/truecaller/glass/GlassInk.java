package app.template.extension.truecaller.glass;

/**
 * Tab colours on glass whose colour was chosen on the Navigation bar page (Tint colour Light or
 * Dark): the app's own tab colours stay where they are readable on that glass, otherwise
 * high-contrast ones are used. On Auto the glass follows the app's theme, so the app's colours are
 * kept as they are. Plain Java, so a JVM unit test can check it.
 *
 * <p>Contrast is measured against an approximation of what is behind the tabs: the glass colour at
 * its resting opacity over the window colour (GlassSurface.inkBackground), plus the selection ink
 * for the selected tab. A frosted bar really shows the blurred page, so busy or image-heavy pages
 * can still lower the contrast.
 */
final class GlassInk {

    /** Glass colours of the Light and Dark tint choices (Morphe's glass bar colours). */
    static final int LIGHT_GLASS = 0xFFF2F2F7;

    static final int DARK_GLASS = 0xFF1C1C1E;

    /** WCAG AA for text: a tab's icon and label share one colour, so the label's 4.5:1 decides. */
    static final double LABEL_CONTRAST = 4.5;

    /** WCAG AA for graphics: the search button has only an icon. */
    static final double ICON_CONTRAST = 3.0;

    /** Fallback colours: selected and other tabs on dark glass (about 17:1 and 7.7:1 on DARK_GLASS). */
    static final int SELECTED_ON_DARK = 0xFFFFFFFF;

    static final int OTHER_ON_DARK = 0xFFAEAEB2;

    /** Fallback colours on light glass (about 18.8:1 and 5.4:1 on LIGHT_GLASS). */
    static final int SELECTED_ON_LIGHT = 0xFF000000;

    static final int OTHER_ON_LIGHT = 0xFF636366;

    private GlassInk() {
    }

    static int glassColor(boolean dark) {
        return dark ? DARK_GLASS : LIGHT_GLASS;
    }

    /** The glass colour at {@code alpha} (0-255) over the opaque {@code base} (0: the glass alone). */
    static int glassOver(boolean dark, int alpha, int base) {
        final int glass = glassColor(dark);
        if (base == 0) {
            return glass;
        }
        final int clamped = Math.max(0, Math.min(255, alpha));
        return over((glass & 0x00FFFFFF) | (clamped << 24), base | 0xFF000000);
    }

    /**
     * The colour a tab is drawn in. On Auto ({@code chosen} false) the app's colour as it is; on a
     * chosen Light or Dark glass the app's colour when it reaches 4.5:1 on {@code background}, else
     * the first fallback that does (the glass's own tone first; on half-transparent glass that ends
     * up mid-grey the other tone), else the most readable of black and white.
     * An unknown app colour (0) stays 0 on Auto.
     */
    static int tabInk(int appColor, boolean selected, boolean chosen, boolean darkGlass, int background) {
        if (!chosen) {
            return appColor;
        }
        final int[] fallbacks = selected
                ? new int[] { extreme(darkGlass), extreme(!darkGlass) }
                : new int[] { grey(darkGlass), extreme(darkGlass), grey(!darkGlass), extreme(!darkGlass) };
        return pick(appColor, fallbacks, background, LABEL_CONTRAST);
    }

    /** The search button's icon colour: an unselected tab's colour (3:1 for an icon), never unknown. */
    static int iconInk(int appOtherColor, boolean chosen, boolean darkGlass, int background) {
        if (!chosen && appOtherColor != 0) {
            return appOtherColor;
        }
        final int[] fallbacks = { grey(darkGlass), extreme(darkGlass), grey(!darkGlass), extreme(!darkGlass) };
        return pick(chosen ? appOtherColor : 0, fallbacks, background, ICON_CONTRAST);
    }

    private static int pick(int appColor, int[] fallbacks, int background, double minimum) {
        if (appColor != 0 && readable(appColor, background, minimum)) {
            return appColor;
        }
        for (int fallback : fallbacks) {
            if (readable(fallback, background, minimum)) {
                return fallback;
            }
        }
        final int opaque = background | 0xFF000000;
        return contrast(SELECTED_ON_DARK, opaque) >= contrast(SELECTED_ON_LIGHT, opaque)
                ? SELECTED_ON_DARK : SELECTED_ON_LIGHT;
    }

    private static int extreme(boolean dark) {
        return dark ? SELECTED_ON_DARK : SELECTED_ON_LIGHT;
    }

    private static int grey(boolean dark) {
        return dark ? OTHER_ON_DARK : OTHER_ON_LIGHT;
    }

    /** The selection pill against the glass on a chosen tint: at least 1.5:1, so the selected tab shows. */
    static final double SELECTION_CONTRAST = 1.5;

    /** Strongest selection ink alpha (the shipped inks use 0x17). */
    static final int MAX_SELECTION_ALPHA = 0x80;

    /**
     * The selection pill's ink. On Auto the shipped ink as it is; on a chosen Light or Dark tint the
     * same ink (white on dark glass, black on light glass) made stronger until the pill reaches 1.5:1
     * against {@code background}; if it cannot within MAX_SELECTION_ALPHA, the other of white and
     * black, else the strongest ink tried.
     */
    static int selectionInk(int shippedInk, boolean chosen, boolean darkGlass, int background) {
        if (!chosen) {
            return shippedInk;
        }
        final int base = (shippedInk >>> 24) & 0xFF;
        final int ink = shippedInk & 0x00FFFFFF;
        final int other = (ink == 0x00FFFFFF) ? 0 : 0x00FFFFFF;
        for (int colour : new int[] { ink, other }) {
            for (int alpha = base; alpha <= MAX_SELECTION_ALPHA; alpha += 4) {
                final int candidate = (alpha << 24) | colour;
                if (readable(over(candidate, background | 0xFF000000), background, SELECTION_CONTRAST)) {
                    return candidate;
                }
            }
        }
        return (MAX_SELECTION_ALPHA << 24) | ink;
    }

    /** Whether {@code color} (its alpha drawn over the glass) reaches {@code minimum} contrast on it. */
    static boolean readable(int color, int glass, double minimum) {
        final int opaqueGlass = glass | 0xFF000000;
        return contrast(over(color, opaqueGlass), opaqueGlass) >= minimum;
    }

    /** {@code color} drawn with its alpha over the opaque {@code base}; the result is opaque. */
    static int over(int color, int base) {
        final int alpha = (color >>> 24) & 0xFF;
        final int red = mix((color >> 16) & 0xFF, (base >> 16) & 0xFF, alpha);
        final int green = mix((color >> 8) & 0xFF, (base >> 8) & 0xFF, alpha);
        final int blue = mix(color & 0xFF, base & 0xFF, alpha);
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }

    private static int mix(int top, int bottom, int alpha) {
        return Math.round((top * alpha + bottom * (255 - alpha)) / 255f);
    }

    /** WCAG relative luminance of an opaque colour (its alpha is ignored). */
    static double luminance(int color) {
        return 0.2126 * linear((color >> 16) & 0xFF) + 0.7152 * linear((color >> 8) & 0xFF)
                + 0.0722 * linear(color & 0xFF);
    }

    private static double linear(int channel) {
        final double value = channel / 255.0;
        return (value <= 0.03928) ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }

    /** WCAG contrast ratio of two opaque colours, 1 to 21. */
    static double contrast(int first, int second) {
        final double a = luminance(first);
        final double b = luminance(second);
        return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
    }
}
