package app.schweizerle.extension.beeper;

import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Default colors of message bubbles. With the glass material own bubbles become see-through with
 * light text; with the solid one they become a deep, opaque tone of the accent.
 */
@SuppressWarnings("unused")
public final class Bubbles {

    /** Below this opacity the dark default text of own bubbles is too hard to read. */
    private static final float LIGHT_TEXT_BELOW = 0.75f;
    private static final int LIGHT_TEXT = 0xFFF4EEF2;
    private static final int DARK_TEXT = 0xFF14212D;
    /** Light text on a tint reads better than its contrast ratio suggests. */
    private static final float LIGHT_TEXT_BONUS = 1.25f;
    /** A light tint needs more cover than a deep one to be as visible. */
    private static final float DAY_COVER = .22f;
    private static final int ARGB_SHIFT = 32;
    private static final long COLOR_SPACE_MASK = 0x3FL;
    private static final float UNSET = -1f;

    /** How far a solid own bubble moves from the accent toward the theme background. */
    public static final float SOLID_OWN_DEPTH = 0.7f;

    public static final String THEME = "theme";
    public static final String ICE = "ice";
    public static final String JADE = "jade";
    public static final String CLAY = "clay";
    private static String tint;
    private static int customText;
    private static float ownOpacity = UNSET;
    private static Field ownField;
    private static boolean lastWasOwn;
    private static int lastOwnColor;

    static void resetSettings() {
        tint = null;
        customText = 0;
        ownOpacity = UNSET;
        lastWasOwn = false;
    }

    private Bubbles() {
    }

    /** Called with the bubble variant and its default background. Returns the background to use. */
    public static long background(Object variant, long color) {
        try {
            customText = 0;
            lastWasOwn = isOwn(variant);
            if ((color & COLOR_SPACE_MASK) != 0) {
                return color;
            }
            int argb = (int) (color >>> ARGB_SHIFT);
            if (!lastWasOwn) {
                if (!Surfaces.isGlass() || !Optics.enabled() || (argb >>> 24) == 0) return color;
                // Theme surface roles have already received their opacity in SchemeColors.
                if ((argb >>> 24) == 255) argb = RowGlass.alpha(argb, SchemeColors.surfaceOpacity());
                return SchemeColors.fromArgb(Optics.register(argb, false));
            }
            if (tint == null) {
                SharedPreferences prefs = PatchSettings.preferences();
                tint = prefs == null ? THEME : prefs.getString(PatchSettings.KEY_BUBBLE_TINT, THEME);
            }
            if (!THEME.equals(tint)) {
                boolean dark = isDark(SchemeColors.baseColor());
                customText = dark ? LIGHT_TEXT : DARK_TEXT;
                int bubble = tinted(tint, dark, Surfaces.isGlass() ? ownOpacity() : 1f);
                if (Surfaces.isGlass()) bubble = Optics.register(bubble, true);
                return SchemeColors.fromArgb(bubble);
            }
            if (!Surfaces.isGlass()) {
                lastOwnColor = RowGlass.blend(argb | 0xFF000000, SchemeColors.baseColor(), SOLID_OWN_DEPTH) | 0xFF000000;
                return SchemeColors.fromArgb(lastOwnColor);
            }
            float opacity = ownOpacity();
            if (opacity >= 1f && !Optics.enabled()) {
                return color;
            }
            int glass = own(argb, SchemeColors.baseColor(), opacity);
            lastOwnColor = glass;
            return SchemeColors.fromArgb(Optics.register(glass, true));
        } catch (ReflectiveOperationException | RuntimeException e) {
            lastWasOwn = false;
            return color;
        }
    }

    /** Called right after {@link #background} with the default text color of the same bubble. */
    public static long text(long color) {
        if (lastWasOwn && customText != 0) return SchemeColors.fromArgb(customText);
        boolean deep = !Surfaces.isGlass() || (ownOpacity < LIGHT_TEXT_BELOW && ownOpacity != UNSET);
        if (lastWasOwn && deep) {
            return SchemeColors.fromArgb(takesLightText(lastOwnColor) ? LIGHT_TEXT : DARK_TEXT);
        }
        return color;
    }

    /** Picks the ink with the better contrast on this colour as it looks over the app's background. */
    static boolean takesLightText(int argb) {
        return takesLightText(argb, SchemeColors.baseColor());
    }

    public static boolean takesLightText(int argb, int base) {
        float luminance = android.graphics.Color.luminance(
                RowGlass.blend(base, argb, (argb >>> 24) / 255f)) + .05f;
        float light = (android.graphics.Color.luminance(LIGHT_TEXT) + .05f) / luminance;
        float dark = luminance / (android.graphics.Color.luminance(DARK_TEXT) + .05f);
        return light * LIGHT_TEXT_BONUS >= dark;
    }

    /** Beeper's bubble colour as glass. A deep accent turns grey over a light wallpaper, so it is lifted there. */
    public static int own(int argb, int base, float opacity) {
        int alpha = Math.round((argb >>> 24) * opacity);
        if (SchemeColors.isDark(base) || opacity >= LIGHT_TEXT_BELOW) return (alpha << 24) | (argb & 0x00FFFFFF);
        float[] hsv = new float[3];
        android.graphics.Color.colorToHSV(argb, hsv);
        hsv[1] *= .86f;
        hsv[2] += (1f - hsv[2]) * .72f;
        return RowGlass.alpha(android.graphics.Color.HSVToColor(hsv), Math.min(1f, alpha / 255f + DAY_COVER));
    }

    /** Dark tints carry light text. Pastel variants keep dark text in Beeper's light theme. */
    public static int tinted(String tint, boolean dark, float opacity) {
        int color;
        if (JADE.equals(tint)) color = dark ? 0xff13534c : 0xffa3e6cf;
        else if (CLAY.equals(tint)) color = dark ? 0xff783b38 : 0xffffc5ae;
        else color = dark ? 0xff214e79 : 0xffb5dfff;
        return RowGlass.alpha(color, opacity);
    }

    private static boolean isDark(int color) {
        return SchemeColors.isDark(color);
    }

    /** The variant's first boolean field tells whether the message is one's own. */
    private static boolean isOwn(Object variant) throws ReflectiveOperationException {
        if (ownField == null || ownField.getDeclaringClass() != variant.getClass()) {
            for (Field field : variant.getClass().getDeclaredFields()) {
                if (field.getType() == boolean.class && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    ownField = field;
                    break;
                }
            }
        }
        return ownField != null && ownField.getBoolean(variant);
    }

    /** Whether the text on an own bubble of this colour is light. The lens darkens its centre for it. */
    static boolean usesLightInk(int argb) {
        boolean dark = SchemeColors.isDark();
        if (tint != null && !THEME.equals(tint)) return dark;
        // At high opacity Beeper's own text colour stays: dark on the pastel accent of dark mode.
        return ownOpacity() < LIGHT_TEXT_BELOW ? takesLightText(argb) : !dark;
    }

    private static float ownOpacity() {
        if (ownOpacity == UNSET) {
            SharedPreferences preferences = PatchSettings.preferences();
            if (preferences == null) {
                return 1f;
            }
            ownOpacity = preferences.getFloat(PatchSettings.KEY_OWN_BUBBLE_OPACITY, PatchSettings.DEFAULT_OWN_BUBBLE_OPACITY);
        }
        return ownOpacity;
    }
}
