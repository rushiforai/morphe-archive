package dev.jason.gboardpatches.extension.clipboard;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Pattern;

final class GboardClipboardCreationTimeFeature {
    private static final Pattern TOKEN_PATTERN =
            Pattern.compile("\\d{1,2}/\\d{1,2} \\d{2}:\\d{2}");
    private static final ThreadLocal<SimpleDateFormat> FORMATTER =
            new ThreadLocal<SimpleDateFormat>() {
                @Override
                protected SimpleDateFormat initialValue() {
                    return new SimpleDateFormat("M/d HH:mm", Locale.US);
                }
            };
    private final GboardClipboardRuntimeSupport support;

    GboardClipboardCreationTimeFeature(GboardClipboardRuntimeSupport support) {
        this.support = support;
    }

    String formatToken(long clipTimestamp) {
        return support.runSafely("format clipboard creation time token", () -> {
            SimpleDateFormat formatter = FORMATTER.get();
            formatter.setTimeZone(TimeZone.getDefault());
            return formatter.format(new Date(clipTimestamp));
        }, null);
    }

    boolean isToken(String token) {
        return token != null && TOKEN_PATTERN.matcher(token).matches();
    }
}
