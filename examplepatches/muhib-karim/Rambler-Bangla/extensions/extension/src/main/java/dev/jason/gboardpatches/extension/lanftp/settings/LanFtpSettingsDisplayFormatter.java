package dev.jason.gboardpatches.extension.lanftp.settings;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

final class LanFtpSettingsDisplayFormatter {
    private static final String[] UNITS = {"B", "KB", "MB", "GB", "TB", "PB", "EB"};

    private LanFtpSettingsDisplayFormatter() {}

    static String formatBytes(long bytes) {
        long safe = Math.max(0L, bytes);
        double val = safe;
        int idx = 0;
        while (val >= 1024.0d && idx < UNITS.length - 1) { val /= 1024.0d; idx++; }
        if (idx == 0) return safe + UNITS[0];
        DecimalFormat fmt = new DecimalFormat(val < 10.0d ? "0.##" : val < 100.0d ? "0.#" : "0",
                DecimalFormatSymbols.getInstance(Locale.US));
        fmt.setRoundingMode(RoundingMode.HALF_UP);
        return fmt.format(val) + UNITS[idx];
    }

    static String formatTimestamp(long millis) { return formatTimestamp(millis, TimeZone.getDefault()); }
    static String formatRate(long bytesPerSecond) { return formatBytes(bytesPerSecond) + "/s"; }

    static String formatTimestamp(long millis, TimeZone tz) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy/M/d HH:mm:ss", Locale.ROOT);
        fmt.setTimeZone(tz == null ? TimeZone.getDefault() : tz);
        return fmt.format(new Date(Math.max(0L, millis)));
    }
}
