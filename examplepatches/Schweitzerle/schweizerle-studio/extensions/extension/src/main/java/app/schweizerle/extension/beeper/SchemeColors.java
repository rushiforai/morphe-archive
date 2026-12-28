package app.schweizerle.extension.beeper;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Field;

/**
 * Rewrites the colors of Material 3's ColorScheme while it is constructed. The patch calls one
 * roleN method per constructor parameter, in the order ColorScheme declares its colors.
 *
 * Beeper builds several schemes: a light and a dark default, dynamic ones, and forced dark ones
 * for the photo viewer or previews. {@link #root} and {@link #provide} tell which of them is on
 * screen, so everything the patches draw follows light and dark mode.
 */
@SuppressWarnings("unused")
public final class SchemeColors {

    private static final int ROLE_PRIMARY = 0;
    private static final int ROLE_BACKGROUND = 13;
    private static final int ROLE_SURFACE = 15;
    private static final int ROLE_SURFACE_VARIANT = 17;
    /** surfaceBright: Beeper's settings rows use it. */
    private static final int ROLE_SURFACE_BRIGHT = 29;
    private static final int ROLE_SURFACE_CONTAINER_FIRST = 31;
    private static final int ROLE_SURFACE_CONTAINER_LAST = 35;

    /** Compose packs sRGB colors as ARGB in the upper 32 bits; the lowest 6 bits are the color space. */
    private static final int ARGB_SHIFT = 32;
    private static final long COLOR_SPACE_MASK = 0x3FL;
    private static final int ALPHA_SHIFT = 24;
    private static final int RGB_MASK = 0x00FFFFFF;
    private static final int CHANNEL_MAX = 255;
    private static final int OPAQUE = 0xFF000000;
    private static final int DEFAULT_BASE_COLOR = 0xFF1B1118;

    private static final float UNSET = -1f;
    /** Below this luminance a background counts as dark. */
    private static final float DARK_BELOW = .42f;
    /** Marker colours carry the generation in four bits, so a new theme repaints cached rows. */
    private static final int GENERATIONS = 16;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Object rootTheme;
    private static Field primaryField, backgroundField;
    private static boolean provided;
    private static volatile int generation;
    /** Set while the studio draws a sample, which may show the theme that is not active. */
    private static int sampleBase;

    private static volatile float surfaceOpacity = UNSET;
    private static volatile int baseColor = DEFAULT_BASE_COLOR;
    private static volatile int primaryColor;
    private static Boolean glassBars;

    static void resetSettings() {
        glassBars = null;
        surfaceOpacity = UNSET;
    }

    private SchemeColors() {
    }

    private static long apply(int role, long color) {
        if (!provided && role == ROLE_PRIMARY && (color & COLOR_SPACE_MASK) == 0) {
            primaryColor = (int) (color >>> ARGB_SHIFT);
        }
        if ((role == ROLE_BACKGROUND || role == ROLE_SURFACE) && (color & COLOR_SPACE_MASK) == 0) {
            if (!provided && role == ROLE_BACKGROUND) {
                baseColor = (int) (color >>> ARGB_SHIFT) | OPAQUE;
            }
            // Transparent bars and screens let the window background, the backdrop, show through.
            if (!glassBars()) {
                return color;
            }
            int rgb = (int) (color >>> ARGB_SHIFT) & RGB_MASK;
            return fromArgb(role == ROLE_SURFACE ? Surfaces.BAR_ALPHA | rgb : rgb);
        }
        if (!isGlassRole(role) || (color & COLOR_SPACE_MASK) != 0 || !Surfaces.isGlass()) {
            return color;
        }
        float opacity = surfaceOpacity();
        if (opacity >= 1f) {
            return color;
        }
        int argb = (int) (color >>> ARGB_SHIFT);
        // A scheme copied from another one passes here again and must not get thinner.
        if (Surfaces.isGlassColor(argb)) return color;
        int alpha = Math.round(((argb >>> ALPHA_SHIFT) & CHANNEL_MAX) * opacity);
        int glass = (alpha << ALPHA_SHIFT) | (argb & RGB_MASK);
        Surfaces.rememberGlassColor(glass);
        return fromArgb(glass);
    }

    /** The theme settings the app's own window is composed with, seen before {@link #provide}. */
    public static void root(Object theme) {
        rootTheme = theme;
    }

    /** Called with every scheme that is about to be shown. Nested themes, such as the photo viewer, are ignored. */
    public static void provide(Object theme, Object scheme) {
        if (scheme == null || (rootTheme != null && !rootTheme.equals(theme))) return;
        try {
            if (primaryField == null) {
                // 4.64.0: the constructor stores its colours in the fields a, b, c, ...
                Field background = scheme.getClass().getDeclaredField("n");
                Field primary = scheme.getClass().getDeclaredField("a");
                background.setAccessible(true);
                primary.setAccessible(true);
                backgroundField = background;
                primaryField = primary;
            }
            long background = backgroundField.getLong(scheme), primary = primaryField.getLong(scheme);
            if (((background | primary) & COLOR_SPACE_MASK) != 0) return;
            activate((int) (background >>> ARGB_SHIFT) | OPAQUE, (int) (primary >>> ARGB_SHIFT));
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w("SchweizerlePatches", "Active color scheme unavailable");
        }
    }

