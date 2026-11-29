package io.github.sabopura.violatv.layout;

import java.text.NumberFormat;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G10. Twitch's Android screens shorten every count in one place (NumberFormatUtil): "12.8K",
 * "1.28万", or in German "12,8 Tsd.". While the switch is on, those counts come out in full, grouped the
 * way the phone's language groups digits.
 */
public final class ExactCounts {
    private static final int FEATURE = Features.INTERFACE_EXACT_COUNTS;

    private ExactCounts() {
    }

    /** Hook (ReplaceCalls of the short format of a count): the count in full. */
    public static String compact(android.icu.text.NumberFormat format, long count) {
        try {
            if (on()) return exact(count);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return format.format(count);
    }

    /** Hook (ReplaceCalls of the German "%.1f Tsd." format, whose one argument is the count in thousands): the count in full. */
    public static String german(String pattern, Object[] arguments) {
        try {
            if (on() && arguments.length == 1 && arguments[0] instanceof Double) return exact(Math.round((Double) arguments[0] * 1000));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return String.format(pattern, arguments);
    }

    static String exact(long count) {
        return NumberFormat.getIntegerInstance().format(count);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
