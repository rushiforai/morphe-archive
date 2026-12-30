package app.template.extension.sofascore;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Runtime hook of "Glass navigation bar": in a dark theme (Sofascore dark or AMOLED black) the floating
 * bottom bar pill and its round first-tab button are painted with their stock colour at 90% opacity.
 * Only a dark, near-grey surface colour is changed: the light theme's white bar and any saturated
 * colour (a world-cup team colour on the first-tab button, in either theme) stay stock, as does
 * everything when the switch is off or on any error. With the "Frosted glass" option on (see
 * {@link FrostedGlass}) a grey surface colour is much more translucent ({@link #frosted}), in both themes,
 * over a blur of the page.
 */
@SuppressWarnings("unused")
public final class GlassNavigationBar {

    private static final String FEATURE = "sofascore.glass_navigation_bar";

    static final float OPACITY_DARK = 0.90f;

    /**
     * Surface opacity over the "Frosted glass" blur. Low enough that the blurred page clearly shows
     * through (0.72 / 0.62 over a 24 dp blur looked flat on the emulator, 2026-12-18), close to
     * FotMob's floating bar (59% over a 7 dp blur), so icons and labels stay readable.
     */
    static final float FROSTED_OPACITY_LIGHT = 0.40f;
    static final float FROSTED_OPACITY_DARK = 0.35f;

    /**
     * Largest difference between the RGB channels that still counts as a grey surface colour. The bar of Material You
     * "Tinted page" is system_neutral2_700, up to 46 apart with a vivid wallpaper style (0x20 left the bar solid there).
     */
    private static final int NEUTRAL_SPREAD = 0x30;

    /** Compose Color: the colour space id is in the low 6 bits, 0 is sRGB. */
    private static final long SPACE_MASK = 0x3FL;
    private static final long COLOR_WITHOUT_ALPHA_MASK = 0x00FFFFFFFFFFFFFFL;

    private GlassNavigationBar() { }

    /** Patched in after the bar's background colour is resolved: the translucent colour, or the stock one. */
    public static long tint(long composeColor) {
        try {
            if (!HevalSettings.isEnabled(FEATURE)) return composeColor;
            if (FrostedGlass.isActive()) return FrostedGlass.tint(composeColor);
            return glass(composeColor);
        } catch (Throwable failure) {
            return composeColor;
        }
    }

    /** The glass colour for a dark grey surface, any other colour unchanged. */
    static long glass(long color) {
        if ((color & SPACE_MASK) != 0L) return color;
        if (!isDark(color) || !isNeutral(color)) return color;
        return withAlpha(color, OPACITY_DARK);
    }

    /**
     * The surface colour over the "Frosted glass" blur: a grey sRGB colour becomes translucent in
     * both themes; a saturated colour (a world-cup team colour) and other colour spaces stay stock.
     */
    static long frosted(long color) {
        if (!isSrgb(color) || !isNeutral(color)) return color;
        return withAlpha(color, isDark(color) ? FROSTED_OPACITY_DARK : FROSTED_OPACITY_LIGHT);
    }

    /**
     * An sRGB Compose colour with alpha set to {@code round(255 * opacity)}; a colour that is
     * already more transparent keeps its alpha, and any other colour space is returned unchanged.
     */
    static long withAlpha(long color, float opacity) {
        if ((color & SPACE_MASK) != 0L) return color;
        int current = (int) ((color >>> 56) & 0xFFL);
        int wanted = Math.round(255f * opacity);
        if (wanted < 0) wanted = 0;
        if (wanted > 255) wanted = 255;
        if (current <= wanted) return color;
        return (color & COLOR_WITHOUT_ALPHA_MASK) | ((long) wanted << 56);
    }

    /** True for a Compose colour in the sRGB colour space (ARGB in the high 32 bits). */
    static boolean isSrgb(long color) {
        return (color & SPACE_MASK) == 0L;
    }

    /** True for an sRGB colour whose luminance is below the middle. */
    static boolean isDark(long color) {
        int red = (int) ((color >>> 48) & 0xFFL);
        int green = (int) ((color >>> 40) & 0xFFL);
        int blue = (int) ((color >>> 32) & 0xFFL);
        double luminance = (0.2126 * red + 0.7152 * green + 0.0722 * blue) / 255.0;
        return luminance < 0.5;
    }

    /** True for a grey-ish colour (the app's surface colours), false for a saturated colour. */
    static boolean isNeutral(long color) {
        int red = (int) ((color >>> 48) & 0xFFL);
        int green = (int) ((color >>> 40) & 0xFFL);
        int blue = (int) ((color >>> 32) & 0xFFL);
        int max = Math.max(red, Math.max(green, blue));
        int min = Math.min(red, Math.min(green, blue));
        return max - min <= NEUTRAL_SPREAD;
    }
}
