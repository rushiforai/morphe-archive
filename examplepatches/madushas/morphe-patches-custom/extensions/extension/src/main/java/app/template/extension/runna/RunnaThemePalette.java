package app.template.extension.runna;

import app.template.extension.shared.settings.MorpheTheme;
import java.util.Map;

/**
 * Maps the runtime colour table onto the native Morphe settings surface.
 *
 * <p>The app itself is re-themed by rewriting the Hermes bundle, but the
 * settings screen is an ordinary Android view tree with its own colours. It
 * has to be painted from the same table, otherwise the screen the user picks
 * the colours in would not look like the app they picked them for.</p>
 *
 * <p>Pure logic on purpose: the table arrives already parsed
 * ({@link RunnaThemeRuntime#parseTable}) and the result is a plain
 * {@link MorpheTheme}, so the mapping can be unit tested off-device.</p>
 */
public final class RunnaThemePalette {
    /** Runna's own palette, used for every slot the user left alone. */
    static final int STOCK_BACKGROUND = 0xFF181B21;
    static final int STOCK_SURFACE = 0xFF252B34;
    static final int STOCK_ACCENT = 0xFF35CCB6;
    static final int STOCK_TEXT = 0xFFE2E8F0;
    static final int STOCK_SECONDARY = 0xFF64748B;

    /** Text drawn on top of an accent colour. */
    private static final int DARK_ON_ACCENT = 0xFF10131A;
    private static final int LIGHT_ON_ACCENT = 0xFFFFFFFF;

    private RunnaThemePalette() {
    }

    /**
     * Builds the settings palette from the chosen slots.
     *
     * @param chosen slot name to "#RRGGBB" value; slots that are absent or
     *               malformed keep Runna's own colour.
     */
    public static MorpheTheme morpheTheme(Map<String, String> chosen) {
        int background = colour(chosen, "bg", STOCK_BACKGROUND);
        int surface = colour(chosen, "card", STOCK_SURFACE);
        int accent = colour(chosen, "accent", STOCK_ACCENT);
        int text = colour(chosen, "text", STOCK_TEXT);
        int secondary = colour(chosen, "muted", STOCK_SECONDARY);
        // The stock accent keeps its stock pairing; a custom accent gets the
        // text colour with the better contrast on top of it.
        int onAccent = accent == STOCK_ACCENT ? background : onAccentFor(accent);
        return new MorpheTheme(background, surface, accent, onAccent, text, secondary);
    }

    /** Reads one slot, falling back to the stock colour. */
    static int colour(Map<String, String> chosen, String slot, int fallback) {
        if (chosen == null) return fallback;
        String hex = chosen.get(slot);
        if (hex == null) return fallback;
        String value = hex.trim();
        if (value.startsWith("#")) value = value.substring(1);
        if (value.length() != 6) return fallback;
        try {
            return 0xFF000000 | Integer.parseInt(value, 16);
        } catch (NumberFormatException failure) {
            return fallback;
        }
    }

    /** Picks the text colour with the better WCAG contrast on the accent. */
    static int onAccentFor(int accent) {
        double onLight = contrast(accent, LIGHT_ON_ACCENT);
        double onDark = contrast(accent, DARK_ON_ACCENT);
        return onDark >= onLight ? DARK_ON_ACCENT : LIGHT_ON_ACCENT;
    }

    private static double contrast(int a, int b) {
        double first = luminance(a);
        double second = luminance(b);
        double lighter = Math.max(first, second);
        double darker = Math.min(first, second);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double luminance(int colour) {
        double red = channel((colour >> 16) & 0xFF);
        double green = channel((colour >> 8) & 0xFF);
        double blue = channel(colour & 0xFF);
        return 0.2126 * red + 0.7152 * green + 0.0722 * blue;
    }

    private static double channel(int value) {
        double c = value / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }
}
