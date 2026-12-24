package app.markerwidth.extension;
import android.content.Context;
import android.content.SharedPreferences;
import java.lang.reflect.Field;

/**
 * Scales the marker width and shifts row content right by the added width,
 * so the thicker band never covers the response text. Factors are in tenths
 * (15 = 1.5x); the app setting accepts any tenth from 1.0x to 4.0x.
 */
public final class Width {
    private Width() {}
    private static final String FILE = "markerwidth.marker-width", KEY = "factorTenths";
    private static volatile int appFactor;
    private static volatile int buildFactor = 15;
    private static volatile int extraPx;
    private static String indentField() { return "unbound"; } // Resolved at patch time from the row View shape.
    public static void theme(Context c) {
        try { appFactor = get(c).getInt(KEY, 0); }
        catch (RuntimeException malformedOrUnavailable) { appFactor = 0; }
    }
    private static SharedPreferences get(Context c) { return c.getSharedPreferences(FILE, Context.MODE_PRIVATE); }
    static void save(Context c, int n) { if (n == 0) get(c).edit().remove(KEY).apply(); else if (valid(n)) get(c).edit().putInt(KEY, n).apply(); }
    static int selected(Context c) { try { int n = get(c).getInt(KEY, 0); return valid(n) ? n : 0; } catch (RuntimeException e) { return 0; } }
    static int buildFactor() { return buildFactor; }
    static String label(int tenths) { return tenths % 10 == 0 ? (tenths / 10) + "倍" : (tenths / 10) + "." + (tenths % 10) + "倍"; }
    private static boolean valid(int n) { return n >= 10 && n <= 40; }
    static int calculate(int original, int selected, int fallback) {
        int n = valid(selected) ? selected : valid(fallback) ? fallback : 15;
        if (original <= 0 || original > Integer.MAX_VALUE / n) return original;
        return Math.round(original * n / 10f);
    }
    private static int scale(int px, int n) {
        buildFactor = n;
        int scaled = calculate(px, appFactor, n);
        extraPx = Math.max(0, scaled - px);
        return scaled;
    }
    public static int scale15(int px) { return scale(px, 15); }
    public static int scale20(int px) { return scale(px, 20); }
    public static int scale30(int px) { return scale(px, 30); }
    public static int scale40(int px) { return scale(px, 40); }
    /** Band left edge: keep it at the original indent while content shifts right. */
    public static int unshift(int indentPx) { return indentPx - extraPx; }
    /** Called at the end of the row View's onMeasure, after it recomputes its indent. */
    public static void shiftIndent(Object row) {
        int extra = extraPx;
        if (extra == 0 || row == null) return;
        try {
            Field f = row.getClass().getDeclaredField(indentField());
            f.setAccessible(true);
            f.setInt(row, f.getInt(row) + extra);
        } catch (ReflectiveOperationException | RuntimeException ignored) {}
    }
}
