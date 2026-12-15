package app.pcx.ext;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;

/**
 * Helpers called from the patched PC Express dark mode. Compose packed Color values are sRGB argb shifted left by 32.
 * Everything is a no-op unless the app is in night mode (phone setting or the in-app theme toggle).
 */
public final class PcxDark {
    private PcxDark() {}

    /** True when the app's effective night mode is dark: the in-app theme choice (Auto / Light / Dark), else the phone's setting. */
    public static boolean night() {
        return PcxDarkTheme.night();
    }

    private static int lum(int r, int g, int b) {
        return (2126 * r + 7152 * g + 722 * b) / 10000;
    }

    /**
     * The night surface ladder. Page (the darkest, behind everything), card (cards, tiles, sheets, list rows, bars: one step lighter, like light mode's
     * white card on grey) and raised (anything above a card). No surface may be darker than the one it sits on; line is for hairlines and borders.
     */
    public static final int PAGE = 0xFF121212, CARD = 0xFF1C1C1C, RAISED = 0xFF242424, LINE = 0xFF2E2E2E;

    /** The ladder colour of a level (0 page, 1 card, 2 and up raised). */
    public static int surface(int level) {
        return level <= 0 ? PAGE : level == 1 ? CARD : RAISED;
    }

    /** True for an opaque-enough, light, colourless fill: white, the greys of cards, bands, chips and hairlines. */
    public static boolean lightNeutral(int argb) {
        int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        return (argb >>> 24) >= 0xF0 && Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) < 0x10 && lum(r, g, b) >= 0xA0;
    }

    public static int lumOf(int argb) {
        return lum((argb >> 16) & 255, (argb >> 8) & 255, argb & 255);
    }

    /**
     * Modifier.background(color, shape): the app's Compose screens paint pages, cards and bands with hard-coded light fills. By lightness and shape:
     * a rectangle in white (a page or a section) or the night "black" (#e6e6e6) is #121212, in a light grey (a band) #1C1C1C, a rounded one in white or light grey (a card, often on a
     * grey band) #242424, darker greys (hairlines, borders) #2E2E2E; a light tint of a colour becomes the same hue at 12% brightness.
     */
    public static long bg(long c, Object shape) {
        if ((c & 0x3FL) != 0 || !night()) return c;
        int a = (int) (c >>> 56) & 255, r = (int) (c >>> 48) & 255, g = (int) (c >>> 40) & 255, b = (int) (c >>> 32) & 255;
        int y = lum(r, g, b);
        if (a < 0x40 || y < 0xA0) return c;   // translucent light fills (banners) are darkened too
        if (Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) < 0x10 && a >= 0xF0) {
            int v;
            if (r == 0xE6 && g == 0xE6 && b == 0xE6) v = 0x12;   // @color/black at night (#e6e6e6): a black bar or strip
            else if (y < 0xEB) v = 0x2E;
            else if (shape != null && String.valueOf(shape).startsWith("RoundedCornerShape")) v = 0x24;
            else v = y >= 0xF8 ? 0x12 : 0x1C;
            return ((long) a << 56) | ((long) v << 48) | ((long) v << 40) | ((long) v << 32);
        }
        return ((long) a << 56) | ((long) (r * 30 / 255) << 48) | ((long) (g * 30 / 255) << 40) | ((long) (b * 30 / 255) << 32);
    }

    /** The search results bar's field (a Surface around the query): at night the first argument, else the second. */
    public static Object nightOr(Object nightValue, Object dayValue) {
        return night() ? nightValue : dayValue;
    }

    /** Fill of that field: #242424 at night (a Compose colour long), else the app's own colour. */
    public static long fieldFill(long c) {
        return night() ? 0xFF24242400000000L : c;
    }

    /** Border colour of that field (used at night only): #3A3A3A. */
    public static long fieldBorder() {
        return 0xFF3A3A3A00000000L;
    }

    /** Surface default mask: at night the shape (2), colour (4) and border (64) are given, not defaulted. */
    public static int fieldMask(int mask) {
        return night() ? mask & ~(2 | 4 | 64) : mask;
    }

    /** A light fill of unknown shape (the view pass passes plain colours). */
    public static long bg(long c) {
        return bg(c, null);
    }

    /** Night tones of the brand hues, the light tones Material dark themes use for text and icons: coral (red), mint (green), teal. */
    public static final int CORAL = 0xFFFF7A6E, MINT = 0xFF6FCF97, TEAL = 0xFF5CC6C0;

    /** The night tone for a saturated brand red, green or teal colour (not for greys, ambers, blues, or colours already very light), else 0. */
    public static int tone(int r, int g, int b) {
        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min;
        if (max == 0 || d * 100 < max * 30 || lum(r, g, b) >= 0xC8) return 0;
        int hue = max == r ? 60 * (g - b) / d : max == g ? 120 + 60 * (b - r) / d : 240 + 60 * (r - g) / d;
        if (hue < 0) hue += 360;
        if (hue >= 345 || hue <= 18) return CORAL;
        if (hue >= 75 && hue < 165) return MINT;
        if (hue >= 165 && hue < 205) return TEAL;
        return 0;
    }

    /** Text paint colour: brand red / green / teal become their light night tone, dark neutral text is inverted, other dark coloured text is lightened. */
    public static long fg(long c) {
        if ((c & 0x3FL) != 0 || !night()) return c;
        int a = (int) (c >>> 56) & 255, r = (int) (c >>> 48) & 255, g = (int) (c >>> 40) & 255, b = (int) (c >>> 32) & 255;
        int t = tone(r, g, b);
        if (t != 0) return ((long) a << 56) | ((long) (t & 0xFFFFFF) << 32);
        int y = lum(r, g, b);
        if (y >= 0x85) return c;
        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        if (max - min < 0x28) {
            // neutral text: invert, but never dimmer than #B8B8B8 (greys) nor brighter than #E6E6E6 (primary text)
            int v = Math.max(0xB8, Math.min(0xE6, 255 - (r + g + b) / 3));
            r = v; g = v; b = v;
        } else if (y < 0x50) {
            r += (255 - r) * 6 / 10; g += (255 - g) * 6 / 10; b += (255 - b) * 6 / 10;
        } else if (y < 0x70) {
            r += (255 - r) * 35 / 100; g += (255 - g) * 35 / 100; b += (255 - b) * 35 / 100;
        } else {
            return c;
        }
        return ((long) a << 56) | ((long) r << 48) | ((long) g << 40) | ((long) b << 32);
    }

    /** Hard-coded grey placeholder colour in a view layout: at night a neutral grey below #B8B8B8 becomes #C4C4C4. */
    public static int grey(int color) {
        if (!night()) return color;
        int r = (color >> 16) & 255, g = (color >> 8) & 255, b = color & 255;
        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        return max - min < 0x18 && lum(r, g, b) < 0xB8 && lum(r, g, b) > 0x30 ? (color & 0xFF000000) | 0xC4C4C4 : color;
    }

    /** Status bar colour: fragments ask for @color/black (light grey in night mode) or a light colour; keep the bar black. */
    public static int bar(int color) {
        if (!night()) return color;
        int r = (color >> 16) & 255, g = (color >> 8) & 255, b = color & 255;
        return (color >>> 24) == 255 && lum(r, g, b) >= 0xA0 ? 0xFF000000 : color;
    }

    /** One PcxColorV2 instance: its colour fields with the original and the dark value of each, so the theme toggle can switch it live. */
    private static final class Palette {
        final WeakReference<Object> target;
        final Field[] fields;
        final long[] light, dark;
        Palette(Object target, Field[] fields, long[] light, long[] dark) {
            this.target = new WeakReference<>(target);
            this.fields = fields;
            this.light = light;
            this.dark = dark;
        }
    }

    private static final ArrayList<Palette> PALETTES = new ArrayList<>();

    /** PcxColorV2 constructor tail: spec is "field=0xAARRGGBB,..." (already-packed ARGB ints); sets the dark colours when in night mode. */
    public static void apply(Object target, String spec) {
        try {
            Class<?> cls = target.getClass();
            String[] pairs = spec.split(",");
            Field[] fields = new Field[pairs.length];
            long[] light = new long[pairs.length], dark = new long[pairs.length];
            for (int i = 0; i < pairs.length; i++) {
                int eq = pairs[i].indexOf('=');
                fields[i] = cls.getDeclaredField(pairs[i].substring(0, eq));
                fields[i].setAccessible(true);
                light[i] = fields[i].getLong(target);
                dark[i] = Long.parseLong(pairs[i].substring(eq + 1), 16) << 32;
            }
            Palette p = new Palette(target, fields, light, dark);
            synchronized (PALETTES) {
                PALETTES.add(p);
            }
            set(p, night());
        } catch (Throwable ignored) {
        }
    }

    private static void set(Palette p, boolean night) {
        Object target = p.target.get();
        if (target == null) return;
        try {
            for (int i = 0; i < p.fields.length; i++) p.fields[i].setLong(target, night ? p.dark[i] : p.light[i]);
        } catch (Throwable ignored) {
        }
    }

    /** The theme toggle changed the night mode: switch every live PcxColorV2 between its light and dark colours. */
    public static void refresh() {
        boolean night = night();
        synchronized (PALETTES) {
            for (int i = PALETTES.size() - 1; i >= 0; i--) {
                Palette p = PALETTES.get(i);
                if (p.target.get() == null) PALETTES.remove(i);
                else set(p, night);
            }
        }
    }
}
