package dev.coloros17.gboard.extension.runtime;

import android.content.Context;
import android.widget.TextView;

import java.util.WeakHashMap;
import dev.coloros17.gboard.extension.theme.ColorOs17Prefs;

public final class AquaClipboardRuntime {
    private static volatile Context app;
    private static final WeakHashMap<TextView,Integer> originalLines = new WeakHashMap<>();

    private AquaClipboardRuntime() {}

    // Markers changed at patch time only after all required injection sites match.
    public static boolean isInstalled() { return false; }
    public static boolean hasLength() { return false; }
    public static boolean hasRetention() { return false; }
    public static boolean hasAutoBackup() { return false; }
    public static boolean hasHistory() { return false; }

    private static boolean expanded() {
        try {
            ColorOs17Prefs.Config c = settings();
            return c != null && c.clipboardEnhanceEnabled;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    // Stock uses 100 slots, starts pruning at 120 and trims to 100.
    // Move each operand by the same delta, including reverse subtractions.
    public static int expand(int value) { return expanded() ? value + 400 : value; }
    public static int shrink(int value) { return expanded() ? value - 400 : value; }
    public static int groups(int value) { return expanded() ? 500 : value; }

    // Only ignore the UI watermark. Math.max still enforces the selected expiry.
    public static long threshold(long value) { return expanded() ? 0L : value; }
    public static boolean hasPreview() { return false; }

    public static void setAppContext(Context context) {
        if (context != null && app == null) app = context.getApplicationContext();
    }

    private static ColorOs17Prefs.Config settings() {
        Context ctx = app;
        return ctx != null && ColorOs17Prefs.isUserUnlocked(ctx) ? ColorOs17Prefs.snapshot(ctx) : null;
    }

    public static int length(int stock) {
        try {
            ColorOs17Prefs.Config c = settings();
            if (c != null && c.clipboardLimitEnabled && c.clipboardCharLimit > 0) return c.clipboardCharLimit;
        } catch (RuntimeException ignored) {}
        return stock;
    }

    static long adjust(long stock, boolean enabled, int hours, long now) {
        if (!enabled || hours < 0 || hours > 8760 || (stock != 3600000L && stock != -3600000L)) return stock;
        // A zero cutoff includes every non-negative timestamp without overflowing subtraction.
        long millis = hours == 0 ? now : hours * 3600000L;
        return stock < 0 ? -millis : millis;
    }

    public static long expiry(Context context) {
        try {
            setAppContext(context);
            ColorOs17Prefs.Config c = settings();
            if (c != null && c.clipboardEnhanceEnabled) {
                return adjust(3600000L, true, c.clipboardRetentionHours, System.currentTimeMillis());
            }
        } catch (RuntimeException ignored) {}
        return 0L; // Use Gboard's original preference, which may differ from one hour.
    }

    public static void preview(TextView text) {
        if (text == null) return;
        try {
            setAppContext(text.getContext());
            ColorOs17Prefs.Config c = settings();
            if (c != null && c.clipboardEnhanceEnabled) {
                if (!originalLines.containsKey(text)) originalLines.put(text, text.getMaxLines());
                text.setMaxLines(c.clipboardPreviewLines);
            } else {
                Integer old = originalLines.remove(text);
                if (old != null) text.setMaxLines(old < 0 ? Integer.MAX_VALUE : old);
            }
        } catch (RuntimeException ignored) {}
    }
}
