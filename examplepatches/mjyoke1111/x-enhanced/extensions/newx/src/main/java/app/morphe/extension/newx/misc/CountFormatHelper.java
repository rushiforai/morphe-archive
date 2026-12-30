package app.morphe.extension.newx.misc;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.NumberFormat;
import java.util.Locale;

import app.morphe.extension.crimera.settings.SettingsRegistry;

/**
 * Formats engagement and profile counts as exact locale-grouped integers when the user disables
 * abbreviated count formatting (e.g. {@code 1,234} instead of {@code 1.2K}).
 */
@SuppressWarnings("unused")
public final class CountFormatHelper {
    private static final ThreadLocal<CachedFormatter> FORMATTER = new ThreadLocal<>();

    private static final class CachedFormatter {
        final Locale locale;
        final NumberFormat format;

        CachedFormatter(Locale locale, NumberFormat format) {
            this.locale = locale;
            this.format = format;
        }
    }

    private CountFormatHelper() {}

    /**
     * Called from the patched NewX abbreviated number formatter. Returns {@code null} when the
     * toggle is off so the stock abbreviated formatter runs unchanged.
     */
    @Nullable
    public static String formatIfEnabled(long count) {
        if (!SettingsRegistry.getBooleanOrDefault("newx.appearance.disable_count_abbreviations", false)) {
            return null;
        }
        return formatExact(count);
    }

    /** Formats {@code count} as an exact grouped integer for the current default locale. */
    @NonNull
    public static String formatExact(long count) {
        Locale locale = Locale.getDefault();
        CachedFormatter cached = FORMATTER.get();
        if (cached == null || !locale.equals(cached.locale)) {
            NumberFormat nf = NumberFormat.getIntegerInstance(locale);
            nf.setGroupingUsed(true);
            cached = new CachedFormatter(locale, nf);
            FORMATTER.set(cached);
        }
        return cached.format.format(count);
    }

    /** Formats {@code count} as an exact grouped integer for the supplied locale. */
    @NonNull
    public static String formatExact(long count, @Nullable Locale locale) {
        Locale effectiveLocale = locale != null ? locale : Locale.getDefault();
        NumberFormat nf = NumberFormat.getIntegerInstance(effectiveLocale);
        nf.setGroupingUsed(true);
        return nf.format(count);
    }
}