    private static void activate(int base, int primary) {
        boolean first = !provided;
        provided = true;
        if (base == baseColor && primary == primaryColor && !first) return;
        baseColor = base;
        primaryColor = primary;
        generation = (generation + 1) % GENERATIONS;
        Log.i("SchweizerlePatches", "Glass pass theme " + (isDark() ? "dark" : "light"));
        Optics.themeChanged();
        // Composition is running. The window behind it follows right after.
        MAIN.post(() -> {
            InboxFlow.themeChanged();
            ChatMoments.refresh();
            AvatarBackdrop.redrawBackground();
        });
    }

    /** Changes with every theme switch. Part of each marker colour. */
    static int generation() {
        return generation;
    }

    /** Whether the app currently shows its dark theme. */
    public static boolean isDark() {
        return isDark(sampleBase != 0 ? sampleBase : baseColor);
    }

    /** Drawing between sample(base) and sample(0) treats this colour as the app's background. */
    public static void sample(int base) {
        sampleBase = base;
    }

    public static boolean isDark(int base) {
        return Color.luminance(base) < DARK_BELOW;
    }

    /** Whether the app told which scheme is on screen. Without it, the base color is only a guess. */
    public static boolean isKnown() {
        return provided;
    }

    /** The opaque background color of the app theme, before it was made transparent. */
    public static int baseColor() {
        return baseColor;
    }

    /** The primary color of the app theme, used for badges and accents. */
    public static int primaryColor() {
        return primaryColor;
    }

    private static boolean glassBars() {
        if (glassBars == null) {
            SharedPreferences preferences = PatchSettings.preferences();
            if (preferences == null) {
                return false;
            }
            glassBars = PatchSettings.glassBars(preferences);
            if (glassBars) Host.ensureTracking();
        }
        return glassBars;
    }

    static long fromArgb(int argb) {
        return (argb & 0xFFFFFFFFL) << ARGB_SHIFT;
    }

    private static boolean isGlassRole(int role) {
        return role == ROLE_SURFACE_VARIANT || role == ROLE_SURFACE_BRIGHT
                || (role >= ROLE_SURFACE_CONTAINER_FIRST && role <= ROLE_SURFACE_CONTAINER_LAST);
    }

    static float surfaceOpacity() {
        float current = surfaceOpacity;
        if (current != UNSET) {
            return current;
        }
        SharedPreferences preferences = PatchSettings.preferences();
        if (preferences == null) {
            return PatchSettings.DEFAULT_SURFACE_OPACITY;
        }
        current = preferences.getFloat(PatchSettings.KEY_SURFACE_OPACITY, PatchSettings.DEFAULT_SURFACE_OPACITY);
        surfaceOpacity = current;
        return current;
    }

    public static long role0(long color) {
        return apply(0, color);
    }

    public static long role1(long color) {
        return apply(1, color);
    }

    public static long role2(long color) {
        return apply(2, color);
    }

    public static long role3(long color) {
        return apply(3, color);
    }

    public static long role4(long color) {
        return apply(4, color);
    }

    public static long role5(long color) {
        return apply(5, color);
    }

    public static long role6(long color) {
        return apply(6, color);
    }

    public static long role7(long color) {
        return apply(7, color);
    }

    public static long role8(long color) {
        return apply(8, color);
    }

    public static long role9(long color) {
        return apply(9, color);
    }

    public static long role10(long color) {
        return apply(10, color);
    }

    public static long role11(long color) {
        return apply(11, color);
    }

    public static long role12(long color) {
        return apply(12, color);
    }

    public static long role13(long color) {
        return apply(13, color);
    }

    public static long role14(long color) {
        return apply(14, color);
    }

    public static long role15(long color) {
        return apply(15, color);
    }

    public static long role16(long color) {
        return apply(16, color);
    }

    public static long role17(long color) {
        return apply(17, color);
    }

    public static long role18(long color) {
        return apply(18, color);
    }

    public static long role19(long color) {
        return apply(19, color);
    }

    public static long role20(long color) {
        return apply(20, color);
    }

    public static long role21(long color) {
        return apply(21, color);
    }

    public static long role22(long color) {
        return apply(22, color);
    }

    public static long role23(long color) {
        return apply(23, color);
    }

    public static long role24(long color) {
        return apply(24, color);
    }

    public static long role25(long color) {
        return apply(25, color);
    }

    public static long role26(long color) {
        return apply(26, color);
    }

    public static long role27(long color) {
        return apply(27, color);
    }

    public static long role28(long color) {
        return apply(28, color);
    }

    public static long role29(long color) {
        return apply(29, color);
    }

    public static long role30(long color) {
        return apply(30, color);
    }

    public static long role31(long color) {
        return apply(31, color);
    }

    public static long role32(long color) {
        return apply(32, color);
    }

    public static long role33(long color) {
        return apply(33, color);
    }

    public static long role34(long color) {
        return apply(34, color);
    }

    public static long role35(long color) {
        return apply(35, color);
    }

    public static long role36(long color) {
        return apply(36, color);
    }

    public static long role37(long color) {
        return apply(37, color);
    }

    public static long role38(long color) {
        return apply(38, color);
    }

    public static long role39(long color) {
        return apply(39, color);
    }

    public static long role40(long color) {
        return apply(40, color);
    }

    public static long role41(long color) {
        return apply(41, color);
    }

    public static long role42(long color) {
        return apply(42, color);
    }

    public static long role43(long color) {
        return apply(43, color);
    }

    public static long role44(long color) {
        return apply(44, color);
    }

    public static long role45(long color) {
        return apply(45, color);
    }

    public static long role46(long color) {
        return apply(46, color);
    }

    public static long role47(long color) {
        return apply(47, color);
    }
}
