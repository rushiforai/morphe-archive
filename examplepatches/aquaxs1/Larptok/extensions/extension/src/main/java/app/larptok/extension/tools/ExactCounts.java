package app.larptok.extension.tools;

import java.text.NumberFormat;

import app.larptok.extension.LarptokSettings;

/** Full numbers instead of 1.2M: TikTok's count formatters ask here first. */
public final class ExactCounts {
    public static final String KEY = "exact_counts";

    private ExactCounts() {
    }

    public static boolean enabled() {
        return LarptokSettings.get(KEY, false);
    }

    /** Null leaves the count to TikTok. A new NumberFormat per call: TikTok formats off the main thread. */
    public static String format(long count) {
        if (count < 0 || !enabled()) return null;
        return NumberFormat.getIntegerInstance().format(count);
    }
}
