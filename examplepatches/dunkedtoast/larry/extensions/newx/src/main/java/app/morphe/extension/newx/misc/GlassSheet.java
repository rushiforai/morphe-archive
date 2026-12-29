package app.morphe.extension.newx.misc;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

import java.util.Collections;
import java.util.List;

import kotlin.jvm.functions.Function1;

/** Gives bottom sheets the glass of X's bottom bar, with a live blur of the screen behind them. */
public final class GlassSheet {
    private static final String SETTING = "newx.appearance.glass_sheets";

    private static final Function1<Object, Object> SHEET_SHOWN = scope -> {
        onSheets(1);
        return new GlassSheetGone();
    };
    private static final float SHEET_TINT = 0.66f;
    /** White at 7%, in Compose's packing of sRGB colors. */
    private static final long FROST = 0x12FFFFFFL << 32;

    private static int sheets;
    /** True while a sheet asks for its glass, all on the main thread. */
    private static boolean painting;
    /** Whether the sheet that was painted last has content to blur. */
    private static boolean blurs;
    private static Object openState;
    private static Object blurSource;
    private static Boolean enabled;
    private static Object corners;

    private GlassSheet() {
    }

    /** Read once, because Compose needs the same calls every time it composes a sheet. */
    private static boolean isEnabled() {
        if (enabled == null) {
            try {
                enabled = SettingsRegistry.getBooleanOrDefault(SETTING, true);
            } catch (RuntimeException exception) {
                NewXLogger.printException(() -> "Failed to read the glass sheet setting", exception);
                enabled = false;
            }
        }
        return enabled;
    }

    /** Injection point: runs while a sheet is composed. */
    public static void followSheet(Object composer) {
        if (isEnabled()) GlassNavigationBar.runEffect(SHEET_SHOWN, SHEET_SHOWN, composer);
    }

    static void onSheets(int change) {
        sheets = Math.max(0, sheets + change);
        if (openState != null) GlassNavigationBar.writeState(openState, sheets > 0);
    }

    /** Injection point: content that X blurs elsewhere is also blurred behind an open sheet. */
    public static Object addSource(Object modifier, Object source, float zIndex) {
        if (source == blurSource || !isEnabled()) return modifier;
        if (openState == null) openState = GlassNavigationBar.newState(sheets > 0);
        // Read inside the composition, so that Compose adds and removes the source with the sheet.
        boolean open = Boolean.TRUE.equals(GlassNavigationBar.readState(openState));
        return open ? markSource(modifier, blurSource(), zIndex) : modifier;
    }

    private static Object blurSource() {
        if (blurSource == null) blurSource = newSource();
        return blurSource;
    }

    /** Injection point: the sheet's shape, already clipped. */
    public static Object paint(Object modifier, Object shape, Object composer, long color) {
        if (!isGlass(shape, color)) return modifier;
        Object source = blurSource();
        Object painted;
        painting = true;
        try {
            // Asked for even when it is not used, because Compose needs the same calls every time.
            painted = glass(modifier, source, shape, composer);
        } finally {
            painting = false;
        }
        // Read inside the composition, so that the sheet follows when content to blur comes or goes.
        blurs = !content(source).isEmpty();
        return blurs ? painted : modifier;
    }

    /** Injection point: the corner sizes that a sheet which opens to full screen is about to use. */
    public static void keepCorners(Object pair) {
        corners = pair;
    }

    /** Injection point: such a sheet clips itself while drawing, so its shape at rest is built here. */
    public static Object restingShape() {
        return corners == null ? null : trayShape(corners);
    }

    /** Injection point: how much the glass is tinted. A sheet is larger than the bar and can take less. */
    public static float tint(float stock) {
        return painting ? SHEET_TINT : stock;
    }

    /**
     * Injection point, right after the sheet is painted: a faint frost on the glass replaces the sheet's solid color.
     * Without anything to blur the text behind would show through, so the solid color stays.
     */
    public static long color(Object shape, long stock) {
        return isGlass(shape, stock) && blurs ? FROST : stock;
    }

    private static boolean isGlass(Object shape, long color) {
        return isEnabled() && isPlain(color) && isRounded(shape);
    }

    /** Black, white and grays turn into glass. A real color stays, and a clear surface has nothing to replace. */
    static boolean isPlain(long color) {
        // The low bits hold the color space, 0 for sRGB, which is packed as ARGB in the high half.
        if ((color & 0x3F) != 0) return false;
        int argb = (int) (color >>> 32);
        if (argb >>> 24 == 0) return false;
        int red = argb >> 16 & 0xFF, green = argb >> 8 & 0xFF, blue = argb & 0xFF;
        return Math.max(red, Math.max(green, blue)) - Math.min(red, Math.min(green, blue)) <= 24;
    }

    /** Replaced by the patch. */
    public static Object newSource() {
        return null;
    }

    /** Replaced by the patch: X's glass only draws this kind of shape. */
    public static boolean isRounded(Object shape) {
        return false;
    }

    /** Replaced by the patch. */
    public static Object trayShape(Object corners) {
        return null;
    }

    /** Replaced by the patch: everything on screen that this source can blur. */
    public static List<?> content(Object source) {
        return Collections.emptyList();
    }

    /** Replaced by the patch. */
    public static Object markSource(Object modifier, Object source, float zIndex) {
        return modifier;
    }

    /** Replaced by the patch. */
    public static Object glass(Object modifier, Object source, Object shape, Object composer) {
        return modifier;
    }
}
